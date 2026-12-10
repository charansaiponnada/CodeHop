package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Verified
import com.example.R
import com.example.audio.ArcadeSoundEngine
import com.example.audio.ByteHapticEngine
import com.example.audio.SoundCue
import com.example.domain.ByteEmotionEngine
import com.example.domain.ByteMood
import com.example.domain.ByteWorkshopEngine
import com.example.domain.Exercise
import com.example.domain.LessonNode
import com.example.domain.PrinciplePillar
import com.example.ui.components.ByteActionFigureCanvas
import com.example.ui.components.ByteCompanionStrip
import com.example.ui.components.BytePortraitCard
import com.example.ui.components.Tactile3DButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralShadow
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SuccessMintDark
import com.example.ui.theme.SuccessMintShadow
import com.example.ui.theme.SuccessMintSoft
import com.example.ui.theme.VioletPrimary
import com.example.ui.viewmodel.ExerciseOutcome

enum class LessonMode {
    STANDARD_PATH,
    ADAPTIVE_REVIEW,
    HEART_RESCUE,
    UNIT_BOSS
}

@Composable
fun LessonRunnerScreen(
    title: String,
    lessonNode: LessonNode?,
    exercises: List<Exercise>,
    mode: LessonMode,
    startingHearts: Long,
    currentBuildSteps: Int = 0,
    onExit: () -> Unit,
    onCompleted: (
        earnedXp: Long,
        earnedGems: Long,
        accuracy: Int,
        heartsRemaining: Long,
        refillHearts: Boolean,
        outcomes: List<ExerciseOutcome>
    ) -> Unit
) {
    BackHandler { onExit() }

    val isBoss = mode == LessonMode.UNIT_BOSS
    val queue = remember(exercises) {
        mutableStateListOf<Exercise>().apply { addAll(exercises) }
    }
    var currentIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableLongStateOf(if (isBoss) 2L else startingHearts.coerceAtLeast(1L)) }
    var bossSecondsLeft by remember { mutableIntStateOf(90) }
    var bossFailed by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var combo by remember { mutableIntStateOf(0) }
    var firstTryCorrect by remember { mutableIntStateOf(0) }
    val totalInitial = remember(exercises) { exercises.size.coerceAtLeast(1) }
    val outcomes = remember { mutableStateListOf<ExerciseOutcome>() }

    var interactionState by remember { mutableStateOf(ExerciseInteractionState()) }
    var feedbackState by remember { mutableStateOf<Boolean?>(null) } // null = answering, true = right, false = wrong
    var cardStartTime by remember(currentIndex) { mutableLongStateOf(System.currentTimeMillis()) }
    var certainMode by remember(currentIndex) { mutableStateOf(false) }
    var showMentalHint by remember(currentIndex) { mutableStateOf(false) }
    var calibratedBonusXp by remember { mutableLongStateOf(0L) }
    var lastWasCertain by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(isBoss, finished, bossFailed) {
        if (isBoss) {
            while (!finished && !bossFailed && bossSecondsLeft > 0) {
                delay(1000L)
                bossSecondsLeft -= 1
                if (bossSecondsLeft <= 0) {
                    bossFailed = true
                    ArcadeSoundEngine.play(SoundCue.WRONG)
                }
            }
        }
    }

    val currentExercise = queue.getOrNull(currentIndex)

    if (bossFailed) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BytePortraitCard(
                    mood = ByteMood.ENCOURAGING,
                    contentDescription = "Byte encouraging you to retry the Boss Exam",
                    height = 164.dp
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Boss Exam Unfinished",
                    style = MaterialTheme.typography.displayLarge,
                    color = CoralError,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (bossSecondsLeft <= 0) "Time expired! Master the unit invariants and challenge the Boss again."
                    else "Out of Boss hearts! Review your missed concepts in the Mistake Vault and retry.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Tactile3DButton(
                    text = "RETURN TO PATH",
                    containerColor = CoralError,
                    shadowColor = CoralShadow,
                    onClick = onExit,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "boss_fail_exit_btn"
                )
            }
        }
        return
    }

    if (finished || currentExercise == null) {
        val accuracy = ((firstTryCorrect * 100) / totalInitial).coerceIn(0, 100)
        val baseXp = (30L + firstTryCorrect * 10L + calibratedBonusXp + if (accuracy == 100) 20L else 0L)
        val earnedXp = if (isBoss) baseXp * 2L else baseXp
        val earnedGems = when (mode) {
            LessonMode.HEART_RESCUE -> 5L
            LessonMode.UNIT_BOSS -> 25L
            else -> 15L
        }

        LaunchedEffect(Unit) {
            ByteHapticEngine.performMoodReaction(
                context = context,
                fallbackHaptic = haptic,
                mood = ByteMood.PROUD,
                isTap = false
            )
            ArcadeSoundEngine.play(SoundCue.BOSS_VICTORY)
        }

        LessonVictoryView(
            title = if (isBoss) "BOSS CONQUERED · $title" else title,
            earnedXp = earnedXp,
            accuracy = accuracy,
            refilledHearts = mode == LessonMode.HEART_RESCUE,
            isBossVictory = isBoss,
            currentBuildSteps = currentBuildSteps,
            onDone = {
                onCompleted(
                    earnedXp,
                    earnedGems,
                    accuracy,
                    if (isBoss) startingHearts else hearts,
                    mode == LessonMode.HEART_RESCUE,
                    outcomes.toList()
                )
            }
        )
        return
    }

    val progressFraction by animateFloatAsState(
        targetValue = (currentIndex.toFloat() / queue.size.coerceAtLeast(1).toFloat()).coerceIn(0.05f, 1f),
        label = "lesson_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            // Top HUD
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("lesson_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit lesson"
                    )
                }

                LinearProgressIndicator(
                    progress = { progressFraction },
                    color = EmeraldPrimary,
                    trackColor = MaterialTheme.colorScheme.outline,
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(999.dp))
                )

                Spacer(Modifier.width(10.dp))

                if (combo >= 2) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AmberGold.copy(alpha = 0.16f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Combo",
                                tint = AmberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "x$combo",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold
                            )
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                }

                if (isBoss) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Boss timer",
                            tint = if (bossSecondsLeft <= 15) CoralError else CobaltPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${bossSecondsLeft}s",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (bossSecondsLeft <= 15) CoralError else CobaltPrimary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }

                if (mode == LessonMode.STANDARD_PATH || isBoss) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Hearts remaining",
                            tint = CoralError,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = hearts.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            color = CoralError
                        )
                    }
                }
            }

            // Exercise Canvas
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBoss) "BOSS EXAM · ${title.uppercase()}" else title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isBoss) CobaltPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!isBoss) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (showMentalHint) VioletPrimary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (showMentalHint) VioletPrimary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .testTag("mental_model_hint_btn")
                                .clickable(enabled = feedbackState == null) {
                                    showMentalHint = !showMentalHint
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = "Toggle mental model hint",
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (showMentalHint) "HIDE HINT" else "MENTAL MODEL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VioletPrimary
                                )
                            }
                        }
                    }
                }

                if (showMentalHint) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VioletPrimary.copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = mentalModelHintFor(currentExercise.pillar),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                val lessonByteSnapshot = remember(
                    feedbackState,
                    showMentalHint,
                    combo,
                    isBoss,
                    bossSecondsLeft,
                    hearts
                ) {
                    ByteEmotionEngine.resolveLessonMood(
                        feedbackState = feedbackState,
                        showMentalHint = showMentalHint,
                        combo = combo,
                        isBoss = isBoss,
                        bossSecondsLeft = bossSecondsLeft,
                        hearts = hearts
                    )
                }
                ByteCompanionStrip(
                    snapshot = lessonByteSnapshot,
                    compact = true,
                    testTag = "lesson_byte_reaction_strip"
                )

                Spacer(Modifier.height(10.dp))

                ExerciseInteractiveCard(
                    exercise = currentExercise,
                    locked = feedbackState != null,
                    onStateChanged = { interactionState = it }
                )
                Spacer(Modifier.height(24.dp))
            }

            // Bottom Action / Sliding First-Principles Feedback Sheet
            if (feedbackState == null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        // Confidence Calibration Selector (Metacognition Loop)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ConfidencePill(
                                label = "GUESSING · 1x",
                                selected = !certainMode,
                                accent = EmeraldPrimary,
                                onClick = { certainMode = false },
                                modifier = Modifier.weight(1f),
                                testTag = "confidence_guessing_btn"
                            )
                            ConfidencePill(
                                label = "CERTAIN · 1.5x XP",
                                selected = certainMode,
                                accent = CobaltPrimary,
                                onClick = { certainMode = true },
                                modifier = Modifier.weight(1f),
                                testTag = "confidence_certain_btn"
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Tactile3DButton(
                            text = if (certainMode) "PROVE IT (1.5x XP)" else "CHECK ANSWER",
                            enabled = interactionState.canCheck,
                            containerColor = if (certainMode) CobaltPrimary else EmeraldPrimary,
                            shadowColor = if (certainMode) com.example.ui.theme.CobaltShadow else com.example.ui.theme.EmeraldShadow,
                            onClick = {
                                val isCorrect = interactionState.evaluateAnswer()
                                val fast = (System.currentTimeMillis() - cardStartTime) <= 10_000L
                                lastWasCertain = certainMode
                                outcomes.add(
                                    ExerciseOutcome(
                                        exercise = currentExercise,
                                        correct = isCorrect,
                                        fastResponse = fast
                                    )
                                )
                                if (isCorrect) {
                                    combo += 1
                                    if (currentIndex < totalInitial) firstTryCorrect += 1
                                    if (certainMode) calibratedBonusXp += 10L
                                    val answerMood = when {
                                        certainMode -> ByteMood.PROUD
                                        combo >= 2 -> ByteMood.HYPED
                                        else -> ByteMood.CHEERFUL
                                    }
                                    ByteHapticEngine.performCorrectAnswer(
                                        context = context,
                                        fallbackHaptic = haptic,
                                        combo = combo,
                                        calibratedProof = certainMode
                                    )
                                    ArcadeSoundEngine.playMoodReaction(
                                        mood = answerMood,
                                        isTap = false,
                                        comboStep = combo
                                    )
                                } else {
                                    combo = 0
                                    ByteHapticEngine.performWrongAnswer(
                                        context = context,
                                        fallbackHaptic = haptic,
                                        highStakes = isBoss || hearts <= 1L
                                    )
                                    ArcadeSoundEngine.play(SoundCue.WRONG)
                                    if (mode == LessonMode.STANDARD_PATH || isBoss) {
                                        hearts = (hearts - 1L).coerceAtLeast(0L)
                                    }
                                    if (isBoss && hearts <= 0L) {
                                        bossFailed = true
                                    } else if (!isBoss && queue.size < totalInitial + 4) {
                                        // Automatically re-queue missed card for active recall reinforcement!
                                        queue.add(currentExercise)
                                    }
                                }
                                feedbackState = isCorrect
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "lesson_check_button"
                        )
                    }
                }
            } else {
                val correct = feedbackState == true
                val feedbackHeadline = when {
                    correct && lastWasCertain -> "Calibrated Proof! +10 Bonus XP"
                    correct -> "Invariant Locked In!"
                    !correct && lastWasCertain -> "Illusion of Competence Caught!"
                    else -> "Not Quite — Learn the Law"
                }
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically { it / 2 }
                ) {
                    Surface(
                        color = if (correct) SuccessMintSoft else CoralSoft,
                        border = BorderStroke(
                            2.dp,
                            if (correct) SuccessMint else CoralError
                        ),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (correct) Icons.Default.CheckCircle else Icons.Default.Error,
                                    contentDescription = null,
                                    tint = if (correct) SuccessMintDark else CoralShadow,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = feedbackHeadline,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (correct) SuccessMintDark else CoralShadow
                                )
                            }
                            if (!correct && lastWasCertain) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "High confidence + wrong answer is how AI hallucinations slip into production. Inspect the invariant below:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberShadow
                                )
                            }
                            if (!correct && interactionState.correctAnswerSummary.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Correct: ${interactionState.correctAnswerSummary}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CoralShadow
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = currentExercise.firstPrincipleLaw,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (correct) SuccessMintDark else CoralShadow
                            )
                            Spacer(Modifier.height(14.dp))
                            Tactile3DButton(
                                text = if (currentIndex + 1 >= queue.size) "CLAIM REWARD" else "CONTINUE",
                                containerColor = if (correct) SuccessMint else CoralError,
                                shadowColor = if (correct) SuccessMintShadow else CoralShadow,
                                onClick = {
                                    feedbackState = null
                                    if (currentIndex + 1 >= queue.size) {
                                        finished = true
                                    } else {
                                        currentIndex += 1
                                        cardStartTime = System.currentTimeMillis()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "lesson_continue_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonVictoryView(
    title: String,
    earnedXp: Long,
    accuracy: Int,
    refilledHearts: Boolean,
    isBossVictory: Boolean = false,
    currentBuildSteps: Int = 0,
    onDone: () -> Unit
) {
    val buildDelta = if (isBossVictory) 2 else 1
    val beforeWorkshop = remember(currentBuildSteps) { ByteWorkshopEngine.resolveForSteps(currentBuildSteps) }
    val afterWorkshop = remember(currentBuildSteps, buildDelta) {
        ByteWorkshopEngine.resolveForSteps(currentBuildSteps + buildDelta)
    }
    val leveledUpTier = afterWorkshop.activeTier.tierIndex > beforeWorkshop.activeTier.tierIndex
    var victoryTap by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.5.dp,
                        if (leveledUpTier) AmberGold else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .testTag("victory_byte_action_figure")
                        .clickable {
                            victoryTap += 1
                            ArcadeSoundEngine.play(SoundCue.TAP)
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ByteActionFigureCanvas(
                            mood = ByteMood.PROUD,
                            tier = afterWorkshop.activeTier,
                            visualStage = afterWorkshop.visualStage,
                            celebrationBoost = true,
                            actionTrigger = victoryTap
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (leveledUpTier) AmberGold else EmeraldPrimary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = if (leveledUpTier) {
                                    "NEW TIER · ${afterWorkshop.activeTier.code}"
                                } else {
                                    "+$buildDelta WORKBENCH PART"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = when {
                        leveledUpTier -> "Built ${afterWorkshop.activeTier.inventionName}!"
                        isBossVictory -> "Boss Crown Won!"
                        refilledHearts -> "Hearts Refilled!"
                        else -> "Lesson Complete!"
                    },
                    style = MaterialTheme.typography.displayLarge,
                    color = AmberGold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (leveledUpTier) {
                        "Byte upgraded to ${afterWorkshop.activeTier.code} (${afterWorkshop.activeTier.figureGear}) — ${afterWorkshop.activeTier.tagline}."
                    } else {
                        "Byte added +$buildDelta part to ${afterWorkshop.activeTier.code} ${afterWorkshop.activeTier.inventionName} (${afterWorkshop.progressBadge})."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(22.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    VictoryMetricCard(
                        label = "TOTAL XP",
                        value = "+$earnedXp",
                        accent = AmberGold,
                        modifier = Modifier.weight(1f)
                    )
                    VictoryMetricCard(
                        label = "ACCURACY",
                        value = "$accuracy%",
                        accent = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    VictoryMetricCard(
                        label = "STATUS",
                        value = if (refilledHearts) "5 HEARTS" else "SYNCED",
                        accent = VioletPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Tactile3DButton(
                text = "BACK TO PATH",
                onClick = onDone,
                containerColor = CobaltPrimary,
                shadowColor = com.example.ui.theme.CobaltShadow,
                modifier = Modifier.fillMaxWidth(),
                testTag = "victory_done_button"
            )
        }
    }
}

@Composable
private fun VictoryMetricCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, accent)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ConfidencePill(
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun mentalModelHintFor(pillar: PrinciplePillar): String = when (pillar) {
    PrinciplePillar.MEMORY_LAYOUT ->
        "First-Principles Hint: Picture flat bytes in RAM — ask whether values are copied inline or referenced by a pointer on the heap."
    PrinciplePillar.LOOP_INVARIANT ->
        "First-Principles Hint: Check what stays true BEFORE the loop, DURING every iteration, and at the exact boundary (0, n-1, empty)."
    PrinciplePillar.TIME_SPACE ->
        "First-Principles Hint: Count operations as N scales 10x — does the work stay flat, halve each step, scan once, or multiply nested?"
    PrinciplePillar.CALL_STACK ->
        "First-Principles Hint: Trace the LIFO stack frames — what base case stops the stack from growing, and what unwinds on return?"
    PrinciplePillar.TYPE_SOUNDNESS ->
        "First-Principles Hint: Ask what the compiler can prove statically vs. what can explode at runtime (nulls, narrowing, or erased types)."
    PrinciplePillar.CONCURRENCY ->
        "First-Principles Hint: Ask which queue runs first (call stack -> microtasks -> timers) or which goroutine/thread owns shared mutable state."
    PrinciplePillar.AI_CODE_AUDIT ->
        "First-Principles Hint: AI writes plausible syntax fast — hunt for silent off-by-ones, hidden O(n²) loops, stale closures, or unguarded edges."
}
