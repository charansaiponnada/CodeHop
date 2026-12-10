package com.example.domain

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralShadow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.FocusTealShadow
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletShadow

enum class TrackCategory(val label: String) {
    DSA("CS & Systems"),
    CORE_LANGUAGES("Core Languages"),
    WEB_MOBILE("Web & Mobile")
}

enum class PrinciplePillar(val label: String) {
    MEMORY_LAYOUT("Memory Layout"),
    LOOP_INVARIANT("Loop Invariant"),
    TIME_SPACE("Time-Space"),
    CALL_STACK("Call Stack"),
    TYPE_SOUNDNESS("Type Soundness"),
    CONCURRENCY("Concurrency"),
    AI_CODE_AUDIT("AI Code Audit")
}

enum class ExerciseDifficulty(val level: Int, val label: String) {
    FOUNDATION(1, "Foundation"),
    CORE(2, "Core"),
    DEEP(3, "Deep")
}

sealed interface Exercise {
    val id: String
    val trackId: String
    val lessonId: String
    val topicId: String
    val topicName: String
    val pillar: PrinciplePillar
    val difficulty: ExerciseDifficulty
    val prompt: String
    val firstPrincipleLaw: String

    data class CodeBuilder(
        override val id: String,
        override val trackId: String,
        override val lessonId: String,
        override val topicId: String,
        override val topicName: String,
        override val pillar: PrinciplePillar,
        override val difficulty: ExerciseDifficulty,
        override val prompt: String,
        val starterContext: String,
        val correctTokens: List<String>,
        val distractorTokens: List<String>,
        override val firstPrincipleLaw: String
    ) : Exercise

    data class BugHunter(
        override val id: String,
        override val trackId: String,
        override val lessonId: String,
        override val topicId: String,
        override val topicName: String,
        override val pillar: PrinciplePillar,
        override val difficulty: ExerciseDifficulty,
        override val prompt: String,
        val codeLines: List<String>,
        val buggyLineIndex: Int,
        val fixSummary: String,
        override val firstPrincipleLaw: String
    ) : Exercise

    data class OutputPredictor(
        override val id: String,
        override val trackId: String,
        override val lessonId: String,
        override val topicId: String,
        override val topicName: String,
        override val pillar: PrinciplePillar,
        override val difficulty: ExerciseDifficulty,
        override val prompt: String,
        val codeSnippet: String,
        val options: List<String>,
        val correctIndex: Int,
        override val firstPrincipleLaw: String
    ) : Exercise

    data class MatchPairs(
        override val id: String,
        override val trackId: String,
        override val lessonId: String,
        override val topicId: String,
        override val topicName: String,
        override val pillar: PrinciplePillar,
        override val difficulty: ExerciseDifficulty,
        override val prompt: String,
        val pairs: List<Pair<String, String>>,
        override val firstPrincipleLaw: String
    ) : Exercise

    data class FillBlank(
        override val id: String,
        override val trackId: String,
        override val lessonId: String,
        override val topicId: String,
        override val topicName: String,
        override val pillar: PrinciplePillar,
        override val difficulty: ExerciseDifficulty,
        override val prompt: String,
        val codeBeforeBlank: String,
        val codeAfterBlank: String,
        val options: List<String>,
        val correctIndex: Int,
        override val firstPrincipleLaw: String
    ) : Exercise
}

data class LessonNode(
    val id: String,
    val trackId: String,
    val unitIndex: Int,
    val lessonIndex: Int,
    val title: String,
    val subtitle: String,
    val topicId: String,
    val topicName: String,
    val pillar: PrinciplePillar,
    val exercises: List<Exercise>
)

data class CurriculumUnit(
    val id: String,
    val unitIndex: Int,
    val title: String,
    val principleFocus: String,
    val accentColor: Color,
    val shadowColor: Color,
    val lessons: List<LessonNode>
)

data class LearningTrack(
    val id: String,
    val name: String,
    val shortBadge: String,
    val category: TrackCategory,
    val tagline: String,
    val accentColor: Color,
    val shadowColor: Color,
    val units: List<CurriculumUnit>
)

fun trackAccentPair(trackId: String): Pair<Color, Color> = when (trackId) {
    "dsa" -> VioletPrimary to VioletShadow
    "python" -> EmeraldPrimary to EmeraldShadow
    "kotlin" -> CobaltPrimary to CobaltShadow
    "javascript" -> AmberGold to AmberShadow
    "typescript" -> CobaltPrimary to CobaltShadow
    "java" -> CoralError to CoralShadow
    "cpp" -> VioletPrimary to VioletShadow
    "go" -> FocusTeal to FocusTealShadow
    "swift" -> AmberGold to AmberShadow
    else -> EmeraldPrimary to EmeraldShadow
}
