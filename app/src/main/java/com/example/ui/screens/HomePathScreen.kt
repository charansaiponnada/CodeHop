package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HabitState
import com.example.data.LocalHabitStore
import com.example.domain.CurriculumCatalog
import com.example.domain.CurriculumUnit
import com.example.domain.LessonNode
import com.example.domain.RecommendationKind
import com.example.domain.TrackCategory
import com.example.ui.components.PathNodeState
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOptionCard
import com.example.ui.components.TactilePathNode
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.FocusCanvas
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.FocusTealShadow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SunburstYellow
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletShadow
import com.example.ui.viewmodel.CodeHopDashboardData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePathScreen(
    data: CodeHopDashboardData,
    habitState: HabitState,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onSwitchTrack: (String) -> Unit,
    onStartLesson: (LessonNode) -> Unit,
    onStartBossExam: (CurriculumUnit) -> Unit,
    onLaunchRecommendation: () -> Unit,
    onOpenInvariantTower: () -> Unit,
    onOpenBrainPuzzles: (BrainPuzzleTab) -> Unit,
    onOpenMachineLab: () -> Unit,
    onOpenAuditArena: () -> Unit,
    onOpenBigOLab: () -> Unit,
    onOpenFocusSprint: () -> Unit,
    onOpenTimedBlitz: () -> Unit,
    onOpenAdaptiveReview: () -> Unit,
    onStartHeartRescue: () -> Unit,
    onRefillHeartsWithGems: () -> Unit
) {
    var showTrackSheet by remember { mutableStateOf(false) }
    var showHeartsSheet by remember { mutableStateOf(false) }
    var showLawsSheet by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(data.activeTrack.category) }

    val track = data.activeTrack
    val completedSet = data.lessonProgress.keys
    val allTrackLessons = remember(track) { track.units.flatMap { it.lessons } }
    val firstUncompletedId = remember(track, completedSet) {
        allTrackLessons.firstOrNull { it.id !in completedSet }?.id
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
        ) {
            // Top Duolingo-style Status Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Track Selector Pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = track.accentColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, track.accentColor),
                        modifier = Modifier
                            .testTag("track_switcher_pill")
                            .clickable {
                                selectedCategory = track.category
                                showTrackSheet = true
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(track.accentColor)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = track.shortBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = track.name.substringBefore(" "),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Switch track",
                                tint = track.accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatBadgePill(
                            icon = Icons.Default.LocalFireDepartment,
                            value = data.profile.streakDays.toString(),
                            tint = AmberGold,
                            contentDescription = "Day streak"
                        )
                        StatBadgePill(
                            icon = Icons.Default.Diamond,
                            value = data.profile.gems.toString(),
                            tint = CobaltPrimary,
                            contentDescription = "Gems"
                        )
                        StatBadgePill(
                            icon = Icons.Default.Favorite,
                            value = data.profile.hearts.toString(),
                            tint = CoralError,
                            contentDescription = "Hearts",
                            modifier = Modifier
                                .testTag("hearts_pill")
                                .clickable { showHeartsSheet = true }
                        )
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("home_sound_toggle_btn")
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                                else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = if (soundEnabled) "Mute arcade sounds" else "Unmute arcade sounds",
                                tint = if (soundEnabled) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 0. Byte Companion Evolution & Invariant Tower Meta-Loop Card
                item(key = "byte_companion_tower_card") {
                    ByteCompanionTowerCard(
                        xp = data.profile.xp,
                        gems = data.profile.gems,
                        habitState = habitState,
                        onOpenTower = onOpenInvariantTower
                    )
                }

                // 1. Recommended Next Smart Card (Deterministic AI-free engine)
                item(key = "recommended_card") {
                    RecommendedActionCard(
                        data = data,
                        onLaunch = onLaunchRecommendation
                    )
                }

                // 2. Best Mode Quick Switcher Strip
                item(key = "best_mode_strip") {
                    Column {
                        Text(
                            text = "CHOOSE YOUR BEST MODE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                ModeQuickChip(
                                    title = "Invariant Tower",
                                    subtitle = if (habitState.towerBestFloor > 0) "Best F${habitState.towerBestFloor} · Relics" else "Roguelite Climb",
                                    icon = Icons.Default.Stairs,
                                    accent = VioletPrimary,
                                    onClick = onOpenInvariantTower,
                                    testTag = "quick_mode_tower"
                                )
                            }
                            item {
                                ModeQuickChip(
                                    title = "ByteWordle",
                                    subtitle = "5-Letter CS Puzzle",
                                    icon = Icons.Default.GridView,
                                    accent = SuccessMint,
                                    onClick = { onOpenBrainPuzzles(BrainPuzzleTab.WORDLE) },
                                    testTag = "quick_mode_wordle"
                                )
                            }
                            item {
                                ModeQuickChip(
                                    title = "War Room Story",
                                    subtitle = "Incident Missions",
                                    icon = Icons.Default.AutoStories,
                                    accent = EmeraldPrimary,
                                    onClick = { onOpenBrainPuzzles(BrainPuzzleTab.STORY) },
                                    testTag = "quick_mode_story"
                                )
                            }
                            item {
                                ModeQuickChip(
                                    title = "Audit Arena",
                                    subtitle = "Spot AI Bugs",
                                    icon = Icons.Default.Security,
                                    accent = CobaltPrimary,
                                    onClick = onOpenAuditArena,
                                    testTag = "quick_mode_audit"
                                )
                            }
                            item {
                                ModeQuickChip(
                                    title = "Big-O Lab",
                                    subtitle = "Live n-Curves",
                                    icon = Icons.Default.ShowChart,
                                    accent = EmeraldPrimary,
                                    onClick = onOpenBigOLab,
                                    testTag = "quick_mode_bigo"
                                )
                            }
                            item {
                                ModeQuickChip(
                                    title = "Machine Lab",
                                    subtitle = "8 Visual Tracers",
                                    icon = Icons.Default.Memory,
                                    accent = VioletPrimary,
                                    onClick = onOpenMachineLab,
                                    testTag = "quick_mode_machine_lab"
                                )
                            }
                            item {
                                ModeQuickChip(
                                    title = "Focus Sprint",
                                    subtitle = "Zero-clutter Zen",
                                    icon = Icons.Default.SelfImprovement,
                                    accent = FocusTeal,
                                    onClick = onOpenFocusSprint,
                                    testTag = "quick_mode_focus"
                                )
                            }
                            item {
                                ModeQuickChip(
                                    title = "Ghost Blitz",
                                    subtitle = "60s PB Race",
                                    icon = Icons.Default.Bolt,
                                    accent = AmberGold,
                                    onClick = onOpenTimedBlitz,
                                    testTag = "quick_mode_blitz"
                                )
                            }
                            item {
                                ModeQuickChip(
                                    title = "SM-2 Repair",
                                    subtitle = "${data.mistakes.size} Vault · Radar",
                                    icon = Icons.Default.Psychology,
                                    accent = CobaltPrimary,
                                    onClick = onOpenAdaptiveReview,
                                    testTag = "quick_mode_sm2"
                                )
                            }
                            item {
                                ModeQuickChip(
                                    title = "7 CS Laws",
                                    subtitle = "AI-Era Guide",
                                    icon = Icons.Default.MenuBook,
                                    accent = SuccessMint,
                                    onClick = { showLawsSheet = true },
                                    testTag = "quick_mode_laws"
                                )
                            }
                        }
                    }
                }

                // 2b. Daily First-Principles Quests Card
                item(key = "daily_quests_card") {
                    DailyQuestsCard(
                        lessonsCompleted = data.profile.lessonsCompletedTotal,
                        focusMinutes = data.profile.focusMinutesTotal,
                        xpTotal = data.profile.xp,
                        blitzBest = data.profile.blitzBestScore
                    )
                }

                // 3. Winding Duolingo-Style Skill Path Units
                items(track.units, key = { it.id }) { unit ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Unit Banner Card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = unit.accentColor
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = unit.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "First Principles · ${unit.principleFocus}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.9f)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PureWhite.copy(alpha = 0.2f)
                                ) {
                                    val doneInUnit = unit.lessons.count { it.id in completedSet }
                                    Text(
                                        text = "$doneInUnit/${unit.lessons.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // Sinusoidal S-curve stepping stones
                        val offsets = listOf(0.dp, (-54).dp, 54.dp, 0.dp)
                        unit.lessons.forEachIndexed { idx, lesson ->
                            val progress = data.lessonProgress[lesson.id]
                            val nodeState = when {
                                progress != null -> PathNodeState.COMPLETED
                                lesson.id == firstUncompletedId -> PathNodeState.ACTIVE
                                // Keep all unit-first nodes open so learners can explore freely
                                idx == 0 -> PathNodeState.ACTIVE
                                else -> PathNodeState.ACTIVE
                            }
                            val xOffset: Dp = offsets[idx % offsets.size]

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (idx == 0 && unit.unitIndex == 0) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_mascot_welcome_1796825070106),
                                        contentDescription = "Byte mascot cheering along the path",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .padding(end = 8.dp)
                                            .size(84.dp)
                                            .clip(CircleShape)
                                    )
                                }
                                TactilePathNode(
                                    title = lesson.title,
                                    nodeState = nodeState,
                                    crownLevel = (progress?.crownLevel ?: 0L).toInt(),
                                    accentColor = unit.accentColor,
                                    shadowColor = unit.shadowColor,
                                    onClick = {
                                        if (data.profile.hearts <= 0L) {
                                            showHeartsSheet = true
                                        } else {
                                            onStartLesson(lesson)
                                        }
                                    },
                                    modifier = Modifier.offset(x = xOffset),
                                    testTag = "lesson_node_${lesson.id}"
                                )
                            }

                            if (idx < unit.lessons.lastIndex) {
                                Canvas(
                                    modifier = Modifier
                                        .width(120.dp)
                                        .height(22.dp)
                                ) {
                                    drawLine(
                                        color = unit.accentColor.copy(alpha = 0.35f),
                                        start = Offset(size.width * 0.5f, 0f),
                                        end = Offset(size.width * 0.5f, size.height),
                                        strokeWidth = 6f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                                    )
                                }
                            }
                        }

                        // Interactive Unit Boss Exam Gate
                        val bossId = "boss_${unit.id}"
                        val bossCleared = bossId in completedSet
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (bossCleared) SunburstYellow.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                2.dp,
                                if (bossCleared) AmberGold else CobaltPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.WorkspacePremium,
                                            contentDescription = "Unit Boss Exam",
                                            tint = if (bossCleared) AmberGold else CobaltPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = if (bossCleared) "Boss Crown Conquered!" else "Unit Boss Exam",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "90s · 2 Hearts · No Hints · 2x XP",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (bossCleared) SuccessMint.copy(alpha = 0.16f) else CobaltPrimary.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = if (bossCleared) "CROWNED" else "2x XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (bossCleared) SuccessMint else CobaltPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Tactile3DButton(
                                    text = if (bossCleared) "REPLAY UNIT BOSS" else "CHALLENGE UNIT BOSS",
                                    icon = Icons.Default.WorkspacePremium,
                                    containerColor = if (bossCleared) AmberGold else CobaltPrimary,
                                    shadowColor = if (bossCleared) AmberShadow else CobaltShadow,
                                    height = 44.dp,
                                    onClick = { onStartBossExam(unit) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "unit_boss_btn_${unit.id}"
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    // Track Switcher Modal Bottom Sheet (All 9 Tracks across 3 Categories)
    if (showTrackSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTrackSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "Switch Learning Track",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Every track teaches computer science first principles & AI-era code auditing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TrackCategory.entries.forEach { cat ->
                        val active = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("track_cat_${cat.name}")
                                .clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 8.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                CurriculumCatalog.tracksForCategory(selectedCategory).forEach { candidate ->
                    val lessons = candidate.units.flatMap { it.lessons }
                    val done = lessons.count { it.id in completedSet }
                    val ratio = if (lessons.isEmpty()) 0f else done.toFloat() / lessons.size.toFloat()

                    TactileOptionCard(
                        selected = candidate.id == track.id,
                        onClick = {
                            onSwitchTrack(candidate.id)
                            showTrackSheet = false
                        },
                        accentColor = candidate.accentColor,
                        testTag = "sheet_track_${candidate.id}",
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(candidate.accentColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = candidate.shortBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = candidate.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "$done/${lessons.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = candidate.accentColor
                                    )
                                }
                                Text(
                                    text = candidate.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = candidate.accentColor,
                                    trackColor = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Hearts Refill Bottom Sheet
    if (showHeartsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHeartsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(5) { idx ->
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = if (idx < data.profile.hearts) CoralError else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${data.profile.hearts} / 5 Hearts",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Never get paywalled! Complete a free 60-second First-Principles Rescue drill to refill all 5 hearts, or jump into Focus Sprint where hearts never drop.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Tactile3DButton(
                    text = "FREE PRACTICE TO REFILL HEARTS",
                    onClick = {
                        showHeartsSheet = false
                        onStartHeartRescue()
                    },
                    containerColor = EmeraldPrimary,
                    shadowColor = EmeraldShadow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "refill_hearts_practice_btn"
                )
                if (data.profile.hearts < 5L) {
                    Spacer(Modifier.height(10.dp))
                    Tactile3DButton(
                        text = "REFILL INSTANTLY (20 GEMS)",
                        onClick = {
                            showHeartsSheet = false
                            onRefillHeartsWithGems()
                        },
                        containerColor = CobaltPrimary,
                        shadowColor = CobaltShadow,
                        enabled = data.profile.gems >= 20L,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "refill_hearts_gems_btn"
                    )
                }
            }
        }
    }

    // 7 First-Principles CS Laws Field Guide Bottom Sheet
    if (showLawsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLawsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "7 First-Principles CS Laws",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Master these 7 ground-up truths and you can audit any code—human or AI-generated—in any language.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                }
                items(FirstPrinciplesFieldGuide.laws) { law ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.5.dp, law.accent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = law.pillar.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = law.accent
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = law.lawTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = law.groundTruth,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CoralError.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = "AI Red Flag: ${law.aiRedFlag}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoralError,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class CsLawEntry(
    val pillar: String,
    val lawTitle: String,
    val groundTruth: String,
    val aiRedFlag: String,
    val accent: Color
)

private object FirstPrinciplesFieldGuide {
    val laws = listOf(
        CsLawEntry(
            pillar = "Memory Layout",
            lawTitle = "RAM Is a Flat Byte Tape",
            groundTruth = "Contiguous arrays give O(1) cache-friendly indexing, while pointers trade locality for flexible insertion.",
            aiRedFlag = "Hidden copies or O(n) list.insert(0) inside hot loops.",
            accent = EmeraldPrimary
        ),
        CsLawEntry(
            pillar = "Loop Invariant",
            lawTitle = "Prove Boundaries Before Running",
            groundTruth = "Every loop maintains a mathematical truth before, during, and after termination—especially on 0 or 1 items.",
            aiRedFlag = "Off-by-one `<` vs `<=` bugs and infinite binary search loops.",
            accent = CobaltPrimary
        ),
        CsLawEntry(
            pillar = "Time-Space",
            lawTitle = "Trade Memory for Exponential Speedups",
            groundTruth = "Hash tables, prefix sums, and monotonic pointers collapse O(n²) scans down to O(n) or O(1).",
            aiRedFlag = "Nested `.includes()` / linear lookups hidden inside a `for` loop.",
            accent = AmberGold
        ),
        CsLawEntry(
            pillar = "Call Stack",
            lawTitle = "Every Call Costs a Stack Frame",
            groundTruth = "Recursion unwinds in strict LIFO order. Missing base cases or deep trees overflow finite stack memory.",
            aiRedFlag = "Recursive tree/graph traversals without visited sets or depth bounds.",
            accent = VioletPrimary
        ),
        CsLawEntry(
            pillar = "Type Soundness",
            lawTitle = "Make Illegal States Unrepresentable",
            groundTruth = "Sealed types, non-null guarantees, and exhaustive switches catch entire classes of bugs at compile time.",
            aiRedFlag = "Unsafe `!!`, `any` casts, or ignored error returns.",
            accent = FocusTeal
        ),
        CsLawEntry(
            pillar = "Concurrency",
            lawTitle = "Order & Ownership Beat Speed",
            groundTruth = "Microtasks drain before timers, and shared mutable state without synchronization causes race conditions.",
            aiRedFlag = "Unawaited promises, stale closures, or unguarded shared maps.",
            accent = SuccessMint
        ),
        CsLawEntry(
            pillar = "AI Code Audit",
            lawTitle = "Plausible Syntax != Proven Logic",
            groundTruth = "Always verify invariants, edge inputs, complexity, and memory ownership before trusting generated code.",
            aiRedFlag = "Confident comments explaining behavior the code does not actually implement.",
            accent = CoralError
        )
    )
}

@Composable
private fun StatBadgePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    tint: Color,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = tint
        )
    }
}

@Composable
private fun RecommendedActionCard(
    data: CodeHopDashboardData,
    onLaunch: () -> Unit
) {
    val rec = data.recommendation
    val (accent, shadow) = when (rec.kind) {
        RecommendationKind.MISTAKE_RESCUE -> CoralError to Color(0xFFD63636)
        RecommendationKind.FORGETTING_RESCUE -> VioletPrimary to VioletShadow
        RecommendationKind.FOCUS_SPRINT -> FocusTeal to FocusTealShadow
        RecommendationKind.TIMED_BLITZ -> AmberGold to AmberShadow
        RecommendationKind.NEXT_PATH_LESSON -> EmeraldPrimary to EmeraldShadow
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = rec.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }
                Text(
                    text = "~${rec.estimatedMinutes} min",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = rec.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = rec.reason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            Tactile3DButton(
                text = "START RECOMMENDED",
                onClick = onLaunch,
                containerColor = accent,
                shadowColor = shadow,
                height = 48.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "start_recommended_button"
            )
        }
    }
}

@Composable
private fun ModeQuickChip(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DailyQuestsCard(
    lessonsCompleted: Long,
    focusMinutes: Long,
    xpTotal: Long,
    blitzBest: Long
) {
    val q1Done = lessonsCompleted >= 1L
    val q2Done = focusMinutes >= 3L
    val q3Done = blitzBest > 0L || xpTotal >= 25L
    val completedCount = listOf(q1Done, q2Done, q3Done).count { it }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_quests_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FIRST-PRINCIPLES QUESTS",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldPrimary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (completedCount == 3) SuccessMint.copy(alpha = 0.16f)
                    else CobaltPrimary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "$completedCount / 3 DONE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (completedCount == 3) SuccessMint else CobaltPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            QuestRowItem(
                label = "Master 1 First-Principles Lesson",
                progressText = if (q1Done) "Done" else "0/1",
                done = q1Done
            )
            Spacer(Modifier.height(6.dp))
            QuestRowItem(
                label = "Deep-Work Focus Sprint (3+ min)",
                progressText = "${focusMinutes.coerceAtMost(3L)}/3m",
                done = q2Done
            )
            Spacer(Modifier.height(6.dp))
            QuestRowItem(
                label = "Trace in Machine Lab or Run Blitz",
                progressText = if (q3Done) "Done" else "0/1",
                done = q3Done
            )
        }
    }
}

@Composable
private fun QuestRowItem(
    label: String,
    progressText: String,
    done: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = if (done) "Quest completed" else "Quest pending",
            tint = if (done) SuccessMint else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = progressText,
            style = MaterialTheme.typography.labelMedium,
            color = if (done) SuccessMint else CobaltPrimary
        )
    }
}

@Composable
private fun ByteCompanionTowerCard(
    xp: Long,
    gems: Long,
    habitState: HabitState,
    onOpenTower: () -> Unit
) {
    val rank = remember(xp, habitState.towerBestFloor) {
        LocalHabitStore.computeByteRank(xp, habitState.towerBestFloor)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = FocusCanvas,
        border = BorderStroke(1.5.dp, VioletPrimary.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val mascotRes = when {
                    rank.level >= 10 -> R.drawable.img_mascot_victory_1796825068623
                    rank.level >= 4 -> R.drawable.img_mascot_focus_1796825070774
                    else -> R.drawable.img_mascot_welcome_1796825070106
                }
                Image(
                    painter = painterResource(id = mascotRes),
                    contentDescription = "Byte Companion Rank ${rank.title}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = VioletPrimary,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "LV.${rank.level}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = rank.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { rank.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = AmberGold,
                        trackColor = PureWhite.copy(alpha = 0.16f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${rank.xpIntoLevel}/${rank.xpForNextLevel} XP to Lv.${rank.level + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.72f)
                        )
                        Text(
                            text = "Tower Best: F${habitState.towerBestFloor}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberGold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (habitState.xpBoosterCharges > 0) {
                        Surface(
                            color = AmberSoft,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "2x XP READY (x${habitState.xpBoosterCharges})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberShadow,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        Surface(
                            color = PureWhite.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "$gems Gems · Spend in Tower Loadout",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.85f),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Tactile3DButton(
                    text = "CLIMB TOWER",
                    onClick = onOpenTower,
                    icon = Icons.Default.Stairs,
                    containerColor = VioletPrimary,
                    shadowColor = VioletShadow,
                    height = 42.dp,
                    lipDepth = 3.dp,
                    modifier = Modifier.width(156.dp),
                    testTag = "home_climb_tower_btn"
                )
            }
        }
    }
}

