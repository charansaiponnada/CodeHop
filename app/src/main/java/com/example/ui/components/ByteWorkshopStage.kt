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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.ArcadeSoundEngine
import com.example.audio.SoundCue
import com.example.domain.ByteCraftTier
import com.example.domain.ByteEmotionSnapshot
import com.example.domain.ByteMood
import com.example.domain.ByteWorkshopState
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.SuccessMint

/**
 * Interactive hardware workbench stage showing Byte's animated articulated action figure
 * actively building the current MK invention. Tap to trigger an action pose & cycle status,
 * or open the full MK-I -> MK-VI evolution shelf.
 */
@Composable
fun ByteActionFigureWorkbenchCard(
    emotion: ByteEmotionSnapshot,
    workshop: ByteWorkshopState,
    calmMode: Boolean,
    onOpenEvolutionShelf: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "byte_action_figure_workbench"
) {
    val haptic = LocalHapticFeedback.current
    var tapCount by remember(workshop.activeTier) { mutableIntStateOf(0) }
    var activePose by remember(workshop.activeTier) { mutableStateOf(ByteActionPose.CRAFT) }
    val activeAccent = if (calmMode) FocusTeal else EmeraldPrimary

    val liveLine = remember(emotion, workshop.activeTier, tapCount, activePose) {
        when {
            activePose == ByteActionPose.WAVE -> "Ribbit! Ready to hop into your next first-principles drill."
            activePose == ByteActionPose.SCAN -> "Scanning ${workshop.activeTier.inventionName} joints & timing invariants."
            activePose == ByteActionPose.CHEER -> "${workshop.activeTier.code} action rig online — every session levels me up!"
            tapCount > 0 -> {
                val lines = workshop.activeTier.craftingLines
                lines[(tapCount - 1) % lines.size]
            }
            else -> emotion.caption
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
            // Top technical spec header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(activeAccent)
                    )
                    Text(
                        text = "${workshop.activeTier.code} // ${workshop.activeTier.inventionName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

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
                            contentDescription = "Inspect Byte action figure upgrades",
                            tint = activeAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "SHELF",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Live animated articulated action-figure stage (tappable!)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (calmMode) 114.dp else 136.dp)
                    .testTag("byte_action_figure_stage_tap")
                    .clickable(role = Role.Button) {
                        tapCount += 1
                        val poses = ByteActionPose.entries
                        activePose = poses[(poses.indexOf(activePose) + 1) % poses.size]
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        ArcadeSoundEngine.play(SoundCue.TAP)
                    }
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    ByteActionFigureCanvas(
                        mood = emotion.mood,
                        tier = workshop.activeTier,
                        visualStage = workshop.visualStage,
                        calmMode = calmMode,
                        actionPose = activePose,
                        actionTrigger = tapCount
                    )
                    Text(
                        text = if (calmMode) "ZEN BENCH" else emotion.moodTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                    Text(
                        text = activePose.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAccent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }

            if (!calmMode) {
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ByteActionPose.entries.forEach { pose ->
                        val isSelected = activePose == pose
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSelected) activeAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) activeAccent else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("byte_pose_btn_${pose.name}")
                                .clickable(role = Role.Button) {
                                    activePose = pose
                                    tapCount += 1
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    ArcadeSoundEngine.play(SoundCue.TAP)
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 5.dp)
                            ) {
                                Text(
                                    text = pose.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Caption + next upgrade progress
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GEAR: ${workshop.activeTier.figureGear.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = workshop.progressBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAccent
                    )
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { workshop.tierProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = activeAccent,
                    trackColor = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

/**
 * Full MK-I -> MK-VI Action-Figure Evolution Shelf where users can inspect and preview
 * Byte animating with every higher-tier suit and hardware invention.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ByteWorkshopCollectionSheet(
    workshop: ByteWorkshopState,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var previewTier by remember(workshop.activeTier) { mutableStateOf(workshop.activeTier) }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BYTE ACTION-FIGURE WORKSHOP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${previewTier.code} · ${previewTier.inventionName}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${workshop.unlockedTiers.size}/6 BUILT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Live interactive preview of whichever MK tier the user taps below
            val isPreviewUnlocked = previewTier.minBuildSteps <= workshop.totalBuildSteps
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .testTag("workshop_sheet_preview_stage")
                    .clickable(role = Role.Button) {
                        testPoseCount += 1
                        ArcadeSoundEngine.play(SoundCue.TAP)
                    }
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    ByteActionFigureCanvas(
                        mood = if (isPreviewUnlocked) ByteMood.PROUD else ByteMood.DETERMINED,
                        tier = previewTier,
                        visualStage = if (previewTier == workshop.activeTier) workshop.visualStage else 4,
                        actionTrigger = testPoseCount
                    )
                    Text(
                        text = if (isPreviewUnlocked) "UNLOCKED · TAP TO POSE" else "PREVIEW · ${previewTier.minBuildSteps} BUILDS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Gear: ${previewTier.figureGear} · ${previewTier.tagline}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(12.dp))

            Text(
                text = "EVERY SESSION UPGRADES YOUR BENCH",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
