package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.ArcadeSoundEngine
import com.example.audio.SoundCue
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
import com.example.ui.theme.FocusCanvas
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
                Text(
                    text = "Engineering Labs & Practice",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Invariant Tower Roguelite, AI-Code Audit Arena, Big-O Lab, 8 Machine Tracers, and SM-2 Radar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 0. Invariant Tower Endless Single-Player Roguelite Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = FocusCanvas,
                    border = BorderStroke(2.dp, VioletPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Stairs,
                                    contentDescription = "Invariant Tower",
                                    tint = AmberGold,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Invariant Tower",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PureWhite
                                )
                            }
                            Surface(
                                color = AmberGold.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (towerBestFloor > 0) "BEST F$towerBestFloor" else "ROGUELITE",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AmberGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Climb endless CS floors, draft Relics every 3rd floor, beat Guardian Bosses on F5/F10, and spend Gems on 2x XP & Armor boosters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.82f)
                        )
                        Spacer(Modifier.height(14.dp))
                        Tactile3DButton(
                            text = if (xpBoosterCharges > 0) "CLIMB TOWER (2x XP ACTIVE)" else "ENTER INVARIANT TOWER",
                            icon = Icons.Default.Stairs,
                            containerColor = VioletPrimary,
                            shadowColor = VioletShadow,
                            onClick = onOpenInvariantTower,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "practice_open_tower_btn"
                        )
                    }
                }
            }

            // 0.5 CS Brain Arcade (ByteWordle + Incident War Room Story + Bit Logic)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, SuccessMint),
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
                                    imageVector = Icons.Default.GridView,
                                    contentDescription = "CS Brain Arcade",
                                    tint = SuccessMint,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "CS Brain Arcade",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                color = SuccessMint.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "3 MINI-GAMES",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessMint,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Sharpen critical dev thinking with 5-letter CS ByteWordle, branching Incident War Room stories, and 4-bit hardware logic.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Tactile3DButton(
                                text = "BYTEWORDLE",
                                icon = Icons.Default.GridView,
                                containerColor = SuccessMint,
                                shadowColor = com.example.ui.theme.SuccessMintShadow,
                                height = 44.dp,
                                onClick = { onOpenBrainPuzzles(BrainPuzzleTab.WORDLE) },
                                modifier = Modifier.weight(1f),
                                testTag = "practice_open_wordle_btn"
                            )
                            Tactile3DButton(
                                text = "STORY MODE",
                                icon = Icons.Default.AutoStories,
                                containerColor = EmeraldPrimary,
                                shadowColor = EmeraldShadow,
                                height = 44.dp,
                                onClick = { onOpenBrainPuzzles(BrainPuzzleTab.STORY) },
                                modifier = Modifier.weight(1f),
                                testTag = "practice_open_story_btn"
                            )
                        }
                    }
                }
            }

            // 0a. AI-Code Audit Arena + Big-O Complexity Lab Row
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, CobaltPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "AI-Code Audit Arena",
                                tint = CobaltPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Audit Arena",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Spot subtle LLM bugs or approve clean PRs.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Tactile3DButton(
                                text = "AUDIT PRs",
                                containerColor = CobaltPrimary,
                                shadowColor = CobaltShadow,
                                height = 42.dp,
                                onClick = onOpenAuditArena,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "practice_open_audit_btn"
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, EmeraldPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                imageVector = Icons.Default.ShowChart,
                                contentDescription = "Big-O Growth Lab",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Big-O Lab",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Live n-slider curves & latency calculator.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Tactile3DButton(
                                text = "EXPLORE",
                                containerColor = EmeraldPrimary,
                                shadowColor = EmeraldShadow,
                                height = 42.dp,
                                onClick = onOpenBigOLab,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "practice_open_bigo_btn"
                            )
                        }
                    }
                }
            }

            // 0b. Ground-Up Machine Lab Launcher Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, VioletPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Memory,
                                    contentDescription = "Ground-Up Machine Lab",
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Ground-Up Machine Lab",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VioletPrimary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "8 TRACERS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VioletPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Step frame-by-frame through RAM, Binary Search, Call Stacks, Event Loop, Sliding Windows, Hash Buckets, Cache Herd, and Token Buckets.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        Tactile3DButton(
                            text = "OPEN MACHINE LAB",
                            icon = Icons.Default.Memory,
                            containerColor = VioletPrimary,
                            shadowColor = VioletShadow,
                            onClick = onOpenMachineLab,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "practice_open_machine_lab_btn"
                        )
                    }
                }
            }

            // 1. Timed Blitz Arcade Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, AmberGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = "Timed Blitz",
                                    tint = AmberGold,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Timed Blitz Arcade",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AmberGold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "BEST ${data.profile.blitzBestScore}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberShadow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Chain streaks for x2, x3, and x5 combo multipliers + 3s Fever time bonuses!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(60, 90).forEach { secs ->
                                TactileOptionCard(
                                    selected = blitzSeconds == secs,
                                    onClick = { blitzSeconds = secs },
                                    accentColor = AmberGold,
                                    modifier = Modifier.weight(1f),
                                    testTag = "blitz_dur_$secs"
                                ) {
                                    Text(
                                        text = "${secs}s Sprint",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TactileOptionCard(
                                selected = blitzAllTracks,
                                onClick = { blitzAllTracks = true },
                                accentColor = CobaltPrimary,
                                modifier = Modifier.weight(1f),
                                testTag = "blitz_scope_all"
                            ) {
                                Text("All 10 Tracks", style = MaterialTheme.typography.titleSmall)
                            }
                            TactileOptionCard(
                                selected = !blitzAllTracks,
                                onClick = { blitzAllTracks = false },
                                accentColor = CobaltPrimary,
                                modifier = Modifier.weight(1f),
                                testTag = "blitz_scope_active"
                            ) {
                                Text(
                                    data.activeTrack.shortBadge + " Only",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Tactile3DButton(
                            text = "LAUNCH ${blitzSeconds}S BLITZ",
                            icon = Icons.Default.Bolt,
                            containerColor = AmberGold,
                            shadowColor = AmberShadow,
                            onClick = { onStartBlitz(blitzSeconds, blitzAllTracks) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "launch_blitz_button"
                        )
                    }
                }
            }

            // 2. Mistake Vault Card
            item {
                val mistakeCount = data.mistakes.size
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.5.dp,
                        if (mistakeCount > 0) CoralError else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = "Mistake Vault",
                                tint = if (mistakeCount > 0) CoralError else EmeraldPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Mistake Vault ($mistakeCount)",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (mistakeCount > 0) {
                                "Every bug or invariant you missed is captured here until you nail it cleanly."
                            } else {
                                "Clean slate! Any missed first-principle drill will automatically queue here for targeted repair."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (mistakeCount > 0) {
                            Spacer(Modifier.height(12.dp))
                            Tactile3DButton(
                                text = "REPAIR $mistakeCount MISTAKES",
                                containerColor = CoralError,
                                shadowColor = CoralShadow,
                                height = 46.dp,
                                onClick = onStartMistakeRepair,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "repair_mistakes_button"
                            )
                        }
                    }
                }
            }

            // 3. SM-2 Forgetting-Curve Memory Radar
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
                        contentColor = if (feverMode) Color(0xFF1E293B) else PureWhite,
                        onClick = {
                            val correct = interactionState.evaluateAnswer()
                            outcomes.add(ExerciseOutcome(currentExercise, correct, true))
                            if (correct) {
                                combo += 1
                                maxCombo = maxOf(maxCombo, combo)
                                val pts = 25L * multiplier
                                score += pts
                                if (personalBestScore > 0L && score > personalBestScore && !ghostOvertaken) {
                                    ghostOvertaken = true
                                    bonusFlash = "GHOST OVERTAKEN! NEW PERSONAL BEST!"
                                    ArcadeSoundEngine.play(SoundCue.GHOST_OVERTAKE)
                                } else if (combo % 3 == 0) {
                                    remainingSec += 3
                                    bonusFlash = "+$pts PTS · FEVER +3s BONUS!"
                                    ArcadeSoundEngine.play(SoundCue.COMBO_UP, combo)
                                } else {
                                    bonusFlash = "+$pts PTS (x$multiplier COMBO)"
                                    ArcadeSoundEngine.play(if (combo >= 2) SoundCue.COMBO_UP else SoundCue.CORRECT, combo)
                                }
                            } else {
                                combo = 0
                                bonusFlash = "COMBO RESET — CHECK THE INVARIANT!"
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
