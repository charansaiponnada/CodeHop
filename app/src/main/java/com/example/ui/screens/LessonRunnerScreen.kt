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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.Exercise
import com.example.domain.LessonNode
import com.example.ui.components.Tactile3DButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralShadow
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.VioletPrimary
import com.example.ui.viewmodel.ExerciseOutcome

enum class LessonMode {
    STANDARD_PATH,
    ADAPTIVE_REVIEW,
    HEART_RESCUE
}

@Composable
fun LessonRunnerScreen(
    title: String,
    lessonNode: LessonNode?,
    exercises: List<Exercise>,
    mode: LessonMode,
    startingHearts: Long,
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

    val queue = remember(exercises) {
        mutableStateListOf<Exercise>().apply { addAll(exercises) }
    }
    var currentIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableLongStateOf(startingHearts.coerceAtLeast(1L)) }
    var combo by remember { mutableIntStateOf(0) }
    var firstTryCorrect by remember { mutableIntStateOf(0) }
    val totalInitial = remember(exercises) { exercises.size.coerceAtLeast(1) }
    val outcomes = remember { mutableStateListOf<ExerciseOutcome>() }

    var interactionState by remember { mutableStateOf(ExerciseInteractionState()) }
    var feedbackState by remember { mutableStateOf<Boolean?>(null) } // null = answering, true = right, false = wrong
    var cardStartTime by remember(currentIndex) { mutableLongStateOf(System.currentTimeMillis()) }
    var finished by remember { mutableStateOf(false) }

    val currentExercise = queue.getOrNull(currentIndex)

    if (finished || currentExercise == null) {
        val accuracy = ((firstTryCorrect * 100) / totalInitial).coerceIn(0, 100)
        val earnedXp = (30L + firstTryCorrect * 10L + if (accuracy == 100) 20L else 0L)
        val earnedGems = if (mode == LessonMode.HEART_RESCUE) 5L else 15L

        LessonVictoryView(
            title = title,
            earnedXp = earnedXp,
            accuracy = accuracy,
            refilledHearts = mode == LessonMode.HEART_RESCUE,
            onDone = {
                onCompleted(
                    earnedXp,
                    earnedGems,
                    accuracy,
                    hearts,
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

                if (mode == LessonMode.STANDARD_PATH) {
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
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))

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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Tactile3DButton(
                            text = "CHECK ANSWER",
                            enabled = interactionState.canCheck,
                            onClick = {
                                val isCorrect = interactionState.evaluateAnswer()
                                val fast = (System.currentTimeMillis() - cardStartTime) <= 10_000L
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
                                } else {
                                    combo = 0
                                    if (mode == LessonMode.STANDARD_PATH) {
                                        hearts = (hearts - 1L).coerceAtLeast(0L)
                                    }
                                    // Automatically re-queue missed card for active recall reinforcement!
                                    if (queue.size < totalInitial + 4) {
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
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically { it / 2 }
                ) {
                    Surface(
                        color = if (correct) EmeraldSoft else CoralSoft,
                        border = BorderStroke(
                            2.dp,
                            if (correct) EmeraldPrimary else CoralError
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
                                    tint = if (correct) EmeraldDark else CoralShadow,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (correct) "Invariant Locked In!" else "Not Quite — Learn the Law",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (correct) EmeraldDark else CoralShadow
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
                                color = if (correct) EmeraldDark else CoralShadow
                            )
                            Spacer(Modifier.height(14.dp))
                            Tactile3DButton(
                                text = if (currentIndex + 1 >= queue.size) "CLAIM REWARD" else "CONTINUE",
                                containerColor = if (correct) EmeraldPrimary else CoralError,
                                shadowColor = if (correct) EmeraldShadow else CoralShadow,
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
    onDone: () -> Unit
) {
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
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_victory_1796825068623),
                    contentDescription = "Byte celebrating with a golden trophy",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(210.dp)
                        .clip(RoundedCornerShape(28.dp))
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    text = if (refilledHearts) "Hearts Refilled!" else "Lesson Complete!",
                    style = MaterialTheme.typography.displayLarge,
                    color = AmberGold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "SM-2 spaced repetition updated — your forgetting curve just flattened.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))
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
