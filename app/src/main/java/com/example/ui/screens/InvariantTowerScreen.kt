package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Hexagon
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.ArcadeSoundEngine
import com.example.audio.ByteHapticEngine
import com.example.audio.SoundCue
import com.example.data.HabitState
import com.example.data.LocalHabitStore
import com.example.domain.ByteEmotionEngine
import com.example.domain.ByteMood
import com.example.domain.CurriculumCatalog
import com.example.domain.Exercise
import com.example.domain.ExerciseDifficulty
import com.example.ui.components.ByteCompanionStrip
import com.example.ui.components.BytePortraitCard
import com.example.ui.components.Tactile3DButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralShadow
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.FocusBorder
import com.example.ui.theme.FocusCanvas
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.FocusTealShadow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SuccessMintDark
import com.example.ui.theme.SuccessMintShadow
import com.example.ui.theme.SuccessMintSoft
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletShadow
import com.example.ui.theme.VioletSoft
import com.example.ui.viewmodel.ExerciseOutcome

private enum class TowerPhase {
    LOBBY,
    CLIMBING,
    RELIC_DRAFT,
    SUMMARY
}

private enum class TowerRelic(
    val id: String,
    val title: String,
    val badge: String,
    val description: String,
    val accent: Color,
    val icon: ImageVector
) {
    SHIELD_PATCH(
        id = "shield_patch",
        title = "Shield Patch",
        badge = "+1 SHIELD",
        description = "Increases Max Shields by 1 and repairs 1 Shield immediately.",
        accent = SuccessMint,
        icon = Icons.Default.Shield
    ),
    XP_CORE(
        id = "xp_core",
        title = "Double XP Core",
        badge = "+50% XP",
        description = "Amplifies all XP earned on every remaining floor by +50%.",
        accent = EmeraldPrimary,
        icon = Icons.Default.Bolt
    ),
    INVARIANT_SCANNER(
        id = "scanner_kit",
        title = "Invariant Scanner",
        badge = "+2 SCANS",
        description = "Loads +2 free Scanner hints to reveal first-principle clues on tough floors.",
        accent = FocusTeal,
        icon = Icons.Default.Radar
    ),
    FEVER_OVERDRIVE(
        id = "fever_overdrive",
        title = "Fever Overdrive",
        badge = "+2 COMBO & +15G",
        description = "Jumps your Fever multiplier immediately and adds +15 Gems to your vault.",
        accent = CobaltPrimary,
        icon = Icons.Default.LocalFireDepartment
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InvariantTowerScreen(
    activeTrackId: String,
    activeTrackName: String,
    currentGems: Long,
    currentXp: Long,
    habitState: HabitState,
    onBuyXpBooster: () -> Unit,
    onBuyTowerArmor: () -> Unit,
    onBuyTowerScanners: () -> Unit,
    onConsumePersistentScanner: () -> Boolean,
    onExit: () -> Unit,
    onCompleteRun: (
        floorsCleared: Int,
        earnedXp: Long,
        earnedGems: Long,
        extractedCleanly: Boolean,
        outcomes: List<ExerciseOutcome>
    ) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var phase by remember { mutableStateOf(TowerPhase.LOBBY) }
    var useAllTracks by remember { mutableStateOf(true) }

    // Active run state
    var currentFloor by remember { mutableIntStateOf(1) }
    var floorsCleared by remember { mutableIntStateOf(0) }
    var maxShields by remember { mutableIntStateOf(3) }
    var shields by remember { mutableIntStateOf(3) }
    var combo by remember { mutableIntStateOf(0) }
    var peakCombo by remember { mutableIntStateOf(0) }
    var bonusRunScanners by remember { mutableIntStateOf(0) }
    var xpMultiplierBonus by remember { mutableFloatStateOf(1.0f) }
    var runXpVault by remember { mutableLongStateOf(0L) }
    var runGemVault by remember { mutableLongStateOf(0L) }
    var extractedCleanly by remember { mutableStateOf(true) }

    val draftedRelics = remember { mutableStateListOf<TowerRelic>() }
    val outcomes = remember { mutableStateListOf<ExerciseOutcome>() }
    val usedExerciseIds = remember { mutableStateListOf<String>() }

    var encounterSeed by remember { mutableIntStateOf(0) }
    var currentExercise by remember { mutableStateOf<Exercise?>(null) }
    var interactionState by remember { mutableStateOf(ExerciseInteractionState()) }
    var floorResult by remember { mutableStateOf<Boolean?>(null) } // null = answering, true = cleared, false = shield hit
    var lastFloorXpGain by remember { mutableLongStateOf(0L) }
    var lastFloorGemGain by remember { mutableLongStateOf(0L) }
    var scannerRevealed by remember { mutableStateOf(false) }
    var floorStartMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var relicChoices by remember { mutableStateOf<List<TowerRelic>>(emptyList()) }

    fun pickExerciseForFloor(floorNumber: Int): Exercise {
        val basePool = if (useAllTracks) {
            CurriculumCatalog.allExercises
        } else {
            CurriculumCatalog.exercisesForTrack(activeTrackId)
        }
        val desiredDifficulty = when {
            floorNumber % 5 == 0 -> ExerciseDifficulty.DEEP
            floorNumber <= 2 -> ExerciseDifficulty.FOUNDATION
            floorNumber <= 4 -> ExerciseDifficulty.CORE
            else -> ExerciseDifficulty.DEEP
        }
        val freshPool = basePool.filter { it.id !in usedExerciseIds }
        val effectivePool = freshPool.ifEmpty {
            usedExerciseIds.clear()
            basePool
        }
        val tierMatch = effectivePool.filter { it.difficulty == desiredDifficulty }
        val chosen = (tierMatch.ifEmpty { effectivePool }).random()
        usedExerciseIds.add(chosen.id)
        return chosen
    }

    fun startNewClimb() {
        val startingShields = if (habitState.towerArmorBooster) 4 else 3
        currentFloor = 1
        floorsCleared = 0
        maxShields = startingShields
        shields = startingShields
        combo = 0
        peakCombo = 0
        bonusRunScanners = 0
        xpMultiplierBonus = 1.0f
        runXpVault = 0L
        runGemVault = 0L
        extractedCleanly = true
        draftedRelics.clear()
        outcomes.clear()
        usedExerciseIds.clear()
        floorResult = null
        scannerRevealed = false
        encounterSeed++
        currentExercise = pickExerciseForFloor(1)
        floorStartMs = System.currentTimeMillis()
        phase = TowerPhase.CLIMBING
    }

    fun advanceToFloor(nextFloor: Int) {
        currentFloor = nextFloor
        floorResult = null
        scannerRevealed = false
        encounterSeed++
        currentExercise = pickExerciseForFloor(nextFloor)
        floorStartMs = System.currentTimeMillis()
        phase = TowerPhase.CLIMBING
    }

    fun finalizeExtraction(clean: Boolean) {
        extractedCleanly = clean
        if (clean) {
            ByteHapticEngine.performMoodReaction(context, haptic, ByteMood.PROUD, isTap = false)
            ArcadeSoundEngine.play(SoundCue.BOSS_VICTORY)
        } else {
            ByteHapticEngine.performWrongAnswer(context, haptic, highStakes = true)
            ArcadeSoundEngine.play(SoundCue.WRONG)
        }
        phase = TowerPhase.SUMMARY
    }

    BackHandler {
        when (phase) {
            TowerPhase.LOBBY -> onExit()
            TowerPhase.SUMMARY -> {
                val finalXp = if (extractedCleanly) runXpVault else (runXpVault * 40L / 100L).coerceAtLeast(10L)
                val finalGems = if (extractedCleanly) runGemVault else (runGemVault * 40L / 100L).coerceAtLeast(2L)
                onCompleteRun(floorsCleared, finalXp, finalGems, extractedCleanly, outcomes.toList())
            }
            else -> {
                if (floorsCleared > 0) {
                    finalizeExtraction(clean = true)
                } else {
                    onExit()
                }
            }
        }
    }

    val byteRank = remember(currentXp, habitState.towerBestFloor) {
        LocalHabitStore.computeByteRank(currentXp, habitState.towerBestFloor)
    }

    when (phase) {
        TowerPhase.LOBBY -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onExit,
                                modifier = Modifier.testTag("tower_lobby_close")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close Invariant Tower")
                            }
                            Text(
                                text = "Invariant Tower",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Surface(
                            color = EmeraldPrimary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Diamond,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "$currentGems",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldPrimary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    BytePortraitCard(
                        mood = ByteMood.DETERMINED,
                        contentDescription = "Byte wearing a signal-orange headband ready to climb the Invariant Tower",
                        height = 148.dp,
                        darkSurface = true
                    )

                    Spacer(Modifier.height(12.dp))

                    // Flat Matte Hardware Console Hero (Zero multi-stop gradient slop)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = FocusCanvas,
                        border = BorderStroke(1.dp, FocusBorder)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "TOWER // SOLO CLIMB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGold
                                )
                                Text(
                                    text = "BEST FL ${habitState.towerBestFloor.toString().padStart(2, '0')}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Climb Endless Floors. Draft Relics. Push Your Luck.",
                                style = MaterialTheme.typography.headlineSmall,
                                color = PureWhite
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Every 3rd floor unlocks a Relic Draft. Every 5th floor is a Guardian Boss (3x Loot). Extract anytime to bank 100%, or drop to 40% salvage if shields break.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.78f)
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TowerRulePill(
                                    icon = Icons.Default.Shield,
                                    text = if (habitState.towerArmorBooster) "4 Shields" else "3 Shields",
                                    tint = SuccessMint,
                                    modifier = Modifier.weight(1f)
                                )
                                TowerRulePill(
                                    icon = Icons.Default.Hexagon,
                                    text = "Relic F3/F6",
                                    tint = VioletPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                TowerRulePill(
                                    icon = Icons.Default.WorkspacePremium,
                                    text = "Boss F5/F10",
                                    tint = AmberGold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Challenge Pool Scope
                    Text(
                        text = "CHALLENGE DECK",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = useAllTracks,
                            onClick = { useAllTracks = true },
                            label = { Text("All 10 Tracks Mix") },
                            modifier = Modifier.testTag("tower_scope_all")
                        )
                        FilterChip(
                            selected = !useAllTracks,
                            onClick = { useAllTracks = false },
                            label = { Text(activeTrackName) },
                            modifier = Modifier.testTag("tower_scope_active")
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Gem Power-Up Loadout (Core Meta-Loop!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GEM LOADOUT (SPEND TO CLIMB HIGHER)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Lv.${byteRank.level} ${byteRank.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = VioletPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    TowerBoosterRow(
                        icon = Icons.Default.Bolt,
                        accent = AmberGold,
                        title = "2x XP Booster",
                        subtitle = if (habitState.xpBoosterCharges > 0) {
                            "${habitState.xpBoosterCharges} ready • Doubles XP on your next climb or lesson!"
                        } else {
                            "Doubles all XP banked on your next Tower run or lesson."
                        },
                        actionLabel = if (habitState.xpBoosterCharges > 0) "+1 (25G)" else "25 GEMS",
                        enabled = currentGems >= 25L && habitState.xpBoosterCharges < 10,
                        badgeText = if (habitState.xpBoosterCharges > 0) "x${habitState.xpBoosterCharges} READY" else null,
                        onClick = onBuyXpBooster,
                        testTag = "buy_xp_booster_btn"
                    )
                    Spacer(Modifier.height(8.dp))
                    TowerBoosterRow(
                        icon = Icons.Default.Shield,
                        accent = SuccessMint,
                        title = "Tower Armor (+1 Shield)",
                        subtitle = if (habitState.towerArmorBooster) {
                            "Equipped! You will enter the Tower with 4 Shields."
                        } else {
                            "Start your next climb with 4 Shields instead of 3."
                        },
                        actionLabel = if (habitState.towerArmorBooster) "EQUIPPED" else "20 GEMS",
                        enabled = !habitState.towerArmorBooster && currentGems >= 20L,
                        badgeText = if (habitState.towerArmorBooster) "ACTIVE" else null,
                        onClick = onBuyTowerArmor,
                        testTag = "buy_tower_armor_btn"
                    )
                    Spacer(Modifier.height(8.dp))
                    TowerBoosterRow(
                        icon = Icons.Default.Radar,
                        accent = FocusTeal,
                        title = "Invariant Scanner Pack (+2)",
                        subtitle = "${habitState.towerScannerCharges} scans in bag • Reveal mental-model hints mid-climb.",
                        actionLabel = "15 GEMS",
                        enabled = currentGems >= 15L && habitState.towerScannerCharges < 12,
                        badgeText = "${habitState.towerScannerCharges} LEFT",
                        onClick = onBuyTowerScanners,
                        testTag = "buy_tower_scanner_btn"
                    )

                    Spacer(Modifier.height(22.dp))

                    Tactile3DButton(
                        text = "ENTER INVARIANT TOWER",
                        onClick = { startNewClimb() },
                        icon = Icons.Default.Stairs,
                        containerColor = VioletPrimary,
                        shadowColor = VioletShadow,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "tower_start_btn"
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        TowerPhase.CLIMBING -> {
            val ex = currentExercise ?: return
            val isBossFloor = currentFloor % 5 == 0
            val feverMultiplier = (1 + (combo / 2)).coerceAtMost(4)
            val totalScannersAvailable = habitState.towerScannerCharges + bonusRunScanners

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top Tower HUD
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (isBossFloor) FocusCanvas else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isBossFloor) AmberGold.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (floorsCleared > 0) finalizeExtraction(clean = true) else onExit()
                                    },
                                    modifier = Modifier.testTag("tower_run_exit_btn")
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Extract or exit",
                                        tint = if (isBossFloor) PureWhite else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Surface(
                                    color = if (isBossFloor) AmberGold else VioletPrimary,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (isBossFloor) "GUARDIAN BOSS · F$currentFloor" else "FLOOR $currentFloor",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isBossFloor) FocusCanvas else PureWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Shields HUD
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                repeat(maxShields) { idx ->
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = if (idx < shields) SuccessMint else CoralError.copy(alpha = 0.25f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        // Run Vault + Fever + Scanner bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = CobaltPrimary.copy(alpha = if (combo >= 2) 0.22f else 0.10f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = CobaltPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = "x$feverMultiplier",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CobaltPrimary
                                        )
                                    }
                                }

                                Surface(
                                    color = EmeraldPrimary.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "Vault: +$runXpVault XP · +$runGemVault G",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isBossFloor) PureWhite else EmeraldPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Invariant Scanner Hint Action
                            Surface(
                                color = FocusTeal.copy(alpha = if (scannerRevealed) 0.25f else 0.14f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, FocusTeal.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .testTag("tower_scanner_btn")
                                    .clickable(enabled = !scannerRevealed && floorResult == null && totalScannersAvailable > 0) {
                                        val used = if (bonusRunScanners > 0) {
                                            bonusRunScanners--
                                            true
                                        } else {
                                            onConsumePersistentScanner()
                                        }
                                        if (used) {
                                            scannerRevealed = true
                                            ArcadeSoundEngine.play(SoundCue.TAP)
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Radar,
                                        contentDescription = "Use Invariant Scanner",
                                        tint = FocusTeal,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (scannerRevealed) "SCANNED" else "SCAN ($totalScannersAvailable)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FocusTeal
                                    )
                                }
                            }
                        }

                        if (draftedRelics.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                draftedRelics.forEach { relic ->
                                    Surface(
                                        color = relic.accent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${relic.title} (${relic.badge})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isBossFloor) PureWhite else relic.accent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active Floor Exercise Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(modifier = Modifier.widthIn(max = 600.dp)) {
                        val towerByteSnapshot = remember(shields, feverMultiplier, floorResult, isBossFloor) {
                            ByteEmotionEngine.resolveTowerMood(
                                phase = "CLIMBING",
                                shields = shields,
                                feverMultiplier = feverMultiplier,
                                justTookDamage = floorResult == false,
                                isBossFloor = isBossFloor
                            )
                        }
                        ByteCompanionStrip(
                            snapshot = towerByteSnapshot,
                            compact = true,
                            darkSurface = isBossFloor,
                            modifier = Modifier.padding(bottom = 10.dp),
                            testTag = "tower_byte_reaction_strip"
                        )

                        AnimatedVisibility(visible = scannerRevealed) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = FocusTeal.copy(alpha = 0.12f),
                                border = BorderStroke(1.5.dp, FocusTeal.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        Icons.Default.Radar,
                                        contentDescription = null,
                                        tint = FocusTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "INVARIANT SCANNER HINT",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = FocusTeal
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = ex.firstPrincipleLaw,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        key(encounterSeed, ex.id) {
                            ExerciseInteractiveCard(
                                exercise = ex,
                                locked = floorResult != null,
                                onStateChanged = { interactionState = it },
                                onInstantSolved = {
                                    if (floorResult == null) {
                                        val elapsedMs = System.currentTimeMillis() - floorStartMs
                                        outcomes.add(ExerciseOutcome(ex, correct = true, fastResponse = elapsedMs < 14_000L))
                                        combo++
                                        peakCombo = maxOf(peakCombo, combo)
                                        val nextMult = (1 + (combo / 2)).coerceAtMost(4)
                                        val bossScale = if (isBossFloor) 3L else 1L
                                        val gainedXp = ((16L + currentFloor * 4L) * nextMult * bossScale * xpMultiplierBonus).toLong()
                                        val gainedGems = ((3L + (currentFloor / 2L)) * bossScale).coerceAtLeast(3L)
                                        lastFloorXpGain = gainedXp
                                        lastFloorGemGain = gainedGems
                                        runXpVault += gainedXp
                                        runGemVault += gainedGems
                                        floorsCleared++
                                        floorResult = true
                                        ByteHapticEngine.performCorrectAnswer(
                                            context = context,
                                            fallbackHaptic = haptic,
                                            combo = combo,
                                            calibratedProof = isBossFloor
                                        )
                                        if (isBossFloor) {
                                            ArcadeSoundEngine.play(SoundCue.BOSS_VICTORY, combo)
                                        } else {
                                            ArcadeSoundEngine.playMoodReaction(
                                                mood = if (combo >= 2) ByteMood.HYPED else ByteMood.CHEERFUL,
                                                isTap = false,
                                                comboStep = combo
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                // Bottom Action / Push-Your-Luck Decision Drawer
                AnimatedVisibility(
                    visible = floorResult != null,
                    enter = slideInVertically { it } + fadeIn()
                ) {
                    val cleared = floorResult == true
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = if (cleared) SuccessMintSoft else CoralSoft,
                        border = BorderStroke(
                            1.5.dp,
                            if (cleared) SuccessMint else CoralError
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (cleared) Icons.Default.CheckCircle else Icons.Default.Error,
                                        contentDescription = null,
                                        tint = if (cleared) SuccessMintDark else CoralError,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = when {
                                            cleared && isBossFloor -> "Guardian Boss Defeated!"
                                            cleared -> "Floor $currentFloor Cleared!"
                                            shields > 0 -> "Shield Cracked! ($shields left)"
                                            else -> "All Shields Shattered!"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (cleared) SuccessMintDark else CoralError
                                    )
                                }
                                if (cleared) {
                                    Text(
                                        text = "+$lastFloorXpGain XP · +$lastFloorGemGain G",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SuccessMintDark
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            if (!cleared && interactionState.correctAnswerSummary.isNotBlank()) {
                                Text(
                                    text = "Expected: ${interactionState.correctAnswerSummary}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralError
                                )
                                Spacer(Modifier.height(3.dp))
                            }
                            Text(
                                text = ex.firstPrincipleLaw,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (cleared) SuccessMintDark else CoralShadow
                            )

                            Spacer(Modifier.height(12.dp))

                            if (cleared) {
                                val relicDue = floorsCleared % 3 == 0
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Tactile3DButton(
                                        text = "BANK 100%",
                                        onClick = { finalizeExtraction(clean = true) },
                                        containerColor = EmeraldPrimary,
                                        shadowColor = EmeraldShadow,
                                        height = 50.dp,
                                        modifier = Modifier.weight(0.9f),
                                        testTag = "tower_extract_btn"
                                    )
                                    Tactile3DButton(
                                        text = if (relicDue) "RELIC DRAFT" else "CLIMB F${currentFloor + 1}",
                                        onClick = {
                                            if (relicDue) {
                                                relicChoices = TowerRelic.entries.shuffled().take(3)
                                                ArcadeSoundEngine.play(SoundCue.BADGE_UNLOCK)
                                                phase = TowerPhase.RELIC_DRAFT
                                            } else {
                                                advanceToFloor(currentFloor + 1)
                                            }
                                        },
                                        containerColor = if (relicDue) VioletPrimary else SuccessMint,
                                        shadowColor = if (relicDue) VioletShadow else SuccessMintShadow,
                                        height = 50.dp,
                                        modifier = Modifier.weight(1.25f),
                                        testTag = "tower_climb_next_btn"
                                    )
                                }
                            } else if (shields > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (floorsCleared > 0) {
                                        Tactile3DButton(
                                            text = "EXTRACT",
                                            onClick = { finalizeExtraction(clean = true) },
                                            containerColor = EmeraldPrimary,
                                            shadowColor = EmeraldShadow,
                                            height = 50.dp,
                                            modifier = Modifier.weight(0.85f),
                                            testTag = "tower_emergency_extract_btn"
                                        )
                                    }
                                    Tactile3DButton(
                                        text = "RETRY FLOOR $currentFloor",
                                        onClick = { advanceToFloor(currentFloor) },
                                        containerColor = CobaltPrimary,
                                        shadowColor = CobaltShadow,
                                        height = 50.dp,
                                        modifier = Modifier.weight(1.25f),
                                        testTag = "tower_retry_floor_btn"
                                    )
                                }
                            } else {
                                Tactile3DButton(
                                    text = "COLLECT 40% SALVAGE",
                                    onClick = { finalizeExtraction(clean = false) },
                                    containerColor = CoralError,
                                    shadowColor = CoralShadow,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "tower_salvage_btn"
                                )
                            }
                        }
                    }
                }

                if (floorResult == null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Tactile3DButton(
                                text = if (isBossFloor) "STRIKE GUARDIAN BOSS" else "CHECK INVARIANT",
                                enabled = interactionState.canCheck,
                                onClick = {
                                    val isCorrect = interactionState.evaluateAnswer()
                                    val elapsedMs = System.currentTimeMillis() - floorStartMs
                                    outcomes.add(
                                        ExerciseOutcome(
                                            exercise = ex,
                                            correct = isCorrect,
                                            fastResponse = elapsedMs < 14_000L
                                        )
                                    )
                                    if (isCorrect) {
                                        combo++
                                        peakCombo = maxOf(peakCombo, combo)
                                        val nextMult = (1 + (combo / 2)).coerceAtMost(4)
                                        val bossScale = if (isBossFloor) 3L else 1L
                                        val gainedXp = ((16L + currentFloor * 4L) * nextMult * bossScale * xpMultiplierBonus).toLong()
                                        val gainedGems = ((3L + (currentFloor / 2L)) * bossScale).coerceAtLeast(3L)
                                        lastFloorXpGain = gainedXp
                                        lastFloorGemGain = gainedGems
                                        runXpVault += gainedXp
                                        runGemVault += gainedGems
                                        floorsCleared++
                                        floorResult = true
                                        ByteHapticEngine.performCorrectAnswer(
                                            context = context,
                                            fallbackHaptic = haptic,
                                            combo = combo,
                                            calibratedProof = isBossFloor
                                        )
                                        if (isBossFloor) {
                                            ArcadeSoundEngine.play(SoundCue.BOSS_VICTORY, combo)
                                        } else {
                                            ArcadeSoundEngine.playMoodReaction(
                                                mood = if (combo >= 2) ByteMood.HYPED else ByteMood.CHEERFUL,
                                                isTap = false,
                                                comboStep = combo
                                            )
                                        }
                                    } else {
                                        shields = (shields - 1).coerceAtLeast(0)
                                        combo = 0
                                        floorResult = false
                                        ByteHapticEngine.performWrongAnswer(
                                            context = context,
                                            fallbackHaptic = haptic,
                                            highStakes = true
                                        )
                                        ArcadeSoundEngine.play(SoundCue.WRONG)
                                    }
                                },
                                containerColor = if (isBossFloor) AmberGold else EmeraldPrimary,
                                shadowColor = if (isBossFloor) AmberShadow else EmeraldShadow,
                                contentColor = if (isBossFloor) FocusCanvas else PureWhite,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "tower_check_btn"
                            )
                        }
                    }
                }
            }
        }

        TowerPhase.RELIC_DRAFT -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FocusCanvas)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 580.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = VioletPrimary.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "RELIC VAULT · FLOOR $floorsCleared CLEARED",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberGold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Draft 1 Relic For Your Climb",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Relics stack until you extract or your shields break.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(16.dp))
                    BytePortraitCard(
                        mood = ByteMood.THINKING,
                        contentDescription = "Byte pondering which Relic to draft",
                        height = 136.dp,
                        darkSurface = true
                    )
                    Spacer(Modifier.height(10.dp))
                    ByteCompanionStrip(
                        snapshot = remember(shields) {
                            ByteEmotionEngine.resolveTowerMood(
                                phase = "RELIC_DRAFT",
                                shields = shields,
                                feverMultiplier = 1,
                                justTookDamage = false,
                                isBossFloor = false
                            )
                        },
                        compact = true,
                        darkSurface = true
                    )
                    Spacer(Modifier.height(18.dp))

                    relicChoices.forEach { relic ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("relic_choice_${relic.id}")
                                .clickable {
                                    draftedRelics.add(relic)
                                    when (relic) {
                                        TowerRelic.SHIELD_PATCH -> {
                                            maxShields = (maxShields + 1).coerceAtMost(6)
                                            shields = (shields + 1).coerceAtMost(maxShields)
                                        }
                                        TowerRelic.XP_CORE -> {
                                            xpMultiplierBonus += 0.5f
                                        }
                                        TowerRelic.INVARIANT_SCANNER -> {
                                            bonusRunScanners += 2
                                        }
                                        TowerRelic.FEVER_OVERDRIVE -> {
                                            combo += 2
                                            peakCombo = maxOf(peakCombo, combo)
                                            runGemVault += 15L
                                        }
                                    }
                                    ByteHapticEngine.performMoodReaction(
                                        context = context,
                                        fallbackHaptic = haptic,
                                        mood = ByteMood.PROUD,
                                        isTap = false
                                    )
                                    ArcadeSoundEngine.playMoodReaction(
                                        mood = ByteMood.PROUD,
                                        isTap = false,
                                        comboStep = combo + 1
                                    )
                                    advanceToFloor(currentFloor + 1)
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = FocusSurface,
                            border = BorderStroke(2.dp, relic.accent.copy(alpha = 0.75f))
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(relic.accent.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = relic.icon,
                                        contentDescription = null,
                                        tint = relic.accent,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = relic.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PureWhite
                                        )
                                        Surface(
                                            color = relic.accent.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = relic.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = relic.accent,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = relic.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.80f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Tactile3DButton(
                        text = "SKIP RELIC & BANK 100% LOOT",
                        onClick = { finalizeExtraction(clean = true) },
                        containerColor = EmeraldPrimary,
                        shadowColor = EmeraldShadow,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "tower_relic_extract_btn"
                    )
                }
            }
        }

        TowerPhase.SUMMARY -> {
            val rawXp = runXpVault.coerceAtLeast(if (floorsCleared > 0) 20L else 10L)
            val rawGems = runGemVault.coerceAtLeast(if (floorsCleared > 0) 5L else 2L)
            val finalXp = if (extractedCleanly) rawXp else (rawXp * 40L / 100L).coerceAtLeast(10L)
            val finalGems = if (extractedCleanly) rawGems else (rawGems * 40L / 100L).coerceAtLeast(2L)
            val has2xBooster = habitState.xpBoosterCharges > 0
            val displayXp = if (has2xBooster) finalXp * 2L else finalXp
            val isNewRecord = floorsCleared > habitState.towerBestFloor

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 520.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BytePortraitCard(
                        mood = if (extractedCleanly) ByteMood.PROUD else ByteMood.ENCOURAGING,
                        contentDescription = "Byte Tower Summary",
                        height = 156.dp
                    )
                    Spacer(Modifier.height(14.dp))

                    if (isNewRecord) {
                        Surface(
                            color = AmberSoft,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "NEW PERSONAL TOWER RECORD!",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberShadow,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    Text(
                        text = if (extractedCleanly) "Clean Extraction!" else "Shields Shattered (Salvage)",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (extractedCleanly) {
                            "You locked in 100% of your run vault before the Tower could break your shields."
                        } else {
                            "You pushed deep and salvaged 40% of your vault. Equip Tower Armor or Scanners to climb even higher!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryStatTile(
                            label = "FLOORS",
                            value = "F$floorsCleared",
                            accent = VioletPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatTile(
                            label = if (has2xBooster) "2x XP!" else "XP BANKED",
                            value = "+$displayXp",
                            accent = AmberGold,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatTile(
                            label = "GEMS",
                            value = "+$finalGems",
                            accent = EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (has2xBooster) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = AmberSoft,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AmberGold)
                        ) {
                            Text(
                                text = "2x XP Booster activated! (+$finalXp bonus XP included)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberShadow,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Peak Combo: x${(1 + (peakCombo / 2)).coerceAtMost(4)} · Relics Drafted: ${draftedRelics.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(22.dp))
                    Tactile3DButton(
                        text = "BANK LOOT & CONTINUE",
                        onClick = {
                            onCompleteRun(
                                floorsCleared,
                                finalXp,
                                finalGems,
                                extractedCleanly,
                                outcomes.toList()
                            )
                        },
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        containerColor = SuccessMint,
                        shadowColor = SuccessMintShadow,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "tower_claim_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun TowerRulePill(
    icon: ImageVector,
    text: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = PureWhite.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.40f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = PureWhite
            )
        }
    }
}

@Composable
private fun TowerBoosterRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    actionLabel: String,
    enabled: Boolean,
    badgeText: String?,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, if (badgeText != null) accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (badgeText != null) {
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Tactile3DButton(
                text = actionLabel,
                onClick = onClick,
                enabled = enabled,
                containerColor = accent,
                shadowColor = accent.copy(alpha = 0.72f),
                height = 42.dp,
                lipDepth = 3.dp,
                modifier = Modifier.width(104.dp),
                testTag = testTag
            )
        }
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
