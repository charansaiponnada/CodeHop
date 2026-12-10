package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.audio.ArcadeSoundEngine
import com.example.audio.ByteHapticEngine
import com.example.audio.SoundCue
import com.example.domain.ByteMood
import com.example.domain.CurriculumCatalog
import com.example.domain.Sm2CognitiveEngine
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOptionCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralShadow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.FocusBorder
import com.example.ui.theme.FocusCanvas
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SunburstYellow
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletShadow
import com.example.ui.viewmodel.CodeHopDashboardData
import com.example.ui.viewmodel.ExerciseOutcome
import kotlinx.coroutines.delay

@Composable
fun PracticeHubScreen(
    data: CodeHopDashboardData,
    towerBestFloor: Int,
    xpBoosterCharges: Int,
    onOpenInvariantTower: () -> Unit,
    onOpenBrainPuzzles: (BrainPuzzleTab) -> Unit,
    onOpenMachineLab: () -> Unit,
    onOpenAuditArena: () -> Unit,
    onOpenBigOLab: () -> Unit,
    onStartBlitz: (durationSeconds: Int, allTracks: Boolean) -> Unit,
    onStartMistakeRepair: () -> Unit,
    onStartTopicReview: (topicId: String, topicName: String) -> Unit
) {
    var blitzSeconds by remember { mutableIntStateOf(60) }
    var blitzAllTracks by remember { mutableStateOf(true) }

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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Practice",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("practice_version_label")
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Puzzles, visual labs, and spaced review.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 1. Single Hero Feature Card: Invariant Tower (Flat obsidian hardware surface)
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FocusCanvas,
                    border = BorderStroke(1.dp, FocusBorder),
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
                                    imageVector = Icons.Default.Stairs,
                                    contentDescription = "Invariant Tower",
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Invariant Tower",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite
                                )
                            }
                            Text(
                                text = if (towerBestFloor > 0) "BEST FL ${towerBestFloor.toString().padStart(2, '0')}" else "ENDLESS",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Climb endless CS floors, draft Relics every 3rd floor, and bank your vault before shields break.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.76f)
                        )
                        Spacer(Modifier.height(14.dp))
                        Tactile3DButton(
                            text = if (xpBoosterCharges > 0) "CLIMB TOWER (2x XP)" else "DESCEND INTO TOWER",
                            containerColor = EmeraldPrimary,
                            shadowColor = EmeraldShadow,
                            height = 46.dp,
                            onClick = onOpenInvariantTower,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "practice_open_tower_btn"
                        )
                    }
                }
            }

            // 2. Monochrome 3-Tile Brain Puzzles Row with crisp hardware index codes
            item {
                Column {
                    Text(
                        text = "Brain puzzles",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PracticePuzzleTile(
                            title = "Wordle",
                            subtitle = "5-letter CS",
                            icon = Icons.Default.GridView,
                            onClick = { onOpenBrainPuzzles(BrainPuzzleTab.WORDLE) },
                            modifier = Modifier.weight(1f),
                            testTag = "practice_open_wordle_btn"
                        )
                        PracticePuzzleTile(
                            title = "War Room",
                            subtitle = "Incidents",
                            icon = Icons.Default.AutoStories,
                            onClick = { onOpenBrainPuzzles(BrainPuzzleTab.STORY) },
                            modifier = Modifier.weight(1f),
                            testTag = "practice_open_story_btn"
                        )
                        PracticePuzzleTile(
                            title = "Bit Logic",
                            subtitle = "4-bit ALU",
                            icon = Icons.Default.Memory,
                            onClick = { onOpenBrainPuzzles(BrainPuzzleTab.BIT_LOGIC) },
                            modifier = Modifier.weight(1f),
                            testTag = "practice_open_bitlogic_btn"
                        )
                    }
                }
            }

            // 3. Unified Monochrome Engineering Labs List with technical mode tags
            item {
                Column {
                    Text(
                        text = "Engineering labs",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            PracticeLabRow(
                                icon = Icons.Default.Security,
                                tag = "DIFF",
                                title = "AI-Code Audit Arena",
                                subtitle = "Spot subtle LLM bugs or approve clean PRs",
                                onClick = onOpenAuditArena,
                                testTag = "practice_open_audit_btn"
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            PracticeLabRow(
                                icon = Icons.AutoMirrored.Filled.ShowChart,
                                tag = "O(N)",
                                title = "Big-O Growth Lab",
                                subtitle = "Interactive n-slider curves & latency math",
                                onClick = onOpenBigOLab,
                                testTag = "practice_open_bigo_btn"
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            PracticeLabRow(
                                icon = Icons.Default.Memory,
                                tag = "CPU",
                                title = "Ground-Up Machine Lab",
                                subtitle = "8 frame-by-frame RAM, Stack & Cache tracers",
                                onClick = onOpenMachineLab,
                                testTag = "practice_open_machine_lab_btn"
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            PracticeLabRow(
                                icon = Icons.Default.Bolt,
                                tag = "60S",
                                title = "Ghost Blitz",
                                subtitle = "Race your Personal Best (${data.profile.blitzBestScore} pts)",
                                onClick = { onStartBlitz(blitzSeconds, blitzAllTracks) },
                                testTag = "launch_blitz_button"
                            )
                        }
                    }
                }
            }

            // 4. Clean Mistake Vault Row
            item {
                val mistakeCount = data.mistakes.size
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (mistakeCount > 0) CoralError.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
                    ),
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
                                    imageVector = Icons.Default.Build,
                                    contentDescription = "Mistake Vault",
                                    tint = if (mistakeCount > 0) CoralError else SuccessMint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Mistake Vault",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = if (mistakeCount > 0) "$mistakeCount DUE" else "CLEAR",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (mistakeCount > 0) CoralError else SuccessMint
                            )
                        }
                        if (mistakeCount > 0) {
                            Spacer(Modifier.height(10.dp))
                            Tactile3DButton(
                                text = "REPAIR $mistakeCount MISTAKES",
                                containerColor = CoralError,
                                shadowColor = CoralShadow,
                                height = 44.dp,
                                onClick = onStartMistakeRepair,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "repair_mistakes_button"
                            )
                        }
                    }
                }
            }

            // 5. SM-2 Forgetting-Curve Memory Radar
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = VioletPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "SM-2 Memory Radar",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            if (data.topicMastery.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Complete your first lesson to activate your Ebbinghaus retention radar!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(data.topicMastery, key = { it.id }) { mastery ->
                    val retention = Sm2CognitiveEngine.estimateRetentionPercent(mastery)
                    val isUrgent = Sm2CognitiveEngine.isDueForReview(mastery)
                    val barColor = when {
                        retention >= 75 -> SuccessMint
                        retention >= 50 -> AmberGold
                        else -> CoralError
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mastery.topicName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${mastery.principlePillar} · Next in ${mastery.intervalDays}d · EF ${String.format("%.2f", mastery.easeFactor)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = barColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "$retention%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = barColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { retention / 100f },
                                color = barColor,
                                trackColor = MaterialTheme.colorScheme.outline,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            if (isUrgent || retention < 85) {
                                Spacer(Modifier.height(10.dp))
                                Tactile3DButton(
                                    text = if (isUrgent) "RESCUE NOW" else "BOOST RETENTION",
                                    containerColor = if (isUrgent) VioletPrimary else CobaltPrimary,
                                    shadowColor = if (isUrgent) VioletShadow else CobaltShadow,
                                    height = 42.dp,
                                    onClick = { onStartTopicReview(mastery.id, mastery.topicName) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "sm2_review_${mastery.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimedBlitzScreen(
    durationSeconds: Int,
    trackFilterId: String?,
    personalBestScore: Long = 0L,
    onExit: () -> Unit,
    onComplete: (score: Long, earnedXp: Long, beatGhost: Boolean, outcomes: List<ExerciseOutcome>) -> Unit
) {
    BackHandler { onExit() }

    val pool = remember(trackFilterId) {
        CurriculumCatalog.blitzPool(trackFilterId).shuffled()
    }
    var remainingSec by remember(durationSeconds) { mutableIntStateOf(durationSeconds) }
    var elapsedSec by remember(durationSeconds) { mutableIntStateOf(0) }
    var score by remember { mutableLongStateOf(0L) }
    var combo by remember { mutableIntStateOf(0) }
    var maxCombo by remember { mutableIntStateOf(0) }
    var index by remember { mutableIntStateOf(0) }
    var bonusFlash by remember { mutableStateOf<String?>(null) }
    var ghostOvertaken by remember { mutableStateOf(false) }
    val outcomes = remember { mutableStateListOf<ExerciseOutcome>() }
    var interactionState by remember { mutableStateOf(ExerciseInteractionState()) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        while (!finished && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
            elapsedSec += 1
            if (remainingSec <= 0) finished = true
        }
    }

    LaunchedEffect(bonusFlash) {
        if (bonusFlash != null) {
            delay(950L)
            bonusFlash = null
        }
    }

    if (finished || pool.isEmpty()) {
        val beatGhost = personalBestScore > 0L && score > personalBestScore
        val earnedXp = (25L + score / 10L + if (beatGhost) 25L else 0L).coerceAtMost(300L)
        LaunchedEffect(Unit) {
            ArcadeSoundEngine.play(if (beatGhost) SoundCue.BOSS_VICTORY else SoundCue.CORRECT)
        }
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
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_victory_1796825068623),
                    contentDescription = "Blitz run complete",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(190.dp)
                        .clip(RoundedCornerShape(28.dp))
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = if (beatGhost) "Ghost Defeated!" else "Blitz Complete!",
                    style = MaterialTheme.typography.displayLarge,
                    color = if (beatGhost) SuccessMint else AmberGold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Score: $score pts · Peak Combo: x$maxCombo · +$earnedXp XP",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                if (personalBestScore > 0L) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (beatGhost) "New Personal Best! Beat your Ghost ($personalBestScore) by +${score - personalBestScore} pts!"
                        else "Personal Best Ghost: $personalBestScore pts",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (beatGhost) SuccessMint else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(24.dp))
                Tactile3DButton(
                    text = "SAVE BLITZ SCORE",
                    containerColor = AmberGold,
                    shadowColor = AmberShadow,
                    onClick = { onComplete(score, earnedXp, beatGhost, outcomes.toList()) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "blitz_done_button"
                )
            }
        }
        return
    }

    val currentExercise = pool[index % pool.size]
    val multiplier = when {
        combo >= 6 -> 5
        combo >= 4 -> 3
        combo >= 2 -> 2
        else -> 1
    }
    val feverMode = combo >= 4
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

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
            // Blitz Arcade Header
            Surface(
                color = if (feverMode) AmberGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = onExit,
                            modifier = Modifier.testTag("blitz_close_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Exit Blitz")
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Timer",
                                tint = if (remainingSec <= 10) CoralError else AmberGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${remainingSec}s",
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (remainingSec <= 10) CoralError else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (feverMode) AmberGold else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = "Combo",
                                        tint = if (feverMode) PureWhite else AmberGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "x$multiplier",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (feverMode) PureWhite else AmberShadow
                                    )
                                }
                            }
                            Text(
                                text = "$score",
                                style = MaterialTheme.typography.headlineSmall,
                                color = EmeraldPrimary
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (remainingSec.toFloat() / durationSeconds.toFloat()).coerceIn(0f, 1f) },
                        color = if (remainingSec <= 10) CoralError else AmberGold,
                        trackColor = MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )

                    if (personalBestScore > 0L) {
                        val ghostPace = ((personalBestScore * elapsedSec) / durationSeconds.coerceAtLeast(1))
                            .coerceAtMost(personalBestScore)
                        val delta = score - ghostPace
                        val ahead = delta >= 0L
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PB GHOST: $ghostPace / $personalBestScore",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (ahead) "+$delta AHEAD OF GHOST" else "$delta BEHIND GHOST",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ahead) SuccessMint else CoralError
                            )
                        }
                    }
                }
            }

            if (bonusFlash != null) {
                Surface(
                    color = if (bonusFlash!!.startsWith("+") || bonusFlash!!.startsWith("GHOST")) SuccessMint else CoralError,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = bonusFlash!!,
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                ExerciseInteractiveCard(
                    exercise = currentExercise,
                    locked = false,
                    onStateChanged = { interactionState = it }
                )
            }

            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Tactile3DButton(
                        text = "LOCK IN ANSWER",
                        enabled = interactionState.canCheck,
                        containerColor = if (feverMode) SunburstYellow else EmeraldPrimary,
                        shadowColor = if (feverMode) AmberShadow else EmeraldShadow,
                        contentColor = if (feverMode) InkPrimary else PureWhite,
                        onClick = {
                            val correct = interactionState.evaluateAnswer()
                            outcomes.add(ExerciseOutcome(currentExercise, correct, true))
                            if (correct) {
                                combo += 1
                                maxCombo = maxOf(maxCombo, combo)
                                val pts = 25L * multiplier
                                score += pts
                                val beatGhostNow = personalBestScore > 0L && score > personalBestScore && !ghostOvertaken
                                ByteHapticEngine.performCorrectAnswer(
                                    context = context,
                                    fallbackHaptic = haptic,
                                    combo = combo,
                                    calibratedProof = beatGhostNow || combo % 3 == 0
                                )
                                if (beatGhostNow) {
                                    ghostOvertaken = true
                                    bonusFlash = "GHOST OVERTAKEN! NEW PERSONAL BEST!"
                                    ArcadeSoundEngine.play(SoundCue.GHOST_OVERTAKE)
                                } else if (combo % 3 == 0) {
                                    remainingSec += 3
                                    bonusFlash = "+$pts PTS · FEVER +3s BONUS!"
                                    ArcadeSoundEngine.playMoodReaction(
                                        mood = ByteMood.HYPED,
                                        isTap = false,
                                        comboStep = combo
                                    )
                                } else {
                                    bonusFlash = "+$pts PTS (x$multiplier COMBO)"
                                    ArcadeSoundEngine.playMoodReaction(
                                        mood = if (combo >= 2) ByteMood.HYPED else ByteMood.CHEERFUL,
                                        isTap = false,
                                        comboStep = combo
                                    )
                                }
                            } else {
                                combo = 0
                                bonusFlash = "COMBO RESET — CHECK THE INVARIANT!"
                                ByteHapticEngine.performWrongAnswer(
                                    context = context,
                                    fallbackHaptic = haptic,
                                    highStakes = feverMode
                                )
                                ArcadeSoundEngine.play(SoundCue.WRONG)
                            }
                            index += 1
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "blitz_submit_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticePuzzleTile(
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
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PracticeLabRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

