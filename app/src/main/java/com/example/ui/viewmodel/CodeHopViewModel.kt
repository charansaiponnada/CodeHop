package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppExperienceMode
import com.example.data.CodeHopRepository
import com.example.data.HabitState
import com.example.data.LocalHabitStore
import com.example.data.firebase.GoalType
import com.example.data.firebase.LessonProgressDoc
import com.example.data.firebase.MistakeEntryDoc
import com.example.data.firebase.PreferredMode
import com.example.data.firebase.TopicMasteryDoc
import com.example.data.firebase.UiState
import com.example.data.firebase.UserProfile
import com.example.domain.CurriculumCatalog
import com.example.domain.CurriculumUnit
import com.example.domain.Exercise
import com.example.domain.LearningTrack
import com.example.domain.LeagueTier
import com.example.domain.LessonNode
import com.example.domain.Sm2CognitiveEngine
import com.example.domain.SmartRecommendation
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExerciseOutcome(
    val exercise: Exercise,
    val correct: Boolean,
    val fastResponse: Boolean
)

data class CodeHopDashboardData(
    val profile: UserProfile,
    val activeTrack: LearningTrack,
    val lessonProgress: Map<String, LessonProgressDoc>,
    val topicMastery: List<TopicMasteryDoc>,
    val mistakes: List<MistakeEntryDoc>,
    val recommendation: SmartRecommendation,
    val league: LeagueTier
)

class CodeHopViewModel(
    private val repository: CodeHopRepository,
    private val habitStore: LocalHabitStore
) : ViewModel() {

    val habitState: StateFlow<HabitState> = habitStore.state

    fun last28DayKeys(): List<String> = habitStore.last28DayKeys()

    fun toggleSound() {
        val enabled = habitStore.toggleSound()
        _transientMessage.value = if (enabled) "Arcade audio chimes enabled" else "Arcade audio muted"
    }

    fun updateFocusIntention(intention: String) {
        habitStore.setFocusIntention(intention)
    }

    fun setExperienceMode(mode: AppExperienceMode) {
        habitStore.setExperienceMode(mode)
        _transientMessage.value = if (mode == AppExperienceMode.GOAL_FOCUS) {
            "Goal Focus Mode active · Distractions hidden"
        } else {
            "Full Arcade Mode active · All games & labs unlocked"
        }
    }

    fun toggleExperienceMode() {
        val next = habitStore.toggleExperienceMode()
        _transientMessage.value = if (next == AppExperienceMode.GOAL_FOCUS) {
            "Switched to Goal Focus Mode"
        } else {
            "Switched to Full Arcade Mode"
        }
    }

    private val _transientMessage = MutableStateFlow<String?>(null)
    val transientMessage: StateFlow<String?> = _transientMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile()
            result.exceptionOrNull()?.let { err ->
                _transientMessage.value = err.localizedMessage ?: "Could not initialize profile."
            }
        }
    }

    val dashboardState: StateFlow<UiState<CodeHopDashboardData>> = combine(
        repository.observeUserProfile(),
        repository.observeLessonProgress(),
        repository.observeTopicMastery(),
        repository.observeMistakeVault()
    ) { profile, lessons, mastery, mistakes ->
        val safeProfile = profile ?: return@combine UiState.Loading
        val activeTrack = CurriculumCatalog.trackById(safeProfile.activeTrackId)
        val recommendation = Sm2CognitiveEngine.computeRecommendedAction(
            profile = safeProfile,
            activeTrack = activeTrack,
            lessonProgress = lessons,
            topicMastery = mastery,
            mistakes = mistakes
        )
        UiState.Success(
            CodeHopDashboardData(
                profile = safeProfile,
                activeTrack = activeTrack,
                lessonProgress = lessons.associateBy { it.id },
                topicMastery = mastery.sortedBy { Sm2CognitiveEngine.estimateRetentionPercent(it) },
                mistakes = mistakes,
                recommendation = recommendation,
                league = LeagueTier.forXp(safeProfile.xp)
            )
        )
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        emit(UiState.Error(root.message ?: "Unable to sync your progress from the cloud."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    fun clearMessage() {
        _transientMessage.value = null
    }

    fun retryBootstrap() {
        viewModelScope.launch {
            val res = repository.ensureUserProfile()
            res.exceptionOrNull()?.let {
                _transientMessage.value = it.localizedMessage ?: "Retry failed."
            }
        }
    }

    fun savePersonalization(
        displayName: String,
        activeTrackId: String,
        goalType: GoalType,
        dailyMinutes: Long,
        preferredMode: PreferredMode,
        onboardingDone: Boolean = true
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.savePersonalization(
                displayName = displayName,
                activeTrackId = activeTrackId,
                goalType = goalType,
                dailyMinutes = dailyMinutes,
                preferredMode = preferredMode,
                onboardingDone = onboardingDone
            )
            _isSaving.value = false
            res.exceptionOrNull()?.let {
                _transientMessage.value = it.localizedMessage ?: "Could not save preferences."
            }
        }
    }

    fun switchTrack(trackId: String) {
        viewModelScope.launch {
            val res = repository.switchActiveTrack(trackId)
            res.exceptionOrNull()?.let {
                _transientMessage.value = it.localizedMessage ?: "Could not switch track."
            }
        }
    }

    fun completeLessonSession(
        lesson: LessonNode?,
        bossUnit: CurriculumUnit? = null,
        earnedXp: Long,
        earnedGems: Long,
        accuracy: Int,
        heartsRemaining: Long,
        refillHearts: Boolean,
        outcomes: List<ExerciseOutcome>
    ) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val profile = current.profile
            val todayKey = repository.currentUtcDayKey()
            val newStreak = computeUpdatedStreak(profile.streakDays, profile.lastActiveDayKey, todayKey)
            val newHearts = if (refillHearts) 5L else heartsRemaining.coerceIn(0L, 5L)
            val boosted = earnedXp > 0L && habitStore.consumeXpBoosterIfActive()
            val finalXp = if (boosted) earnedXp * 2L else earnedXp.coerceAtLeast(0L)

            repository.updateProfileStats(
                xp = profile.xp + finalXp,
                gems = profile.gems + earnedGems.coerceAtLeast(0L),
                hearts = newHearts,
                streakDays = newStreak,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = todayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal + if (lesson != null || bossUnit != null) 1L else 0L
            ).exceptionOrNull()?.let {
                _transientMessage.value = it.localizedMessage ?: "Progress sync failed."
            }

            if (lesson != null) {
                repository.upsertLessonProgress(
                    lessonId = lesson.id,
                    trackId = lesson.trackId,
                    unitIndex = lesson.unitIndex,
                    lessonIndex = lesson.lessonIndex,
                    accuracy = accuracy
                )
                if (boosted) {
                    _transientMessage.value = "2x XP Booster triggered! +$finalXp XP banked"
                }
            } else if (bossUnit != null) {
                repository.upsertLessonProgress(
                    lessonId = "boss_${bossUnit.id}",
                    trackId = bossUnit.lessons.firstOrNull()?.trackId ?: current.activeTrack.id,
                    unitIndex = bossUnit.unitIndex,
                    lessonIndex = 99,
                    accuracy = maxOf(accuracy, 95)
                )
                _transientMessage.value = if (boosted) {
                    "Boss Crown + 2x XP Booster! +$finalXp XP"
                } else {
                    "Boss Crown conquered for ${bossUnit.title}! +$finalXp XP"
                }
            }

            habitStore.recordDailyActivity(todayKey)
            persistExerciseOutcomes(outcomes, current.topicMastery)
        }
    }

    fun completeFocusSprint(
        minutesCompleted: Int,
        earnedXp: Long,
        outcomes: List<ExerciseOutcome>
    ) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val profile = current.profile
            val todayKey = repository.currentUtcDayKey()
            val newStreak = computeUpdatedStreak(profile.streakDays, profile.lastActiveDayKey, todayKey)

            repository.updateProfileStats(
                xp = profile.xp + earnedXp.coerceAtLeast(0L),
                gems = profile.gems + 10L,
                hearts = profile.hearts.coerceAtLeast(1L),
                streakDays = newStreak,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = todayKey,
                focusMinutesTotal = profile.focusMinutesTotal + minutesCompleted.coerceAtLeast(1).toLong(),
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            ).exceptionOrNull()?.let {
                _transientMessage.value = it.localizedMessage ?: "Focus sprint sync failed."
            }

            habitStore.recordDailyActivity(todayKey)
            persistExerciseOutcomes(outcomes, current.topicMastery)
        }
    }

    fun completeBlitzRun(
        score: Long,
        earnedXp: Long,
        beatGhost: Boolean,
        outcomes: List<ExerciseOutcome>
    ) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val profile = current.profile
            val todayKey = repository.currentUtcDayKey()
            val newStreak = computeUpdatedStreak(profile.streakDays, profile.lastActiveDayKey, todayKey)
            val newBest = maxOf(profile.blitzBestScore, score)

            repository.updateProfileStats(
                xp = profile.xp + earnedXp.coerceAtLeast(0L),
                gems = profile.gems + (score / 50L).coerceIn(5L, 40L),
                hearts = profile.hearts,
                streakDays = newStreak,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = todayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = newBest,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            ).exceptionOrNull()?.let {
                _transientMessage.value = it.localizedMessage ?: "Blitz score sync failed."
            }

            if (beatGhost) {
                habitStore.recordGhostWin(todayKey)
                _transientMessage.value = "Ghost Defeated! New PB: $newBest pts (+$earnedXp XP)"
            } else {
                habitStore.recordDailyActivity(todayKey)
            }
            persistExerciseOutcomes(outcomes, current.topicMastery)
        }
    }

    fun completeAuditSession(
        reviewedCount: Int,
        bestStreakInRun: Int,
        earnedXp: Long
    ) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val profile = current.profile
            val todayKey = repository.currentUtcDayKey()
            val newStreak = computeUpdatedStreak(profile.streakDays, profile.lastActiveDayKey, todayKey)
            val safeXp = earnedXp.coerceIn(10L, 250L)

            val res = repository.updateProfileStats(
                xp = profile.xp + safeXp,
                gems = profile.gems + 15L,
                hearts = profile.hearts,
                streakDays = newStreak,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = todayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            )
            habitStore.recordAuditSession(reviewedCount, bestStreakInRun, todayKey)
            if (res.isSuccess) {
                _transientMessage.value = "+$safeXp XP · Audited $reviewedCount PRs (Peak Streak: $bestStreakInRun)"
            }
        }
    }

    fun claimTraceXp(xp: Long, simTitle: String) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val profile = current.profile
            val todayKey = repository.currentUtcDayKey()
            val newStreak = computeUpdatedStreak(profile.streakDays, profile.lastActiveDayKey, todayKey)
            val safeXp = xp.coerceIn(5L, 100L)

            val res = repository.updateProfileStats(
                xp = profile.xp + safeXp,
                gems = profile.gems + 10L,
                hearts = profile.hearts,
                streakDays = newStreak,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = todayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            )
            habitStore.recordLabTrace(todayKey)
            if (res.isSuccess) {
                _transientMessage.value = "+$safeXp XP · Traced $simTitle from first principles!"
            } else {
                _transientMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Could not save trace XP."
            }
        }
    }

    fun claimBrainPuzzleReward(xp: Long, gems: Long, title: String) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val profile = current.profile
            val todayKey = repository.currentUtcDayKey()
            val newStreak = computeUpdatedStreak(profile.streakDays, profile.lastActiveDayKey, todayKey)
            val safeXp = xp.coerceIn(10L, 250L)
            val safeGems = gems.coerceIn(2L, 50L)

            val res = repository.updateProfileStats(
                xp = profile.xp + safeXp,
                gems = profile.gems + safeGems,
                hearts = profile.hearts,
                streakDays = newStreak,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = todayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            )
            habitStore.recordDailyActivity(todayKey)
            if (res.isSuccess) {
                _transientMessage.value = "+$safeXp XP & +$safeGems Gems · Solved $title!"
            }
        }
    }

    fun buyStreakFreeze() {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        val profile = current.profile
        if (profile.gems < 30L) {
            _transientMessage.value = "Earn 30 gems from lessons or Focus Sprints to unlock a Streak Freeze."
            return
        }
        if (profile.streakFreezes >= 20L) {
            _transientMessage.value = "Streak Freeze vault is full!"
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileStats(
                xp = profile.xp,
                gems = profile.gems - 30L,
                hearts = profile.hearts,
                streakDays = profile.streakDays,
                streakFreezes = profile.streakFreezes + 1L,
                lastActiveDayKey = profile.lastActiveDayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            )
            if (res.isSuccess) {
                _transientMessage.value = "Streak Freeze equipped! Your streak stays safe if you miss a day."
            } else {
                _transientMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Purchase failed."
            }
        }
    }

    fun refillHeartsWithGems() {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        val profile = current.profile
        if (profile.hearts >= 5L) {
            _transientMessage.value = "Your hearts are already full!"
            return
        }
        if (profile.gems < 20L) {
            _transientMessage.value = "Complete a quick Practice Drill to refill hearts for free!"
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileStats(
                xp = profile.xp,
                gems = profile.gems - 20L,
                hearts = 5L,
                streakDays = profile.streakDays,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = profile.lastActiveDayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            )
            if (res.isSuccess) {
                _transientMessage.value = "Hearts refilled to 5!"
            }
        }
    }

    fun buyXpBooster() {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        val profile = current.profile
        if (profile.gems < 25L) {
            _transientMessage.value = "Earn 25 Gems from lessons or Tower climbs to buy a 2x XP Booster."
            return
        }
        if (habitStore.state.value.xpBoosterCharges >= 10) {
            _transientMessage.value = "Your 2x XP Booster bag is full!"
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileStats(
                xp = profile.xp,
                gems = profile.gems - 25L,
                hearts = profile.hearts,
                streakDays = profile.streakDays,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = profile.lastActiveDayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            )
            if (res.isSuccess) {
                habitStore.addXpBoosterCharge()
                _transientMessage.value = "2x XP Booster ready for your next Tower run or lesson!"
            }
        }
    }

    fun buyTowerArmor() {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        val profile = current.profile
        if (habitStore.state.value.towerArmorBooster) {
            _transientMessage.value = "Tower Armor is already equipped for your next climb!"
            return
        }
        if (profile.gems < 20L) {
            _transientMessage.value = "Earn 20 Gems to equip Tower Armor (+1 starting Shield)."
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileStats(
                xp = profile.xp,
                gems = profile.gems - 20L,
                hearts = profile.hearts,
                streakDays = profile.streakDays,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = profile.lastActiveDayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            )
            if (res.isSuccess) {
                habitStore.equipTowerArmorBooster()
                _transientMessage.value = "Tower Armor equipped! Next climb starts with 4 Shields."
            }
        }
    }

    fun buyTowerScanners() {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        val profile = current.profile
        if (profile.gems < 15L) {
            _transientMessage.value = "Earn 15 Gems to stock up on +2 Invariant Scanners."
            return
        }
        if (habitStore.state.value.towerScannerCharges >= 12) {
            _transientMessage.value = "Your Invariant Scanner bag is full!"
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileStats(
                xp = profile.xp,
                gems = profile.gems - 15L,
                hearts = profile.hearts,
                streakDays = profile.streakDays,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = profile.lastActiveDayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            )
            if (res.isSuccess) {
                habitStore.addTowerScanners(2)
                _transientMessage.value = "+2 Invariant Scanners packed for your Tower climb!"
            }
        }
    }

    fun useTowerScanner(): Boolean = habitStore.consumeTowerScanner()

    fun completeTowerRun(
        floorsCleared: Int,
        earnedXp: Long,
        earnedGems: Long,
        extractedCleanly: Boolean,
        outcomes: List<ExerciseOutcome>
    ) {
        val current = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val profile = current.profile
            val todayKey = repository.currentUtcDayKey()
            val newStreak = computeUpdatedStreak(profile.streakDays, profile.lastActiveDayKey, todayKey)
            val prevBest = habitStore.state.value.towerBestFloor
            val boosted = earnedXp > 0L && habitStore.consumeXpBoosterIfActive()
            val finalXp = (if (boosted) earnedXp * 2L else earnedXp).coerceIn(10L, 2500L)
            val finalGems = earnedGems.coerceIn(2L, 300L)

            val res = repository.updateProfileStats(
                xp = profile.xp + finalXp,
                gems = profile.gems + finalGems,
                hearts = profile.hearts,
                streakDays = newStreak,
                streakFreezes = profile.streakFreezes,
                lastActiveDayKey = todayKey,
                focusMinutesTotal = profile.focusMinutesTotal,
                blitzBestScore = profile.blitzBestScore,
                lessonsCompletedTotal = profile.lessonsCompletedTotal
            )

            habitStore.recordTowerRun(floorsCleared, todayKey)
            persistExerciseOutcomes(outcomes, current.topicMastery)

            if (res.isSuccess) {
                val recordPrefix = if (floorsCleared > prevBest) "NEW RECORD F$floorsCleared! " else "Tower F$floorsCleared · "
                val modeTag = if (extractedCleanly) "Banked" else "Salvaged"
                val boostTag = if (boosted) " (2x XP!)" else ""
                _transientMessage.value = "$recordPrefix$modeTag +$finalXp XP$boostTag & +$finalGems Gems"
            }
        }
    }

    private suspend fun persistExerciseOutcomes(
        outcomes: List<ExerciseOutcome>,
        existingMasteryList: List<TopicMasteryDoc>
    ) {
        val masteryMap = existingMasteryList.associateBy { it.id }.toMutableMap()
        val nowMs = System.currentTimeMillis()
        for (outcome in outcomes) {
            val ex = outcome.exercise
            val prev = masteryMap[ex.topicId]
            val sm2 = Sm2CognitiveEngine.calculateNextReview(
                existing = prev,
                correct = outcome.correct,
                fastResponse = outcome.fastResponse,
                nowMs = nowMs
            )
            repository.upsertTopicMastery(
                topicId = ex.topicId,
                trackId = ex.trackId,
                topicName = ex.topicName,
                principlePillar = ex.pillar.label,
                easeFactor = sm2.easeFactor,
                intervalDays = sm2.intervalDays,
                repetitions = sm2.repetitions,
                masteryScore = sm2.masteryScore,
                mistakeCount = sm2.mistakeCount,
                nextReviewEpochMs = sm2.nextReviewEpochMs
            )
            masteryMap[ex.topicId] = TopicMasteryDoc(
                id = ex.topicId,
                trackId = ex.trackId,
                topicName = ex.topicName,
                principlePillar = ex.pillar.label,
                easeFactor = sm2.easeFactor,
                intervalDays = sm2.intervalDays,
                repetitions = sm2.repetitions,
                masteryScore = sm2.masteryScore,
                mistakeCount = sm2.mistakeCount,
                nextReviewEpochMs = sm2.nextReviewEpochMs
            )

            if (!outcome.correct) {
                repository.recordMistake(
                    exerciseId = ex.id,
                    trackId = ex.trackId,
                    lessonId = ex.lessonId,
                    topicId = ex.topicId
                )
            } else {
                repository.clearMistake(ex.id)
            }
        }
    }

    private fun computeUpdatedStreak(currentStreak: Long, lastDay: String, todayKey: String): Long {
        if (lastDay == todayKey) return currentStreak.coerceAtLeast(1L)
        val yesterdayKey = repository.currentUtcDayKey(System.currentTimeMillis() - 86_400_000L)
        return when {
            lastDay.isBlank() -> 1L
            lastDay == yesterdayKey -> currentStreak + 1L
            else -> 1L
        }
    }
}
