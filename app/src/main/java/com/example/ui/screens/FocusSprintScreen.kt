package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import com.example.BuildConfig
import com.example.R
import com.example.audio.ArcadeSoundEngine
import com.example.audio.ByteHapticEngine
import com.example.audio.SoundCue
import com.example.data.HabitState
import com.example.domain.ByteEmotionEngine
import com.example.domain.ByteMood
import com.example.domain.ByteWorkshopEngine
import com.example.domain.CurriculumCatalog
import com.example.domain.DayTimePhase
import com.example.domain.Exercise
import com.example.domain.Sm2CognitiveEngine
import com.example.ui.components.ByteActionFigureCanvas
import com.example.ui.components.ByteActionPose
import com.example.ui.components.ByteCompanionStrip
import com.example.ui.components.ByteMascotCanvas
import com.example.ui.components.BytePortraitCard
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOptionCard
import com.example.ui.theme.CloudMuted
import com.example.ui.theme.CloudText
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FocusBorder
import com.example.ui.theme.FocusCanvas
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.FocusTealShadow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.viewmodel.CodeHopDashboardData
import com.example.ui.viewmodel.ExerciseOutcome
import kotlinx.coroutines.delay

enum class FocusScope(val label: String) {
    WEAK_SPOTS("Weakest First Principles"),
    ACTIVE_TRACK("Current Track Deep Dive"),
    ALL_TRACKS("Cross-Language Mastery")
}

@Composable
fun FocusHubScreen(
    data: CodeHopDashboardData,
    habitState: HabitState,
    customFocusIntention: String,
    onUpdateFocusIntention: (String) -> Unit,
    onStartSprint: (minutes: Int, scope: FocusScope, strictZen: Boolean) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var selectedMinutes by remember { mutableIntStateOf(data.profile.dailyMinutes.toInt().coerceIn(3, 15)) }
    var selectedScope by remember { mutableStateOf(FocusScope.WEAK_SPOTS) }
    var strictZen by remember { mutableStateOf(true) }
    var focusTapCount by remember { mutableIntStateOf(0) }
    var focusPose by remember { mutableStateOf(ByteActionPose.CRAFT) }
    var inhalePhase by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000L)
            inhalePhase = !inhalePhase
        }
    }
    val workshopState = remember(data.profile, habitState) {
        ByteWorkshopEngine.resolve(data.profile, habitState)
    }
    val timePhase = remember { DayTimePhase.current() }
    val presetIntentions = remember {
        listOf(
            "Verify invariants before trusting code",
            "Spot O(n²) & memory traps fast",
            "Zero distractions — pure deep flow"
        )
    }
    val tipIndex = remember(data.profile.focusMinutesTotal) {
        (data.profile.focusMinutesTotal.toInt() % CurriculumCatalog.attentionScienceTips.size)
    }
    val scienceTip = CurriculumCatalog.attentionScienceTips[tipIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FocusCanvas),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Interactive rhythmic breathing Byte Action-Figure stage for Focus Mode
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = FocusSurface,
                border = BorderStroke(1.dp, FocusBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_byte_breathing_stage")
                    .clickable(role = Role.Button) {
                        focusTapCount += 1
                        val poses = ByteActionPose.entries
                        focusPose = poses[(poses.indexOf(focusPose) + 1) % poses.size]
                        ByteHapticEngine.performMoodReaction(context, haptic, ByteMood.CALM_ZEN, isTap = true)
                        ArcadeSoundEngine.playMoodReaction(ByteMood.CALM_ZEN, isTap = true)
                    }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (inhalePhase) "Breathe in · ${timePhase.label}" else "Breathe out · ${timePhase.label}",
                            style = MaterialTheme.typography.titleSmall,
                            color = FocusTeal
                        )
                        Text(
                            text = "${workshopState.activeTier.code} · ${data.profile.streakDays}d streak",
                            style = MaterialTheme.typography.bodySmall,
                            color = CloudMuted
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                    ) {
                        ByteActionFigureCanvas(
                            mood = ByteMood.CALM_ZEN,
                            tier = workshopState.activeTier,
                            visualStage = workshopState.visualStage,
                            calmMode = true,
                            actionPose = focusPose,
                            timePhase = timePhase,
                            streakDays = data.profile.streakDays.toInt(),
                            actionTrigger = focusTapCount,
                            darkSurface = true
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            ByteCompanionStrip(
                snapshot = remember(strictZen) {
                    ByteEmotionEngine.resolveFocusMood(strictZen = strictZen, active = false)
                },
                compact = true,
                darkSurface = true,
                testTag = "focus_hub_byte_strip"
            )

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Focus Sprint",
                    style = MaterialTheme.typography.headlineLarge,
                    color = CloudText
                )
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CloudMuted
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Zero hearts lost. Zero leaderboard noise. Pure invariant drilling at your learning edge.",
                style = MaterialTheme.typography.bodyMedium,
                color = CloudMuted
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Duration",
                style = MaterialTheme.typography.titleSmall,
                color = CloudText
            )
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(3, 5, 10, 15).forEach { mins ->
                    TactileOptionCard(
                        selected = selectedMinutes == mins,
                        onClick = { selectedMinutes = mins },
                        accentColor = FocusTeal,
                        surfaceColor = FocusSurface,
                        borderColor = FocusBorder,
                        shadowColor = FocusBorder,
                        modifier = Modifier.weight(1f),
                        testTag = "focus_min_$mins"
                    ) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selectedMinutes == mins) FocusTeal else CloudText
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Focus target",
                style = MaterialTheme.typography.titleSmall,
                color = CloudText
            )
            Spacer(Modifier.height(8.dp))
            FocusScope.entries.forEach { scope ->
                TactileOptionCard(
                    selected = selectedScope == scope,
                    onClick = { selectedScope = scope },
                    accentColor = FocusTeal,
                    surfaceColor = FocusSurface,
                    borderColor = FocusBorder,
                    shadowColor = FocusBorder,
                    modifier = Modifier.padding(bottom = 8.dp),
                    testTag = "focus_scope_${scope.name}"
                ) {
                    Text(
                        text = scope.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = CloudText
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Intention",
                style = MaterialTheme.typography.titleSmall,
                color = CloudText
            )
            Spacer(Modifier.height(8.dp))
            presetIntentions.forEach { intent ->
                TactileOptionCard(
                    selected = customFocusIntention == intent,
                    onClick = { onUpdateFocusIntention(intent) },
                    accentColor = FocusTeal,
                    surfaceColor = FocusSurface,
                    borderColor = FocusBorder,
                    shadowColor = FocusBorder,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = intent,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (customFocusIntention == intent) FocusTeal else CloudText
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = FocusSurface,
                border = BorderStroke(1.dp, FocusBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Strict Zen Mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = CloudText
                        )
                        Text(
                            text = "Mute chimes & hide XP/counts during the sprint",
                            style = MaterialTheme.typography.bodySmall,
                            color = CloudMuted
                        )
                    }
                    Switch(
                        checked = strictZen,
                        onCheckedChange = { strictZen = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = FocusTeal),
                        modifier = Modifier.testTag("strict_zen_switch")
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = FocusSurface,
                border = BorderStroke(1.dp, FocusBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "Attention science insight",
                        tint = FocusTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = scienceTip.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = CloudText
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = scienceTip.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = CloudMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Tactile3DButton(
                text = "BEGIN ${selectedMinutes}M DEEP SPRINT",
                onClick = { onStartSprint(selectedMinutes, selectedScope, strictZen) },
                containerColor = FocusTeal,
                shadowColor = FocusTealShadow,
                modifier = Modifier.fillMaxWidth(),
                testTag = "start_focus_sprint_button"
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun ActiveFocusSprintScreen(
    durationMinutes: Int,
    scope: FocusScope,
    strictZen: Boolean,
    data: CodeHopDashboardData,
    onExit: () -> Unit,
    onComplete: (minutesCompleted: Int, earnedXp: Long, outcomes: List<ExerciseOutcome>) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    BackHandler { onExit() }

    DisposableEffect(strictZen) {
        ArcadeSoundEngine.setZenSuppressed(strictZen)
        onDispose { ArcadeSoundEngine.setZenSuppressed(false) }
    }

    val pool = remember(scope, data.activeTrack.id) {
        when (scope) {
            FocusScope.ACTIVE_TRACK -> CurriculumCatalog.exercisesForTrack(data.activeTrack.id)
            FocusScope.WEAK_SPOTS, FocusScope.ALL_TRACKS -> CurriculumCatalog.allExercises
        }
    }

    val totalSeconds = remember(durationMinutes) { durationMinutes * 60 }
    var remainingSeconds by remember(durationMinutes) { mutableIntStateOf(totalSeconds) }
    var rollingStreak by remember { mutableIntStateOf(0) }
    var recentMisses by remember { mutableIntStateOf(0) }
    val seenIds = remember { mutableStateListOf<String>() }
    val outcomes = remember { mutableStateListOf<ExerciseOutcome>() }

    var currentExercise by remember {
        mutableStateOf(
            Sm2CognitiveEngine.selectFlowQueue(
                pool = pool,
                topicMastery = data.topicMastery,
                mistakes = data.mistakes,
                rollingStreak = 0,
                recentMisses = 0,
                alreadySeenIds = emptySet()
            )
        )
    }
    var interactionState by remember { mutableStateOf(ExerciseInteractionState()) }
    var feedback by remember { mutableStateOf<Boolean?>(null) }
    var cardStartMs by remember(currentExercise.id) { mutableLongStateOf(System.currentTimeMillis()) }
    var sprintFinished by remember { mutableStateOf(false) }

    LaunchedEffect(sprintFinished) {
        while (!sprintFinished && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds <= 0) {
                sprintFinished = true
            }
        }
    }

    if (sprintFinished) {
        val elapsedMins = ((totalSeconds - remainingSeconds) / 60).coerceAtLeast(1)
        val solved = outcomes.count { it.correct }
        val accuracy = if (outcomes.isEmpty()) 100 else (solved * 100) / outcomes.size
        val earnedXp = (elapsedMins * 15L + solved * 8L)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FocusCanvas)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BytePortraitCard(
                    mood = ByteMood.CALM_ZEN,
                    contentDescription = "Byte calm after focus sprint completion",
                    height = 172.dp,
                    darkSurface = true
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "Deep Focus Complete",
                    style = MaterialTheme.typography.displayLarge,
                    color = FocusTeal
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "$elapsedMins focused min · $solved invariants verified · $accuracy% accuracy",
                    style = MaterialTheme.typography.titleMedium,
                    color = CloudText,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Tactile3DButton(
                    text = "SAVE FLOW SESSION",
                    containerColor = FocusTeal,
                    shadowColor = FocusTealShadow,
                    onClick = { onComplete(elapsedMins, earnedXp, outcomes.toList()) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "focus_save_button"
                )
            }
        }
        return
    }

    val breathe by rememberInfiniteTransition(label = "breathe").animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Reverse),
        label = "breathe_alpha"
    )
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timeText = String.format("%02d:%02d", mins, secs)
    val progress = 1f - (remainingSeconds.toFloat() / totalSeconds.coerceAtLeast(1).toFloat())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FocusCanvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            // Minimal Zen Header with Breathing Halo Timer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                IconButton(
                    onClick = { sprintFinished = true },
                    modifier = Modifier.testTag("focus_finish_early_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "End Focus Sprint",
                        tint = CloudMuted
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(42.dp)) {
                            drawCircle(
                                color = FocusTeal.copy(alpha = breathe * 0.28f),
                                style = Stroke(width = 8f)
                            )
                            drawArc(
                                color = FocusTeal,
                                startAngle = -90f,
                                sweepAngle = progress * 360f,
                                useCenter = false,
                                style = Stroke(width = 6f, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = CloudText
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "FLOW LOCK-IN",
                            style = MaterialTheme.typography.labelSmall,
                            color = FocusTeal
                        )
                        if (!strictZen) {
                            Text(
                                text = "${outcomes.count { it.correct }} solved · ${currentExercise.difficulty.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CloudMuted
                            )
                        } else {
                            Text(
                                text = "Zen Mode · Zero distractions",
                                style = MaterialTheme.typography.bodySmall,
                                color = CloudMuted
                            )
                        }
                    }
                }

                ByteMascotCanvas(
                    mood = ByteMood.CALM_ZEN,
                    size = 44.dp,
                    modifier = Modifier.testTag("focus_active_byte_canvas")
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                ExerciseInteractiveCard(
                    exercise = currentExercise,
                    locked = feedback != null,
                    darkZenSurface = true,
                    onStateChanged = { interactionState = it }
                )
                Spacer(Modifier.height(20.dp))
            }

            Surface(
                color = FocusSurface,
                border = BorderStroke(1.dp, FocusBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    if (feedback != null) {
                        val right = feedback == true
                        Text(
                            text = if (right) "Flow Maintained — First-Principle Law:" else "Invariant Check:",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (right) SuccessMint else CoralError
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = currentExercise.firstPrincipleLaw,
                            style = MaterialTheme.typography.bodySmall,
                            color = CloudText
                        )
                        Spacer(Modifier.height(12.dp))
                        Tactile3DButton(
                            text = "NEXT FLOW CARD",
                            containerColor = FocusTeal,
                            shadowColor = FocusTealShadow,
                            onClick = {
                                feedback = null
                                seenIds.add(currentExercise.id)
                                currentExercise = Sm2CognitiveEngine.selectFlowQueue(
                                    pool = pool,
                                    topicMastery = data.topicMastery,
                                    mistakes = data.mistakes,
                                    rollingStreak = rollingStreak,
                                    recentMisses = recentMisses,
                                    alreadySeenIds = seenIds.toSet()
                                )
                                cardStartMs = System.currentTimeMillis()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "focus_next_btn"
                        )
                    } else {
                        Tactile3DButton(
                            text = "VERIFY INVARIANT",
                            enabled = interactionState.canCheck,
                            containerColor = FocusTeal,
                            shadowColor = FocusTealShadow,
                            onClick = {
                                val right = interactionState.evaluateAnswer()
                                val fast = (System.currentTimeMillis() - cardStartMs) <= 10_000L
                                outcomes.add(ExerciseOutcome(currentExercise, right, fast))
                                if (right) {
                                    rollingStreak += 1
                                    recentMisses = 0
                                    ByteHapticEngine.performCorrectAnswer(context, haptic, combo = rollingStreak)
                                    ArcadeSoundEngine.playMoodReaction(
                                        mood = if (rollingStreak >= 3) ByteMood.HYPED else ByteMood.CALM_ZEN,
                                        isTap = false,
                                        comboStep = rollingStreak
                                    )
                                } else {
                                    rollingStreak = 0
                                    recentMisses += 1
                                    ByteHapticEngine.performWrongAnswer(context, haptic, highStakes = false)
                                    ArcadeSoundEngine.play(SoundCue.WRONG)
                                }
                                feedback = right
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "focus_verify_btn"
                        )
                    }
                }
            }
        }
    }
}
