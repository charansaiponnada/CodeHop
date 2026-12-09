package com.example.data

import android.content.Context
import com.example.data.firebase.GoalType
import com.example.data.firebase.LessonProgressDoc
import com.example.data.firebase.MistakeEntryDoc
import com.example.data.firebase.PreferredMode
import com.example.data.firebase.TopicMasteryDoc
import com.example.data.firebase.UserProfile
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

interface CodeHopRepository {
    fun currentUtcDayKey(nowMs: Long = System.currentTimeMillis()): String
    suspend fun ensureUserProfile(): Result<UserProfile>
    fun observeUserProfile(): Flow<UserProfile?>
    fun observeLessonProgress(): Flow<List<LessonProgressDoc>>
    fun observeTopicMastery(): Flow<List<TopicMasteryDoc>>
    fun observeMistakeVault(): Flow<List<MistakeEntryDoc>>

    suspend fun savePersonalization(
        displayName: String,
        activeTrackId: String,
        goalType: GoalType,
        dailyMinutes: Long,
        preferredMode: PreferredMode,
        onboardingDone: Boolean = true
    ): Result<Unit>

    suspend fun switchActiveTrack(trackId: String): Result<Unit>

    suspend fun updateProfileStats(
        xp: Long,
        gems: Long,
        hearts: Long,
        streakDays: Long,
        streakFreezes: Long,
        lastActiveDayKey: String,
        focusMinutesTotal: Long,
        blitzBestScore: Long,
        lessonsCompletedTotal: Long
    ): Result<Unit>

    suspend fun upsertLessonProgress(
        lessonId: String,
        trackId: String,
        unitIndex: Int,
        lessonIndex: Int,
        accuracy: Int
    ): Result<Unit>

    suspend fun upsertTopicMastery(
        topicId: String,
        trackId: String,
        topicName: String,
        principlePillar: String,
        easeFactor: Double,
        intervalDays: Long,
        repetitions: Long,
        masteryScore: Long,
        mistakeCount: Long,
        nextReviewEpochMs: Long
    ): Result<Unit>

    suspend fun recordMistake(
        exerciseId: String,
        trackId: String,
        lessonId: String,
        topicId: String
    ): Result<Unit>

    suspend fun clearMistake(exerciseId: String): Result<Unit>
}

/**
 * On-device MVP Demo Repository backed by SharedPreferences + StateFlows.
 * Zero authentication and zero network/Firestore calls are performed in Demo Mode.
 */
class DemoLocalRepository(context: Context) : CodeHopRepository {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val profileFlow = MutableStateFlow<UserProfile?>(loadProfile())
    private val lessonsFlow = MutableStateFlow<List<LessonProgressDoc>>(loadLessons())
    private val masteryFlow = MutableStateFlow<List<TopicMasteryDoc>>(loadMastery())
    private val mistakesFlow = MutableStateFlow<List<MistakeEntryDoc>>(loadMistakes())

    override fun currentUtcDayKey(nowMs: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(nowMs))
    }

    override suspend fun ensureUserProfile(): Result<UserProfile> {
        val current = profileFlow.value ?: defaultDemoProfile().also {
            profileFlow.value = it
            saveProfile(it)
        }
        return Result.success(current)
    }

    override fun observeUserProfile(): Flow<UserProfile?> = profileFlow.asStateFlow()
    override fun observeLessonProgress(): Flow<List<LessonProgressDoc>> = lessonsFlow.asStateFlow()
    override fun observeTopicMastery(): Flow<List<TopicMasteryDoc>> = masteryFlow.asStateFlow()
    override fun observeMistakeVault(): Flow<List<MistakeEntryDoc>> = mistakesFlow.asStateFlow()

    override suspend fun savePersonalization(
        displayName: String,
        activeTrackId: String,
        goalType: GoalType,
        dailyMinutes: Long,
        preferredMode: PreferredMode,
        onboardingDone: Boolean
    ): Result<Unit> {
        val base = profileFlow.value ?: defaultDemoProfile()
        val updated = base.copy(
            displayName = displayName.trim().ifBlank { "Demo Coder" }.take(60),
            activeTrackId = activeTrackId,
            goalType = goalType.name,
            dailyMinutes = dailyMinutes.coerceIn(3L, 60L),
            preferredMode = preferredMode.name,
            onboardingDone = onboardingDone,
            updatedAt = Timestamp.now()
        )
        profileFlow.value = updated
        saveProfile(updated)
        return Result.success(Unit)
    }

    override suspend fun switchActiveTrack(trackId: String): Result<Unit> {
        val base = profileFlow.value ?: defaultDemoProfile()
        val updated = base.copy(activeTrackId = trackId, updatedAt = Timestamp.now())
        profileFlow.value = updated
        saveProfile(updated)
        return Result.success(Unit)
    }

    override suspend fun updateProfileStats(
        xp: Long,
        gems: Long,
        hearts: Long,
        streakDays: Long,
        streakFreezes: Long,
        lastActiveDayKey: String,
        focusMinutesTotal: Long,
        blitzBestScore: Long,
        lessonsCompletedTotal: Long
    ): Result<Unit> {
        val base = profileFlow.value ?: defaultDemoProfile()
        val updated = base.copy(
            xp = xp.coerceIn(0L, 10_000_000L),
            gems = gems.coerceIn(0L, 1_000_000L),
            hearts = hearts.coerceIn(0L, 5L),
            streakDays = streakDays.coerceIn(0L, 10_000L),
            streakFreezes = streakFreezes.coerceIn(0L, 20L),
            lastActiveDayKey = lastActiveDayKey.take(16),
            focusMinutesTotal = focusMinutesTotal.coerceIn(0L, 1_000_000L),
            blitzBestScore = blitzBestScore.coerceIn(0L, 1_000_000L),
            lessonsCompletedTotal = lessonsCompletedTotal.coerceIn(0L, 100_000L),
            updatedAt = Timestamp.now()
        )
        profileFlow.value = updated
        saveProfile(updated)
        return Result.success(Unit)
    }

    override suspend fun upsertLessonProgress(
        lessonId: String,
        trackId: String,
        unitIndex: Int,
        lessonIndex: Int,
        accuracy: Int
    ): Result<Unit> {
        val list = lessonsFlow.value.toMutableList()
        val idx = list.indexOfFirst { it.id == lessonId }
        val clampedAcc = accuracy.coerceIn(0, 100).toLong()
        val now = Timestamp.now()
        if (idx >= 0) {
            val prev = list[idx]
            val newCount = (prev.completedCount + 1L).coerceAtMost(10_000L)
            val newBest = maxOf(prev.bestAccuracy, clampedAcc)
            val newCrown = when {
                newCount >= 3L && newBest >= 90L -> 3L
                newCount >= 2L && newBest >= 80L -> 2L
                else -> 1L
            }
            list[idx] = prev.copy(
                completedCount = newCount,
                bestAccuracy = newBest,
                crownLevel = newCrown,
                updatedAt = now
            )
        } else {
            val crown = if (clampedAcc >= 90L) 2L else 1L
            list.add(
                LessonProgressDoc(
                    id = lessonId,
                    trackId = trackId,
                    unitIndex = unitIndex.toLong(),
                    lessonIndex = lessonIndex.toLong(),
                    completedCount = 1L,
                    bestAccuracy = clampedAcc,
                    crownLevel = crown,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
        lessonsFlow.value = list
        saveLessons(list)
        return Result.success(Unit)
    }

    override suspend fun upsertTopicMastery(
        topicId: String,
        trackId: String,
        topicName: String,
        principlePillar: String,
        easeFactor: Double,
        intervalDays: Long,
        repetitions: Long,
        masteryScore: Long,
        mistakeCount: Long,
        nextReviewEpochMs: Long
    ): Result<Unit> {
        val list = masteryFlow.value.toMutableList()
        val idx = list.indexOfFirst { it.id == topicId }
        val now = Timestamp.now()
        val entry = TopicMasteryDoc(
            id = topicId,
            trackId = trackId,
            topicName = topicName.trim().ifBlank { "Core Concept" }.take(80),
            principlePillar = principlePillar.trim().ifBlank { "First Principles" }.take(40),
            easeFactor = easeFactor.coerceIn(1.3, 3.5),
            intervalDays = intervalDays.coerceIn(0L, 3650L),
            repetitions = repetitions.coerceIn(0L, 10_000L),
            masteryScore = masteryScore.coerceIn(0L, 100L),
            mistakeCount = mistakeCount.coerceIn(0L, 10_000L),
            nextReviewEpochMs = nextReviewEpochMs.coerceIn(0L, 9_999_999_999_999L),
            createdAt = if (idx >= 0) list[idx].createdAt else now,
            updatedAt = now
        )
        if (idx >= 0) list[idx] = entry else list.add(entry)
        masteryFlow.value = list
        saveMastery(list)
        return Result.success(Unit)
    }

    override suspend fun recordMistake(
        exerciseId: String,
        trackId: String,
        lessonId: String,
        topicId: String
    ): Result<Unit> {
        val list = mistakesFlow.value.toMutableList()
        val idx = list.indexOfFirst { it.id == exerciseId }
        val now = Timestamp.now()
        if (idx >= 0) {
            val prev = list[idx]
            list[idx] = prev.copy(
                missCount = (prev.missCount + 1L).coerceAtMost(1000L),
                updatedAt = now
            )
        } else {
            list.add(
                MistakeEntryDoc(
                    id = exerciseId,
                    trackId = trackId,
                    lessonId = lessonId,
                    topicId = topicId,
                    missCount = 1L,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
        mistakesFlow.value = list
        saveMistakes(list)
        return Result.success(Unit)
    }

    override suspend fun clearMistake(exerciseId: String): Result<Unit> {
        val list = mistakesFlow.value.filterNot { it.id == exerciseId }
        mistakesFlow.value = list
        saveMistakes(list)
        return Result.success(Unit)
    }

    private fun defaultDemoProfile(): UserProfile {
        val now = Timestamp.now()
        return UserProfile(
            id = DEMO_UID,
            userId = DEMO_UID,
            displayName = "Demo Engineer",
            activeTrackId = "dsa",
            goalType = GoalType.FIRST_PRINCIPLES.name,
            dailyMinutes = 5L,
            preferredMode = PreferredMode.RECOMMENDED.name,
            onboardingDone = false,
            xp = 0L,
            gems = 60L,
            hearts = 5L,
            streakDays = 1L,
            streakFreezes = 1L,
            lastActiveDayKey = "",
            focusMinutesTotal = 0L,
            blitzBestScore = 0L,
            lessonsCompletedTotal = 0L,
            createdAt = now,
            updatedAt = now
        )
    }

    private fun loadProfile(): UserProfile {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return defaultDemoProfile()
        return try {
            val j = JSONObject(raw)
            val now = Timestamp.now()
            UserProfile(
                id = DEMO_UID,
                userId = DEMO_UID,
                displayName = j.optString("displayName", "Demo Engineer"),
                activeTrackId = j.optString("activeTrackId", "dsa"),
                goalType = j.optString("goalType", GoalType.FIRST_PRINCIPLES.name),
                dailyMinutes = j.optLong("dailyMinutes", 5L),
                preferredMode = j.optString("preferredMode", PreferredMode.RECOMMENDED.name),
                onboardingDone = j.optBoolean("onboardingDone", false),
                xp = j.optLong("xp", 0L),
                gems = j.optLong("gems", 60L),
                hearts = j.optLong("hearts", 5L),
                streakDays = j.optLong("streakDays", 1L),
                streakFreezes = j.optLong("streakFreezes", 1L),
                lastActiveDayKey = j.optString("lastActiveDayKey", ""),
                focusMinutesTotal = j.optLong("focusMinutesTotal", 0L),
                blitzBestScore = j.optLong("blitzBestScore", 0L),
                lessonsCompletedTotal = j.optLong("lessonsCompletedTotal", 0L),
                createdAt = now,
                updatedAt = now
            )
        } catch (_: Exception) {
            defaultDemoProfile()
        }
    }

    private fun saveProfile(p: UserProfile) {
        val j = JSONObject().apply {
            put("displayName", p.displayName)
            put("activeTrackId", p.activeTrackId)
            put("goalType", p.goalType)
            put("dailyMinutes", p.dailyMinutes)
            put("preferredMode", p.preferredMode)
            put("onboardingDone", p.onboardingDone)
            put("xp", p.xp)
            put("gems", p.gems)
            put("hearts", p.hearts)
            put("streakDays", p.streakDays)
            put("streakFreezes", p.streakFreezes)
            put("lastActiveDayKey", p.lastActiveDayKey)
            put("focusMinutesTotal", p.focusMinutesTotal)
            put("blitzBestScore", p.blitzBestScore)
            put("lessonsCompletedTotal", p.lessonsCompletedTotal)
        }
        prefs.edit().putString(KEY_PROFILE, j.toString()).apply()
    }

    private fun loadLessons(): List<LessonProgressDoc> {
        val raw = prefs.getString(KEY_LESSONS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val j = arr.getJSONObject(i)
                LessonProgressDoc(
                    id = j.optString("id"),
                    trackId = j.optString("trackId", "dsa"),
                    unitIndex = j.optLong("unitIndex", 0L),
                    lessonIndex = j.optLong("lessonIndex", 0L),
                    completedCount = j.optLong("completedCount", 1L),
                    bestAccuracy = j.optLong("bestAccuracy", 0L),
                    crownLevel = j.optLong("crownLevel", 1L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveLessons(list: List<LessonProgressDoc>) {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("trackId", d.trackId)
                    put("unitIndex", d.unitIndex)
                    put("lessonIndex", d.lessonIndex)
                    put("completedCount", d.completedCount)
                    put("bestAccuracy", d.bestAccuracy)
                    put("crownLevel", d.crownLevel)
                }
            )
        }
        prefs.edit().putString(KEY_LESSONS, arr.toString()).apply()
    }

    private fun loadMastery(): List<TopicMasteryDoc> {
        val raw = prefs.getString(KEY_MASTERY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val j = arr.getJSONObject(i)
                TopicMasteryDoc(
                    id = j.optString("id"),
                    trackId = j.optString("trackId", "dsa"),
                    topicName = j.optString("topicName", "Core Concept"),
                    principlePillar = j.optString("principlePillar", "First Principles"),
                    easeFactor = j.optDouble("easeFactor", 2.5),
                    intervalDays = j.optLong("intervalDays", 1L),
                    repetitions = j.optLong("repetitions", 0L),
                    masteryScore = j.optLong("masteryScore", 50L),
                    mistakeCount = j.optLong("mistakeCount", 0L),
                    nextReviewEpochMs = j.optLong("nextReviewEpochMs", 0L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveMastery(list: List<TopicMasteryDoc>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("trackId", m.trackId)
                    put("topicName", m.topicName)
                    put("principlePillar", m.principlePillar)
                    put("easeFactor", m.easeFactor)
                    put("intervalDays", m.intervalDays)
                    put("repetitions", m.repetitions)
                    put("masteryScore", m.masteryScore)
                    put("mistakeCount", m.mistakeCount)
                    put("nextReviewEpochMs", m.nextReviewEpochMs)
                }
            )
        }
        prefs.edit().putString(KEY_MASTERY, arr.toString()).apply()
    }

    private fun loadMistakes(): List<MistakeEntryDoc> {
        val raw = prefs.getString(KEY_MISTAKES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val j = arr.getJSONObject(i)
                MistakeEntryDoc(
                    id = j.optString("id"),
                    trackId = j.optString("trackId", "dsa"),
                    lessonId = j.optString("lessonId", ""),
                    topicId = j.optString("topicId", ""),
                    missCount = j.optLong("missCount", 1L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveMistakes(list: List<MistakeEntryDoc>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("trackId", m.trackId)
                    put("lessonId", m.lessonId)
                    put("topicId", m.topicId)
                    put("missCount", m.missCount)
                }
            )
        }
        prefs.edit().putString(KEY_MISTAKES, arr.toString()).apply()
    }

    companion object {
        const val DEMO_UID = "demo_local_mvp"
        private const val PREFS_NAME = "codehop_demo_mvp_prefs"
        private const val KEY_PROFILE = "demo_profile"
        private const val KEY_LESSONS = "demo_lessons"
        private const val KEY_MASTERY = "demo_mastery"
        private const val KEY_MISTAKES = "demo_mistakes"
    }
}
