package com.example.ui.screens

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.AppExperienceMode
import com.example.data.HabitState
import com.example.data.LocalHabitStore
import com.example.data.firebase.GoalType
import com.example.domain.ByteEmotionEngine
import com.example.domain.ByteWorkshopEngine
import com.example.domain.CurriculumCatalog
import com.example.domain.CurriculumUnit
import com.example.domain.LessonNode
import com.example.domain.TrackCategory
import com.example.ui.components.ByteActionFigureWorkbenchCard
import com.example.ui.components.ByteWorkshopCollectionSheet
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
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.FocusTealShadow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.VioletPrimary
import com.example.ui.viewmodel.CodeHopDashboardData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePathScreen(
    data: CodeHopDashboardData,
    habitState: HabitState,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleExperienceMode: () -> Unit,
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
    var showWorkshopShelf by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(data.activeTrack.category) }
    val workshopState = remember(data.profile, habitState) {
        ByteWorkshopEngine.resolve(data.profile, habitState)
    }

    val track = data.activeTrack
    val completedSet = data.lessonProgress.keys
    val allTrackLessons = remember(track) { track.units.flatMap { it.lessons } }
    val firstUncompletedId = remember(track, completedSet) {
        allTrackLessons.firstOrNull { it.id !in completedSet }?.id
    }
    val isFocusMode = habitState.experienceMode == AppExperienceMode.GOAL_FOCUS
    val modeAccent = if (isFocusMode) FocusTeal else EmeraldPrimary
    val modeShadow = if (isFocusMode) FocusTealShadow else EmeraldShadow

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
            // Flat machined top bar with precision hairline divider (no blurry drop shadow)
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Monochrome Track Selector with subtle live status indicator
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .testTag("track_switcher_pill")
                                .clickable {
                                    selectedCategory = track.category
                                    showTrackSheet = true
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(modeAccent)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = track.shortBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Switch track",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Hardware mode toggle switch (FOCUS vs FULL)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .testTag("home_mode_toggle_pill")
                                    .clickable { onToggleExperienceMode() }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(modeAccent)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (isFocusMode) "FOCUS" else "FULL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            if (!isFocusMode) {
                                StatBadgePill(
                                    icon = Icons.Default.LocalFireDepartment,
                                    value = data.profile.streakDays.toString(),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    contentDescription = "Day streak"
                                )
                                StatBadgePill(
                                    icon = Icons.Default.Diamond,
                                    value = data.profile.gems.toString(),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    contentDescription = "Gems"
                                )
                                StatBadgePill(
                                    icon = Icons.Default.Favorite,
                                    value = data.profile.hearts.toString(),
                                    tint = if (data.profile.hearts <= 1L) CoralError else MaterialTheme.colorScheme.onSurface,
                                    iconTint = if (data.profile.hearts <= 1L) CoralError else MaterialTheme.colorScheme.onSurfaceVariant,
                                    contentDescription = "Hearts",
                                    modifier = Modifier
                                        .testTag("hearts_pill")
                                        .clickable { showHeartsSheet = true }
                                )
                            }

                            IconButton(
                                onClick = onToggleSound,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("home_sound_toggle_btn")
                            ) {
                                Icon(
                                    imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                                    else Icons.AutoMirrored.Filled.VolumeOff,
                                    contentDescription = if (soundEnabled) "Mute arcade sounds" else "Unmute arcade sounds",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 0. Unified Hero Console (single primary accent CTA on screen)
                item(key = "unified_hero_card") {
                    CleanHomeHeroCard(
                        data = data,
                        habitState = habitState,
                        workshopState = workshopState,
                        isFocusMode = isFocusMode,
                        onOpenWorkshopShelf = { showWorkshopShelf = true },
                        onLaunchRecommendation = onLaunchRecommendation
                    )
                }

                // 1. Minimal Monochrome 3-Tile Arcade Strip (Hidden in Goal Focus Mode)
                if (!isFocusMode) {
                    item(key = "arcade_quick_row") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CompactArcadeTile(
                                indexCode = "01",
                                title = "Tower",
                                subtitle = if (habitState.towerBestFloor > 0) "Best F${habitState.towerBestFloor}" else "Roguelite",
                                icon = Icons.Default.Stairs,
                                onClick = onOpenInvariantTower,
                                modifier = Modifier.weight(1f),
                                testTag = "quick_mode_tower"
                            )
                            CompactArcadeTile(
                                indexCode = "02",
                                title = "Wordle",
                                subtitle = "5-letter CS",
                                icon = Icons.Default.GridView,
                                onClick = { onOpenBrainPuzzles(BrainPuzzleTab.WORDLE) },
                                modifier = Modifier.weight(1f),
                                testTag = "quick_mode_wordle"
                            )
                            CompactArcadeTile(
                                indexCode = "03",
                                title = "War Room",
                                subtitle = "Incidents",
                                icon = Icons.Default.AutoStories,
                                onClick = { onOpenBrainPuzzles(BrainPuzzleTab.STORY) },
                                modifier = Modifier.weight(1f),
                                testTag = "quick_mode_story"
                            )
                        }
                    }
                }

                // 2. Winding Skill Path Units with machined monochrome unit headers
                items(track.units, key = { it.id }) { unit ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val doneInUnit = unit.lessons.count { it.id in completedSet }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.onSurface
                                ) {
                                    Text(
                                        text = "U0${unit.unitIndex + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = unit.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = unit.principleFocus,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "$doneInUnit/${unit.lessons.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (doneInUnit == unit.lessons.size) SuccessMint
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // Sinusoidal stepping stones
                        val offsets = listOf(0.dp, (-54).dp, 54.dp, 0.dp)
                        unit.lessons.forEachIndexed { idx, lesson ->
                            val progress = data.lessonProgress[lesson.id]
                            val nodeState = when {
                                progress != null -> PathNodeState.COMPLETED
                                lesson.id == firstUncompletedId -> PathNodeState.ACTIVE
                                else -> PathNodeState.ACTIVE
                            }
                            val isNextActive = lesson.id == firstUncompletedId
                            val nodeAccent = when {
                                progress != null -> SuccessMint
                                isNextActive -> modeAccent
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            val nodeShadow = when {
                                progress != null -> com.example.ui.theme.SuccessMintShadow
                                isNextActive -> modeShadow
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            val xOffset: Dp = offsets[idx % offsets.size]

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                TactilePathNode(
                                    title = lesson.title,
                                    nodeState = nodeState,
                                    crownLevel = (progress?.crownLevel ?: 0L).toInt(),
                                    accentColor = nodeAccent,
                                    shadowColor = nodeShadow,
                                    onClick = {
                                        if (data.profile.hearts <= 0L && !isFocusMode) {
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
                                val dashColor = MaterialTheme.colorScheme.outlineVariant
                                Canvas(
                                    modifier = Modifier
                                        .width(120.dp)
                                        .height(22.dp)
                                ) {
                                    drawLine(
                                        color = dashColor,
                                        start = Offset(size.width * 0.5f, 0f),
                                        end = Offset(size.width * 0.5f, size.height),
                                        strokeWidth = 4f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                                    )
                                }
                            }
                        }

                        // Unit Boss Exam Gate (restrained monochrome hardware box)
                        val bossId = "boss_${unit.id}"
                        val bossCleared = bossId in completedSet
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (bossCleared) AmberGold else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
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
                                            tint = if (bossCleared) AmberGold else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = if (bossCleared) "Boss Crown Earned" else "Unit Boss Exam",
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
                                    Text(
                                        text = if (bossCleared) "CROWNED" else "BOSS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (bossCleared) SuccessMint else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Tactile3DButton(
                                    text = if (bossCleared) "REPLAY UNIT BOSS" else "ATTEMPT UNIT BOSS",
                                    icon = Icons.Default.WorkspacePremium,
                                    containerColor = if (bossCleared) AmberGold else FocusSurface,
                                    shadowColor = if (bossCleared) AmberShadow else FocusCanvas,
                                    contentColor = PureWhite,
                                    height = 44.dp,
                                    onClick = { onStartBossExam(unit) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "unit_boss_btn_${unit.id}"
                                )
                            }
                        }
                    }
                }

                item(key = "home_version_footer") {
                    Text(
                        text = "CODEHOP v${BuildConfig.VERSION_NAME} // BUILD ${BuildConfig.VERSION_CODE}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 14.dp)
                            .testTag("home_version_label")
                    )
                }
            }
        }
    }

    // Track Switcher Modal Bottom Sheet (All 10 Tracks across 3 Categories)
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
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Every track trains computer science first principles and code auditing.",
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
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("track_cat_${cat.name}")
                                .clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                CurriculumCatalog.tracksForCategory(selectedCategory).forEach { candidate ->
                    val lessons = candidate.units.flatMap { it.lessons }
                    val done = lessons.count { it.id in completedSet }
                    val ratio = if (lessons.isEmpty()) 0f else done.toFloat() / lessons.size.toFloat()
                    val isCurrent = candidate.id == track.id

                    TactileOptionCard(
                        selected = isCurrent,
                        onClick = {
                            onSwitchTrack(candidate.id)
                            showTrackSheet = false
                        },
                        accentColor = modeAccent,
                        testTag = "sheet_track_${candidate.id}",
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCurrent) modeAccent else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = candidate.shortBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrent) PureWhite else MaterialTheme.colorScheme.onSurface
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
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$done/${lessons.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                    color = modeAccent,
                                    trackColor = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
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
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${data.profile.hearts} / 5 Hearts",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Complete a free 60-second Rescue drill to refill all 5 hearts, or switch to Focus Sprint where hearts never drop.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Tactile3DButton(
                    text = "RUN FREE HEART RESCUE",
                    onClick = {
                        showHeartsSheet = false
                        onStartHeartRescue()
                    },
                    containerColor = modeAccent,
                    shadowColor = modeShadow,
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
                        containerColor = FocusSurface,
                        shadowColor = FocusCanvas,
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
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Verify these 7 ground-up truths whenever you audit code in any language.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                }
                items(FirstPrinciplesFieldGuide.laws) { law ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = law.pillar.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            Text(
                                text = "RED FLAG: ${law.aiRedFlag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralError
                            )
                        }
                    }
                }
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
    iconTint: Color,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .padding(horizontal = 3.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = tint
        )
    }
}

@Composable
private fun CleanHomeHeroCard(
    data: CodeHopDashboardData,
    habitState: HabitState,
    workshopState: com.example.domain.ByteWorkshopState,
    isFocusMode: Boolean,
    onOpenWorkshopShelf: () -> Unit,
    onLaunchRecommendation: () -> Unit
) {
    val rank = remember(data.profile.xp, habitState.towerBestFloor) {
        LocalHabitStore.computeByteRank(data.profile.xp, habitState.towerBestFloor)
    }
    val animatedXp by animateIntAsState(
        targetValue = rank.xpIntoLevel.toInt(),
        animationSpec = tween(durationMillis = 420),
        label = "xp_count_up"
    )
    val byteSnapshot = remember(data.profile, habitState, isFocusMode) {
        ByteEmotionEngine.resolveHomeMood(data.profile, habitState, isFocusMode)
    }
    val rec = data.recommendation
    val activeGoal = remember(data.profile.goalType) { GoalType.fromRaw(data.profile.goalType) }
    val primaryAccent = if (isFocusMode) FocusTeal else EmeraldPrimary
    val primaryShadow = if (isFocusMode) FocusTealShadow else EmeraldShadow

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Live articulated Byte Action-Figure Workbench (tap to pose, inspect MK-I -> MK-VI shelf)
            ByteActionFigureWorkbenchCard(
                emotion = byteSnapshot,
                workshop = workshopState,
                calmMode = isFocusMode,
                onOpenEvolutionShelf = onOpenWorkshopShelf,
                testTag = "home_byte_action_figure_workbench"
            )

            Spacer(Modifier.height(12.dp))

            if (isFocusMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GOAL // ${activeGoal.label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${data.profile.dailyMinutes}M CADENCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = FocusTeal
                    )
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(Modifier.height(12.dp))
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LV.${rank.level} · ${rank.title.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (habitState.xpBoosterCharges > 0) {
                            Surface(
                                color = AmberSoft,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "2x XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberShadow,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "$animatedXp/${rank.xpForNextLevel} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { rank.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = MaterialTheme.colorScheme.onSurface,
                        trackColor = MaterialTheme.colorScheme.outline
                    )
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(Modifier.height(14.dp))
            }

            // Breathing primary task block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NEXT SESSION · ~${rec.estimatedMinutes} MIN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = rec.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = rec.reason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(16.dp))
            Tactile3DButton(
                text = if (isFocusMode) "BEGIN ${rec.estimatedMinutes}M FOCUS DRILL" else "RUN ${rec.estimatedMinutes}M DRILL",
                onClick = onLaunchRecommendation,
                containerColor = primaryAccent,
                shadowColor = primaryShadow,
                height = 48.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "recommended_action_cta"
            )
        }
    }
}

@Composable
private fun CompactArcadeTile(
    indexCode: String,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = indexCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
