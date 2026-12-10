package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.AppAppearanceMode
import com.example.data.AppExperienceMode
import com.example.data.HabitState
import com.example.data.MasteryBadge
import com.example.data.firebase.GoalType
import com.example.data.firebase.PreferredMode
import androidx.compose.foundation.clickable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.audio.ArcadeSoundEngine
import com.example.audio.ByteHapticEngine
import com.example.audio.SoundCue
import com.example.domain.ByteEmotionEngine
import com.example.domain.ByteWorkshopEngine
import com.example.domain.CurriculumCatalog
import com.example.domain.PrinciplePillar
import com.example.domain.Sm2CognitiveEngine
import com.example.ui.components.ByteActionFigureWorkbenchCard
import com.example.ui.components.ByteMascotCanvas
import com.example.ui.components.ByteWorkshopCollectionSheet
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOptionCard
import com.example.ui.components.WorkspaceThemeMiniPreview
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.VioletPrimary
import com.example.ui.viewmodel.CodeHopDashboardData

@Composable
fun ProfileScreen(
    data: CodeHopDashboardData,
    habitState: HabitState,
    last28DayKeys: List<String>,
    badges: List<MasteryBadge>,
    isDemoMode: Boolean,
    isSaving: Boolean,
    appearanceMode: AppAppearanceMode,
    onSelectAppearanceMode: (AppAppearanceMode) -> Unit,
    onToggleSound: () -> Unit,
    onSelectExperienceMode: (AppExperienceMode) -> Unit,
    onBuyStreakFreeze: () -> Unit,
    onUpdatePersonalization: (String, String, GoalType, Long, PreferredMode) -> Unit,
    onSignOut: () -> Unit
) {
    val profile = data.profile
    var showPrefsEditor by remember { mutableStateOf(false) }
    var showWorkshopShelf by remember { mutableStateOf(false) }
    var editGoal by remember(profile.goalType) { mutableStateOf(GoalType.fromRaw(profile.goalType)) }
    var editMinutes by remember(profile.dailyMinutes) { mutableLongStateOf(profile.dailyMinutes) }
    var editMode by remember(profile.preferredMode) { mutableStateOf(PreferredMode.fromRaw(profile.preferredMode)) }
    val workshopState = remember(profile, habitState) {
        ByteWorkshopEngine.resolve(profile, habitState)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Identity & Live Byte Companion Mood Banner
            item {
                val isFocusMode = habitState.experienceMode == AppExperienceMode.GOAL_FOCUS
                val profileByteMood = remember(profile, habitState, isFocusMode) {
                    ByteEmotionEngine.resolveProfileMood(profile, habitState, isFocusMode)
                }
                val context = LocalContext.current
                val haptic = LocalHapticFeedback.current
                var profilePoke by remember { mutableIntStateOf(0) }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .testTag("profile_byte_mascot")
                                .clickable {
                                    profilePoke += 1
                                    ByteHapticEngine.performMoodReaction(
                                        context,
                                        haptic,
                                        profileByteMood.mood,
                                        isTap = true
                                    )
                                    ArcadeSoundEngine.playMoodReaction(profileByteMood.mood, isTap = true)
                                }
                        ) {
                            ByteMascotCanvas(
                                mood = profileByteMood.mood,
                                size = 56.dp,
                                pokeTrigger = profilePoke,
                                modifier = Modifier.padding(2.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = "League",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (isDemoMode) "${data.league.title} · ${profileByteMood.moodTag}" else "${data.league.title} · ${profileByteMood.moodTag}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = profileByteMood.caption,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Byte Action-Figure Collector Showcase & Live Workbench
            item {
                val isFocusMode = habitState.experienceMode == AppExperienceMode.GOAL_FOCUS
                val profileByteMood = remember(profile, habitState, isFocusMode) {
                    ByteEmotionEngine.resolveProfileMood(profile, habitState, isFocusMode)
                }
                ByteActionFigureWorkbenchCard(
                    emotion = profileByteMood,
                    workshop = workshopState,
                    calmMode = isFocusMode,
                    streakDays = profile.streakDays.toInt(),
                    onOpenEvolutionShelf = { showWorkshopShelf = true },
                    testTag = "profile_byte_action_figure_workbench"
                )
            }

            // Appearance selector (Light, Dark, System)
            item {
                val activeAccent = MaterialTheme.colorScheme.primary
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Choose Light, Dark, or match your device system setting.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AppAppearanceMode.entries.forEach { mode ->
                                val selected = appearanceMode == mode
                                val icon = when (mode) {
                                    AppAppearanceMode.LIGHT -> Icons.Default.LightMode
                                    AppAppearanceMode.DARK -> Icons.Default.DarkMode
                                    AppAppearanceMode.SYSTEM -> Icons.Default.BrightnessAuto
                                }
                                TactileOptionCard(
                                    selected = selected,
                                    onClick = { onSelectAppearanceMode(mode) },
                                    accentColor = activeAccent,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                                    testTag = "appearance_mode_${mode.name}"
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = mode.label,
                                            tint = if (selected) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Workspace Mode & Theme Selector (Goal Focus vs Full Arcade)
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Workspace theme",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Switch between distraction-free goal focus and the full arcade workspace.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AppExperienceMode.entries.forEach { mode ->
                                val isSelected = habitState.experienceMode == mode
                                val accent = if (mode == AppExperienceMode.GOAL_FOCUS) FocusTeal else EmeraldPrimary
                                TactileOptionCard(
                                    selected = isSelected,
                                    onClick = { onSelectExperienceMode(mode) },
                                    accentColor = accent,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(10.dp),
                                    testTag = "profile_mode_${mode.name}"
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        WorkspaceThemeMiniPreview(
                                            mode = mode,
                                            selected = isSelected,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(92.dp)
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = if (mode == AppExperienceMode.GOAL_FOCUS) "Calm · Goal only" else "All games & labs",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4 Core Telemetry Metrics (Monochrome ink, zero rainbow overload)
            item {
                val inkTint = MaterialTheme.colorScheme.onSurface
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileStatTile(
                            icon = Icons.Default.LocalFireDepartment,
                            value = "${profile.streakDays}d",
                            label = "Day Streak",
                            tint = inkTint,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            icon = Icons.Default.Star,
                            value = "${profile.xp}",
                            label = "Total XP",
                            tint = inkTint,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileStatTile(
                            icon = Icons.Default.SelfImprovement,
                            value = "${profile.focusMinutesTotal}m",
                            label = "Focus Sprints",
                            tint = inkTint,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            icon = Icons.Default.Bolt,
                            value = "${profile.blitzBestScore}",
                            label = "Blitz PB Ghost",
                            tint = inkTint,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Synthesized Arcade Audio Toggle Card
            item {
                val activeAccent = MaterialTheme.colorScheme.primary
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = if (habitState.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                            else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Sound effects toggle",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Arcade Audio & Chimes",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Synthesized audio cues (auto-muted in Strict Zen)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = habitState.soundEnabled,
                            onCheckedChange = { onToggleSound() },
                            colors = SwitchDefaults.colors(checkedTrackColor = activeAccent, checkedThumbColor = PureWhite),
                            modifier = Modifier.testTag("profile_sound_switch")
                        )
                    }
                }
            }

            // 28-Day Habit Streak Calendar Heatmap
            item {
                val activeDays = last28DayKeys.count { (habitState.dailyActivity[it] ?: 0) > 0 }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("streak_heatmap_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = "Streak heatmap",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "28-Day Habit Heatmap",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SuccessMint.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "$activeDays/28 DAYS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessMint,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Every lesson, Boss Exam, Focus Sprint, Blitz, Audit, or Lab trace lights up today's tile.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))

                        // 4 weeks x 7 days grid
                        last28DayKeys.chunked(7).forEach { week ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                            ) {
                                week.forEach { dayKey ->
                                    val count = habitState.dailyActivity[dayKey] ?: 0
                                    val cellColor = when {
                                        count >= 3 -> SuccessMint
                                        count == 2 -> EmeraldPrimary
                                        count == 1 -> EmeraldPrimary.copy(alpha = 0.42f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(26.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(cellColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (count > 0) {
                                            Text(
                                                text = count.toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PureWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Solo Mastery Badges Shelf (8 Unlockable Badges)
            item {
                val unlockedCount = badges.count { it.unlocked }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mastery_badges_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "Solo Mastery Badges",
                                    tint = AmberGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Solo Mastery Badges",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Text(
                                text = "$unlockedCount / ${badges.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberGold
                            )
                        }
                        Spacer(Modifier.height(12.dp))

                        badges.chunked(2).forEach { pair ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                            ) {
                                pair.forEach { badge ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (badge.unlocked) SuccessMint.copy(alpha = 0.10f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        border = BorderStroke(
                                            1.5.dp,
                                            if (badge.unlocked) SuccessMint else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(
                                                    imageVector = if (badge.unlocked) Icons.Default.WorkspacePremium else Icons.Default.Lock,
                                                    contentDescription = badge.title,
                                                    tint = if (badge.unlocked) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = badge.progressLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (badge.unlocked) SuccessMint else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = badge.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = badge.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Streak Freeze Vault
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, CobaltPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AcUnit,
                            contentDescription = "Streak Freeze",
                            tint = CobaltPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Streak Freezes (${profile.streakFreezes})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Protect your habit streak for 30 Gems",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Tactile3DButton(
                            text = "30 GEMS",
                            containerColor = CobaltPrimary,
                            shadowColor = CobaltShadow,
                            height = 40.dp,
                            enabled = profile.gems >= 30L,
                            onClick = onBuyStreakFreeze,
                            modifier = Modifier.width(104.dp),
                            testTag = "buy_streak_freeze_btn"
                        )
                    }
                }
            }

            // Personalization Settings Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Personalization",
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Personalization",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            OutlinedButton(
                                onClick = { showPrefsEditor = !showPrefsEditor },
                                modifier = Modifier.testTag("toggle_prefs_editor")
                            ) {
                                Text(if (showPrefsEditor) "Close" else "Edit")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${GoalType.fromRaw(profile.goalType).label} · ${profile.dailyMinutes}m/day · ${PreferredMode.fromRaw(profile.preferredMode).label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (showPrefsEditor) {
                            Spacer(Modifier.height(14.dp))
                            Text("Goal", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(6.dp))
                            GoalType.entries.forEach { g ->
                                TactileOptionCard(
                                    selected = editGoal == g,
                                    onClick = { editGoal = g },
                                    accentColor = EmeraldPrimary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    Text(g.label, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Daily focus target", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(3L, 5L, 10L, 15L).forEach { m ->
                                    TactileOptionCard(
                                        selected = editMinutes == m,
                                        onClick = { editMinutes = m },
                                        accentColor = CobaltPrimary,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Text("${m}m", style = MaterialTheme.typography.titleSmall)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("Preferred mode", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(6.dp))
                            PreferredMode.entries.forEach { pm ->
                                TactileOptionCard(
                                    selected = editMode == pm,
                                    onClick = { editMode = pm },
                                    accentColor = VioletPrimary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    Text(pm.label, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Tactile3DButton(
                                text = if (isSaving) "SAVING..." else "SAVE PREFERENCES",
                                enabled = !isSaving,
                                onClick = {
                                    onUpdatePersonalization(
                                        profile.displayName,
                                        profile.activeTrackId,
                                        editGoal,
                                        editMinutes,
                                        editMode
                                    )
                                    showPrefsEditor = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "save_prefs_button"
                            )
                        }
                    }
                }
            }

            // First-Principles 7 Pillars Mastery Breakdown
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("first_principles_pillars_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "7 First-Principles Pillars",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Core computer science laws that transfer across every language and catch AI bugs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))

                        val masteryByPillar = data.topicMastery.groupBy { it.principlePillar }
                        PrinciplePillar.entries.forEach { pillar ->
                            val entries = masteryByPillar[pillar.label].orEmpty()
                            val avgPct = if (entries.isEmpty()) {
                                0
                            } else {
                                entries.map { Sm2CognitiveEngine.estimateRetentionPercent(it) }.average().toInt()
                            }
                            val barTint = when {
                                entries.isEmpty() -> MaterialTheme.colorScheme.outline
                                avgPct >= 75 -> SuccessMint
                                avgPct >= 50 -> AmberGold
                                else -> CoralError
                            }
                            Column(modifier = Modifier.padding(vertical = 5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = pillar.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (entries.isEmpty()) "Untested" else "$avgPct% (${entries.size} topics)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (entries.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else barTint
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (avgPct / 100f).coerceIn(0f, 1f) },
                                    color = barTint,
                                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                            }
                        }
                    }
                }
            }

            // 9-Track Mastery Overview
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Track Mastery (10 Tracks)",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(12.dp))
                        val completed = data.lessonProgress.keys
                        CurriculumCatalog.allTracks.forEach { tr ->
                            val lessons = tr.units.flatMap { it.lessons }
                            val done = lessons.count { it.id in completed }
                            val frac = if (lessons.isEmpty()) 0f else done.toFloat() / lessons.size.toFloat()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                            ) {
                                Text(
                                    text = tr.shortBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tr.accentColor,
                                    modifier = Modifier.width(42.dp)
                                )
                                LinearProgressIndicator(
                                    progress = { frac },
                                    color = tr.accentColor,
                                    trackColor = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "$done/${lessons.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Sign Out
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.5.dp, CoralError.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out",
                        tint = CoralError,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isDemoMode) "Exit Demo / Switch Account" else "Sign Out",
                        style = MaterialTheme.typography.labelLarge,
                        color = CoralError
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "CodeHop v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("profile_version_label")
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showWorkshopShelf) {
        ByteWorkshopCollectionSheet(
            workshop = workshopState,
            onDismiss = { showWorkshopShelf = false }
        )
    }
}

@Composable
private fun ProfileStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
