package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.ArcadeSoundEngine
import com.example.audio.ByteHapticEngine
import com.example.audio.SoundCue
import com.example.domain.ByteCraftTier
import com.example.domain.ByteEmotionSnapshot
import com.example.domain.ByteMood
import com.example.domain.ByteWorkshopState
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.SuccessMint

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.domain.DayTimePhase
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

/**
 * Clean hardware workbench stage showing Byte's animated action figure building
 * the active MK invention, synced to the user's real local time of day.
 * Tap Byte to cycle poses cleanly; open Studio to browse all 9 moods & 6 MK tiers.
 */
@Composable
fun ByteActionFigureWorkbenchCard(
    emotion: ByteEmotionSnapshot,
    workshop: ByteWorkshopState,
    calmMode: Boolean,
    onOpenEvolutionShelf: () -> Unit,
    modifier: Modifier = Modifier,
    streakDays: Int = 0,
    testTag: String = "byte_action_figure_workbench"
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var tapCount by remember(workshop.activeTier) { mutableIntStateOf(0) }
    var activePose by remember(workshop.activeTier) { mutableStateOf(ByteActionPose.CRAFT) }
    var localClock by remember { mutableStateOf(DayTimePhase.formattedLocalClock()) }
    LaunchedEffect(Unit) {
        while (true) {
            localClock = DayTimePhase.formattedLocalClock()
            delay(30_000L)
        }
    }

    val activeAccent = if (calmMode) FocusTeal else EmeraldPrimary

    val liveLine = remember(emotion, workshop.activeTier, tapCount, activePose) {
        when {
            tapCount == 0 -> emotion.caption
            activePose == ByteActionPose.WAVE -> "Ribbit. Ready whenever you want to run a quick trace."
            activePose == ByteActionPose.SCAN -> "Inspecting ${workshop.activeTier.inventionName} boundaries."
            activePose == ByteActionPose.CHEER -> "${workshop.activeTier.code} assembly online."
            else -> {
                val lines = workshop.activeTier.craftingLines
                lines[(tapCount - 1) % lines.size]
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${workshop.activeTier.inventionName} · ${emotion.timePhase.label} $localClock",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .testTag("open_byte_workshop_shelf_btn")
                        .clickable(role = Role.Button) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            ArcadeSoundEngine.play(SoundCue.TAP)
                            onOpenEvolutionShelf()
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "Open Mascot Studio",
                            tint = activeAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Studio",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Clean interactive stage (tap Byte directly to cycle pose cleanly)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (calmMode) 114.dp else 132.dp)
                    .testTag("byte_action_figure_stage_tap")
                    .clickable(role = Role.Button) {
                        tapCount += 1
                        val poses = ByteActionPose.entries
                        val nextPose = poses[(poses.indexOf(activePose) + 1) % poses.size]
                        activePose = nextPose
                        val reactionMood = when {
                            calmMode -> ByteMood.CALM_ZEN
                            nextPose == ByteActionPose.CHEER -> ByteMood.PROUD
                            nextPose == ByteActionPose.SCAN -> ByteMood.THINKING
                            nextPose == ByteActionPose.WAVE -> ByteMood.CHEERFUL
                            else -> emotion.mood
                        }
                        ByteHapticEngine.performMoodReaction(context, haptic, reactionMood, isTap = true)
                        ArcadeSoundEngine.playMoodReaction(reactionMood, isTap = true)
                    }
            ) {
                ByteActionFigureCanvas(
                    mood = emotion.mood,
                    tier = workshop.activeTier,
                    visualStage = workshop.visualStage,
                    calmMode = calmMode,
                    actionPose = activePose,
                    timePhase = emotion.timePhase,
                    streakDays = streakDays,
                    actionTrigger = tapCount
                )
            }

            Spacer(Modifier.height(8.dp))

            AnimatedContent(
                targetState = liveLine,
                label = "byte_workshop_line"
            ) { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!calmMode) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = { workshop.tierProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = activeAccent,
                        trackColor = MaterialTheme.colorScheme.outline
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (workshop.nextTier == null) {
                            "${workshop.activeTier.code} · Max"
                        } else {
                            "${workshop.activeTier.code} · ${workshop.partsInTier}/${workshop.partsRequiredForNext}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Clean Mascot Studio & Evolution Sheet: inspect Figure vs Bust animations,
 * 4 action poses, all 9 moods, 5 portraits, and MK-I -> MK-VI builds.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ByteWorkshopCollectionSheet(
    workshop: ByteWorkshopState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val timePhase = remember { DayTimePhase.current() }
    var previewTier by remember(workshop.activeTier) { mutableStateOf(workshop.activeTier) }
    var previewMood by remember { mutableStateOf(ByteMood.CHEERFUL) }
    var previewPose by remember { mutableStateOf(ByteActionPose.CRAFT) }
    var showBustCloseup by remember { mutableStateOf(false) }
    var testPoseCount by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Byte Studio",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${timePhase.label} · ${DayTimePhase.formattedLocalClock()} · ${workshop.unlockedTiers.size}/6",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(10.dp))

            // Clean Figure vs Bust toggle
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(false to "Action figure", true to "Closeup").forEach { (isBust, label) ->
                    val selected = showBustCloseup == isBust
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_view_mode_${if (isBust) "bust" else "figure"}")
                            .clickable(role = Role.Button) {
                                showBustCloseup = isBust
                                testPoseCount += 1
                                ArcadeSoundEngine.play(SoundCue.TAP)
                            }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Live Interactive Stage
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .testTag("workshop_sheet_preview_stage")
                    .clickable(role = Role.Button) {
                        testPoseCount += 1
                        ByteHapticEngine.performMoodReaction(context, haptic, previewMood, isTap = true)
                        ArcadeSoundEngine.playMoodReaction(previewMood, isTap = true)
                    }
            ) {
                if (showBustCloseup) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ByteMascotCanvas(
                            mood = previewMood,
                            size = 112.dp,
                            pokeTrigger = testPoseCount
                        )
                    }
                } else {
                    ByteActionFigureCanvas(
                        mood = previewMood,
                        tier = previewTier,
                        visualStage = if (previewTier == workshop.activeTier) workshop.visualStage else 4,
                        calmMode = previewMood == ByteMood.CALM_ZEN,
                        celebrationBoost = previewMood == ByteMood.PROUD || previewMood == ByteMood.HYPED,
                        actionPose = previewPose,
                        timePhase = timePhase,
                        actionTrigger = testPoseCount
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Clean Action Poses row
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ByteActionPose.entries.forEach { pose ->
                    val selected = previewPose == pose && !showBustCloseup
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.dp,
                            if (selected) EmeraldPrimary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_pose_${pose.name}")
                            .clickable(role = Role.Button) {
                                showBustCloseup = false
                                previewPose = pose
                                testPoseCount += 1
                                val poseMood = when (pose) {
                                    ByteActionPose.CHEER -> ByteMood.PROUD
                                    ByteActionPose.SCAN -> ByteMood.THINKING
                                    ByteActionPose.WAVE -> ByteMood.CHEERFUL
                                    ByteActionPose.CRAFT -> previewMood
                                }
                                ByteHapticEngine.performMoodReaction(context, haptic, poseMood, isTap = true)
                                ArcadeSoundEngine.playMoodReaction(poseMood, isTap = true)
                            }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            Text(
                                text = pose.label.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Moods",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ByteMood.entries.forEach { mood ->
                    val selected = previewMood == mood
                    val pillAccent = byteMoodAccent(mood)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) pillAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.dp,
                            if (selected) pillAccent else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .testTag("studio_mood_${mood.name}")
                            .clickable(role = Role.Button) {
                                previewMood = mood
                                testPoseCount += 1
                                ByteHapticEngine.performMoodReaction(context, haptic, mood, isTap = true)
                                ArcadeSoundEngine.playMoodReaction(mood, isTap = true)
                            }
                    ) {
                        Text(
                            text = mood.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Portraits",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))

            val portraitShowcase = remember {
                listOf(
                    Triple(R.drawable.img_mascot_welcome_1796825070106, "Ready", ByteMood.CHEERFUL),
                    Triple(R.drawable.byte_mascot_thinking_1796872146564, "Thinking", ByteMood.THINKING),
                    Triple(R.drawable.img_mascot_focus_1796825070774, "Zen Flow", ByteMood.CALM_ZEN),
                    Triple(R.drawable.byte_mascot_determined_1796872146063, "Locked In", ByteMood.DETERMINED),
                    Triple(R.drawable.img_mascot_victory_1796825068623, "Victory", ByteMood.PROUD)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                portraitShowcase.forEach { (resId, caption, syncMood) ->
                    val isMatched = previewMood == syncMood
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            if (isMatched) 1.5.dp else 1.dp,
                            if (isMatched) byteMoodAccent(syncMood) else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .width(96.dp)
                            .testTag("studio_portrait_${syncMood.name}")
                            .clickable(role = Role.Button) {
                                previewMood = syncMood
                                testPoseCount += 1
                                ByteHapticEngine.performMoodReaction(context, haptic, syncMood, isTap = true)
                                ArcadeSoundEngine.playMoodReaction(syncMood, isTap = true)
                            }
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = "Byte portrait: $caption",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(70.dp)
                            )
                            Text(
                                text = caption,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isMatched) byteMoodAccent(syncMood) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(12.dp))

            Text(
                text = "Workbench tiers",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))

            ByteCraftTier.entries.forEach { tier ->
                val unlocked = tier.minBuildSteps <= workshop.totalBuildSteps
                val isCurrent = tier == workshop.activeTier
                val isSelected = tier == previewTier

                TactileOptionCard(
                    selected = isSelected,
                    onClick = {
                        previewTier = tier
                        showBustCloseup = false
                        testPoseCount += 1
                        ArcadeSoundEngine.play(SoundCue.TAP)
                    },
                    accentColor = if (unlocked) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp),
                    testTag = "workshop_tier_row_${tier.code}"
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isCurrent) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = tier.code,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tier.inventionName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = tier.figureGear,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (unlocked) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Unlocked",
                                tint = SuccessMint,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${tier.minBuildSteps}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
