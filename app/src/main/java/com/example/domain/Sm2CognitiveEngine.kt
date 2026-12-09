package com.example.domain

import com.example.data.firebase.GoalType
import com.example.data.firebase.LessonProgressDoc
import com.example.data.firebase.MistakeEntryDoc
import com.example.data.firebase.TopicMasteryDoc
import com.example.data.firebase.UserProfile
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class Sm2UpdateResult(
    val easeFactor: Double,
    val intervalDays: Long,
    val repetitions: Long,
    val masteryScore: Long,
    val mistakeCount: Long,
    val nextReviewEpochMs: Long
)

enum class RecommendationKind {
    MISTAKE_RESCUE,
    FORGETTING_RESCUE,
    NEXT_PATH_LESSON,
    FOCUS_SPRINT,
    TIMED_BLITZ
}

data class SmartRecommendation(
    val kind: RecommendationKind,
    val badge: String,
    val title: String,
    val reason: String,
    val targetTrackId: String,
    val targetLessonId: String? = null,
    val targetTopicId: String? = null,
    val estimatedMinutes: Int = 3
)

enum class LeagueTier(val title: String, val minXp: Long) {
    BRONZE("Bronze Circuit", 0L),
    SILVER("Silver Stack", 150L),
    GOLD("Gold Invariant", 400L),
    SAPPHIRE("Sapphire Pointer", 850L),
    DIAMOND("Diamond Graph", 1500L),
    GRANDMASTER("First-Principles Master", 3000L);

    companion object {
        fun forXp(xp: Long): LeagueTier =
            entries.lastOrNull { xp >= it.minXp } ?: BRONZE
    }
}

/**
 * 100% deterministic, AI-free cognitive science engine:
 * - SM-2 Spaced Repetition for flattening the Ebbinghaus forgetting curve
 * - Exponential memory decay estimation for Smart Recommendations
 * - Csikszentmihalyi Flow-Zone difficulty selector for Focus Sprints
 */
object Sm2CognitiveEngine {

    private const val DAY_MS = 86_400_000L

    fun calculateNextReview(
        existing: TopicMasteryDoc?,
        correct: Boolean,
        fastResponse: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): Sm2UpdateResult {
        val quality = when {
            correct && fastResponse -> 5
            correct -> 4
            else -> 1
        }

        val prevEase = (existing?.easeFactor ?: 2.5).coerceIn(1.3, 3.5)
        val prevInterval = (existing?.intervalDays ?: 0L).coerceAtLeast(0L)
        val prevReps = (existing?.repetitions ?: 0L).coerceAtLeast(0L)
        val prevMastery = (existing?.masteryScore ?: 20L).coerceIn(0L, 100L)
        val prevMistakes = (existing?.mistakeCount ?: 0L).coerceAtLeast(0L)

        val updatedEase = (prevEase + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)))
            .coerceIn(1.3, 3.5)

        val (newReps, newIntervalDays, newMastery, newMistakes) = if (quality >= 3) {
            val reps = prevReps + 1L
            val interval = when (reps) {
                1L -> 1L
                2L -> 4L
                else -> (prevInterval.coerceAtLeast(2L) * updatedEase).roundToLong().coerceIn(2L, 180L)
            }
            val boost = if (fastResponse) 16L else 12L
            val mastery = (prevMastery + boost).coerceIn(0L, 100L)
            Quadruple(reps, interval, mastery, prevMistakes)
        } else {
            val mastery = (prevMastery - 18L).coerceIn(10L, 100L)
            Quadruple(0L, 1L, mastery, prevMistakes + 1L)
        }

        val nextReviewMs = nowMs + newIntervalDays * DAY_MS

        return Sm2UpdateResult(
            easeFactor = updatedEase,
            intervalDays = newIntervalDays,
            repetitions = newReps,
            masteryScore = newMastery,
            mistakeCount = newMistakes,
            nextReviewEpochMs = nextReviewMs
        )
    }

    /**
     * Estimates current memory retention (0..100) using Ebbinghaus decay R = e^(-t / S).
     */
    fun estimateRetentionPercent(
        mastery: TopicMasteryDoc,
        nowMs: Long = System.currentTimeMillis()
    ): Int {
        val stabilityDays = (mastery.intervalDays.coerceAtLeast(1L).toDouble() * mastery.easeFactor)
            .coerceAtLeast(1.0)
        val lastTouchMs = mastery.updatedAt?.toDate()?.time
            ?: (mastery.nextReviewEpochMs - mastery.intervalDays.coerceAtLeast(1L) * DAY_MS)
        val elapsedDays = ((nowMs - lastTouchMs).coerceAtLeast(0L)).toDouble() / DAY_MS.toDouble()
        val decayFactor = exp(-elapsedDays / (stabilityDays * 1.4))
        val effective = mastery.masteryScore.toDouble() * decayFactor
        return effective.roundToInt().coerceIn(5, 100)
    }

    fun isDueForReview(mastery: TopicMasteryDoc, nowMs: Long = System.currentTimeMillis()): Boolean {
        return mastery.nextReviewEpochMs <= nowMs || estimateRetentionPercent(mastery, nowMs) < 62
    }

    /**
     * Deterministic "Recommended Next" action engine — zero AI needed.
     */
    fun computeRecommendedAction(
        profile: UserProfile,
        activeTrack: LearningTrack,
        lessonProgress: List<LessonProgressDoc>,
        topicMastery: List<TopicMasteryDoc>,
        mistakes: List<MistakeEntryDoc>,
        nowMs: Long = System.currentTimeMillis()
    ): SmartRecommendation {
        val completedIds = lessonProgress.map { it.id }.toSet()

        // Priority 1: Active Mistake Vault repair (highest ROI for First Principles!)
        val activeMistakes = mistakes.filter { it.trackId == activeTrack.id }
            .ifEmpty { mistakes }
        if (activeMistakes.size >= 2) {
            return SmartRecommendation(
                kind = RecommendationKind.MISTAKE_RESCUE,
                badge = "AI-FREE ADAPTIVE PICK",
                title = "Repair ${activeMistakes.size} First-Principle Gaps",
                reason = "Fixing recent misconceptions right away locks in durable mental models.",
                targetTrackId = activeMistakes.first().trackId,
                estimatedMinutes = 2
            )
        }

        // Priority 2: Ebbinghaus forgetting-curve rescue
        val fadingTopic = topicMastery
            .filter { isDueForReview(it, nowMs) }
            .minByOrNull { estimateRetentionPercent(it, nowMs) }
        if (fadingTopic != null) {
            val retention = estimateRetentionPercent(fadingTopic, nowMs)
            return SmartRecommendation(
                kind = RecommendationKind.FORGETTING_RESCUE,
                badge = "SM-2 MEMORY RESCUE",
                title = "Refresh: ${fadingTopic.topicName}",
                reason = "Retention estimated at $retention%. A 90-second active recall flattens the forgetting curve.",
                targetTrackId = fadingTopic.trackId,
                targetTopicId = fadingTopic.id,
                estimatedMinutes = 2
            )
        }

        // Priority 3: Next uncompleted stepping stone on active track
        val allLessons = activeTrack.units.flatMap { it.lessons }
        val nextLesson = allLessons.firstOrNull { it.id !in completedIds }
        if (nextLesson != null) {
            val goalTag = when (GoalType.fromRaw(profile.goalType)) {
                GoalType.FIRST_PRINCIPLES -> "FIRST-PRINCIPLES PATH"
                GoalType.DSA_INTERVIEW -> "INTERVIEW CORE"
                GoalType.NEW_LANGUAGE -> "LANGUAGE FLUENCY"
                GoalType.DAILY_GYM -> "3-MIN MICRO-NODE"
            }
            return SmartRecommendation(
                kind = RecommendationKind.NEXT_PATH_LESSON,
                badge = goalTag,
                title = nextLesson.title,
                reason = "${nextLesson.pillar.label} • ${nextLesson.subtitle}",
                targetTrackId = activeTrack.id,
                targetLessonId = nextLesson.id,
                estimatedMinutes = 3
            )
        }

        // Priority 4: Focus Sprint once current track is completed
        return SmartRecommendation(
            kind = RecommendationKind.FOCUS_SPRINT,
            badge = "FLOW STATE SPRINT",
            title = "${profile.dailyMinutes}-Min Deep Focus Sprint",
            reason = "All nodes unlocked on ${activeTrack.name}! Lock in distraction-free mastery drills.",
            targetTrackId = activeTrack.id,
            estimatedMinutes = profile.dailyMinutes.toInt().coerceIn(3, 15)
        )
    }

    /**
     * Flow-Zone adaptive selector for Focus Sprint:
     * Keeps learner in optimal challenge channel (no boredom, no overload).
     */
    fun selectFlowQueue(
        pool: List<Exercise>,
        topicMastery: List<TopicMasteryDoc>,
        mistakes: List<MistakeEntryDoc>,
        rollingStreak: Int,
        recentMisses: Int,
        alreadySeenIds: Set<String>
    ): Exercise {
        val unseen = pool.filterNot { it.id in alreadySeenIds }.ifEmpty { pool }
        val mistakeIds = mistakes.map { it.id }.toSet()
        val weakTopicIds = topicMastery
            .filter { it.masteryScore < 65L }
            .map { it.id }
            .toSet()

        val desiredDifficulty = when {
            recentMisses >= 2 -> ExerciseDifficulty.FOUNDATION
            rollingStreak >= 3 -> ExerciseDifficulty.DEEP
            else -> ExerciseDifficulty.CORE
        }

        // Prioritize mistake vault or weak topics at matching flow difficulty
        val weakAtDifficulty = unseen.filter {
            (it.id in mistakeIds || it.topicId in weakTopicIds) && it.difficulty == desiredDifficulty
        }
        if (weakAtDifficulty.isNotEmpty()) return weakAtDifficulty.first()

        val atDifficulty = unseen.filter { it.difficulty == desiredDifficulty }
        if (atDifficulty.isNotEmpty()) return atDifficulty.first()

        val weakAny = unseen.filter { it.id in mistakeIds || it.topicId in weakTopicIds }
        if (weakAny.isNotEmpty()) return weakAny.first()

        return unseen.first()
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
