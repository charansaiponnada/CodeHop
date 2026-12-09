package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class GoalType(val label: String, val subtitle: String) {
    FIRST_PRINCIPLES(
        "Master First Principles",
        "Think deeper than AI-generated code with rock-solid invariants"
    ),
    DSA_INTERVIEW(
        "Ace DSA Interviews",
        "Arrays, trees, graphs, DP, and Big-O intuition on autopilot"
    ),
    NEW_LANGUAGE(
        "Learn a New Language",
        "Transfer core CS fundamentals into Python, Kotlin, Go, C++ & more"
    ),
    DAILY_GYM(
        "Daily Focus Brain Gym",
        "Short 3-minute active-recall sprints to beat attention drift"
    );

    companion object {
        fun fromRaw(raw: String): GoalType =
            entries.firstOrNull { it.name == raw } ?: FIRST_PRINCIPLES
    }
}

enum class PreferredMode(val label: String, val subtitle: String) {
    RECOMMENDED("Smart Recommended", "AI-free SM-2 queue picks your highest-leverage next step"),
    FOCUS_SPRINT("Focus Sprint", "Distraction-free Zen flow timer tuned to your challenge level"),
    PATH("Arcade Path", "Winding Duolingo-style stepping stones & mastery crowns"),
    BLITZ("Timed Blitz", "60-second combo arcade to sharpen instant recall");

    companion object {
        fun fromRaw(raw: String): PreferredMode =
            entries.firstOrNull { it.name == raw } ?: RECOMMENDED
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Coder",
    val activeTrackId: String = "dsa",
    val goalType: String = GoalType.FIRST_PRINCIPLES.name,
    val dailyMinutes: Long = 5L,
    val preferredMode: String = PreferredMode.RECOMMENDED.name,
    val onboardingDone: Boolean = false,
    val xp: Long = 0L,
    val gems: Long = 50L,
    val hearts: Long = 5L,
    val streakDays: Long = 0L,
    val streakFreezes: Long = 1L,
    val lastActiveDayKey: String = "",
    val focusMinutesTotal: Long = 0L,
    val blitzBestScore: Long = 0L,
    val lessonsCompletedTotal: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgressDoc(
    @DocumentId val id: String = "",
    val trackId: String = "dsa",
    val unitIndex: Long = 0L,
    val lessonIndex: Long = 0L,
    val completedCount: Long = 1L,
    val bestAccuracy: Long = 0L,
    val crownLevel: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopicMasteryDoc(
    @DocumentId val id: String = "",
    val trackId: String = "dsa",
    val topicName: String = "",
    val principlePillar: String = "Memory Layout",
    val easeFactor: Double = 2.5,
    val intervalDays: Long = 1L,
    val repetitions: Long = 0L,
    val masteryScore: Long = 0L,
    val mistakeCount: Long = 0L,
    val nextReviewEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MistakeEntryDoc(
    @DocumentId val id: String = "",
    val trackId: String = "dsa",
    val lessonId: String = "",
    val topicId: String = "",
    val missCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
