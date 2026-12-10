package com.example.domain

data class AttentionScienceTip(
    val title: String,
    val body: String
)

object CurriculumCatalog {

    val allTracks: List<LearningTrack> by lazy {
        listOf(
            DsaCurriculum.buildTrack(),
            SystemDesignCurriculum.buildTrack()
        ) +
            CoreLanguagesCurriculum.buildTracks() +
            WebMobileCurriculum.buildTracks()
    }

    private val tracksById: Map<String, LearningTrack> by lazy {
        allTracks.associateBy { it.id }
    }

    val allLessons: List<LessonNode> by lazy {
        allTracks.flatMap { track -> track.units.flatMap { it.lessons } }
    }

    private val lessonsById: Map<String, LessonNode> by lazy {
        allLessons.associateBy { it.id }
    }

    val allExercises: List<Exercise> by lazy {
        allLessons.flatMap { it.exercises }
    }

    private val exercisesById: Map<String, Exercise> by lazy {
        allExercises.associateBy { it.id }
    }

    fun trackById(trackId: String): LearningTrack =
        tracksById[trackId] ?: allTracks.first()

    fun tracksForCategory(category: TrackCategory): List<LearningTrack> =
        allTracks.filter { it.category == category }

    fun lessonById(lessonId: String): LessonNode? = lessonsById[lessonId]

    fun exerciseById(exerciseId: String): Exercise? = exercisesById[exerciseId]

    fun exercisesForTrack(trackId: String): List<Exercise> =
        allExercises.filter { it.trackId == trackId }.ifEmpty { allExercises }

    fun exercisesForTopic(topicId: String): List<Exercise> =
        allExercises.filter { it.topicId == topicId }

    fun blitzPool(trackId: String?): List<Exercise> {
        val base = if (trackId == null || trackId == "all") {
            allExercises
        } else {
            exercisesForTrack(trackId)
        }
        // OutputPredictor, FillBlank, and BugHunter shine in 60s speed drills
        return base.filter {
            it is Exercise.OutputPredictor || it is Exercise.FillBlank || it is Exercise.BugHunter
        }.ifEmpty { base }
    }

    val attentionScienceTips: List<AttentionScienceTip> = listOf(
        AttentionScienceTip(
            title = "Why 3-Minute Micro-Nodes Work",
            body = "Working memory holds only ~4 new chunks at once. Bite-sized active drills prevent cognitive overload before mental fatigue kicks in."
        ),
        AttentionScienceTip(
            title = "First Principles Beat AI Autocomplete",
            body = "AI tools generate syntax fast, but subtle off-by-one invariants, aliasing bugs, and O(n^2) traps require first-principles mental models."
        ),
        AttentionScienceTip(
            title = "Beating the Ebbinghaus Curve",
            body = "Passive reading fades within 24 hours. Active recall spaced right before forgetting signals long-term consolidation."
        ),
        AttentionScienceTip(
            title = "Protect Your Flow Channel",
            body = "Switching tabs fractures attention for up to 20 minutes. Focus Sprint hides scores and navigation so your brain stays locked on invariants."
        )
    )
}
