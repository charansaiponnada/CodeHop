package com.example.domain

import com.example.data.HabitState
import com.example.data.firebase.UserProfile

/**
 * Six escalating collectible action-figure tiers for Byte.
 * Each tier upgrades Byte's articulated armor/tool AND builds a cooler hardware invention
 * on the workbench as the learner completes drills, labs, audits, and tower climbs.
 */
enum class ByteCraftTier(
    val tierIndex: Int,
    val code: String,
    val inventionName: String,
    val figureGear: String,
    val tagline: String,
    val minBuildSteps: Int,
    val craftingLines: List<String>
) {
    MK1_BREADBOARD(
        tierIndex = 0,
        code = "MK-I",
        inventionName = "LED Breadboard",
        figureGear = "Pocket Wrench",
        tagline = "Wiring jumper pins and blinking logic LEDs",
        minBuildSteps = 0,
        craftingLines = listOf(
            "Tightening brass jumpers on row 4...",
            "Blinking first phosphor status LED...",
            "Checking power rail continuity..."
        )
    ),
    MK2_LOGIC_GATE(
        tierIndex = 1,
        code = "MK-II",
        inventionName = "NAND Logic PCB",
        figureGear = "Tool Belt + Soldering Iron",
        tagline = "Soldering custom truth-table logic gates",
        minBuildSteps = 2,
        craftingLines = listOf(
            "Soldering clean NAND gate joints...",
            "Testing 0/1 truth-table outputs...",
            "Routing copper traces across PCB..."
        )
    ),
    MK3_SERVO_SWITCH(
        tierIndex = 2,
        code = "MK-III",
        inventionName = "Mechanical Servo Deck",
        figureGear = "Signal Visor + Calipers",
        tagline = "Machining tactile keycaps and rotary gears",
        minBuildSteps = 5,
        craftingLines = listOf(
            "Calibrating 2.5mm keycap spring travel...",
            "Meshing brass rotary servo teeth...",
            "Tuning crisp mechanical click timing..."
        )
    ),
    MK4_OSCILLOSCOPE(
        tierIndex = 3,
        code = "MK-IV",
        inventionName = "CRT Oscilloscope ALU",
        figureGear = "Cobalt Chestplate + Probe",
        tagline = "Probing live sine waves and an 8-bit register bus",
        minBuildSteps = 9,
        craftingLines = listOf(
            "Locking trigger on 60Hz CRT wave...",
            "Verifying 8-bit carry-lookahead bus...",
            "Zeroing oscilloscope probe drift..."
        )
    ),
    MK5_MICRO_BOT(
        tierIndex = 4,
        code = "MK-V",
        inventionName = "Autonomous Mini-Bot",
        figureGear = "Shoulder Armor + Arc Welder",
        tagline = "Building a hopping micro-bot co-pilot",
        minBuildSteps = 15,
        craftingLines = listOf(
            "Flashing loop-invariant bot firmware...",
            "Syncing twin articulated servo legs...",
            "Running self-balance telemetry check..."
        )
    ),
    MK6_COMPILER_CORE(
        tierIndex = 5,
        code = "MK-VI",
        inventionName = "Quantum Compiler Core",
        figureGear = "Gold Crest + Precision Laser",
        tagline = "Stabilizing hovering orbital rings at zero latency",
        minBuildSteps = 22,
        craftingLines = listOf(
            "Aligning concentric orbital compiler rings...",
            "Tuning zero-allocation core throughput...",
            "Masterpiece hardware humming in sync..."
        )
    )
}

data class ByteWorkshopState(
    val totalBuildSteps: Int,
    val activeTier: ByteCraftTier,
    val nextTier: ByteCraftTier?,
    val partsInTier: Int,
    val partsRequiredForNext: Int,
    val tierProgress: Float,
    val unlockedTiers: List<ByteCraftTier>
) {
    /**
     * Normalized visual build completion inside the active invention (1..4 stages)
     * so every single completed session adds visible parts on the workbench.
     */
    val visualStage: Int
        get() = when {
            nextTier == null -> 4
            tierProgress >= 0.75f -> 4
            tierProgress >= 0.45f -> 3
            tierProgress >= 0.2f -> 2
            else -> 1
        }

    val progressBadge: String
        get() = if (nextTier == null) {
            "MAX MK-VI · $totalBuildSteps BUILDS"
        } else {
            "$partsInTier/$partsRequiredForNext PARTS -> ${nextTier.code}"
        }
}

object ByteWorkshopEngine {

    fun computeTotalBuildSteps(
        profile: UserProfile,
        habitState: HabitState
    ): Int {
        val fromLessons = profile.lessonsCompletedTotal.toInt()
        val fromXp = (profile.xp / 90L).toInt()
        val fromTower = habitState.towerBestFloor
        val fromLabs = habitState.labTracesCompleted
        val fromAudits = habitState.auditBestStreak / 2
        return (fromLessons + fromXp + fromTower + fromLabs + fromAudits).coerceAtLeast(0)
    }

    fun resolve(
        profile: UserProfile,
        habitState: HabitState,
        extraSteps: Int = 0
    ): ByteWorkshopState {
        val total = (computeTotalBuildSteps(profile, habitState) + extraSteps).coerceAtLeast(0)
        return resolveForSteps(total)
    }

    fun resolveForSteps(totalBuildSteps: Int): ByteWorkshopState {
        val clamped = totalBuildSteps.coerceAtLeast(0)
        val tiers = ByteCraftTier.entries
        val active = tiers.lastOrNull { clamped >= it.minBuildSteps } ?: ByteCraftTier.MK1_BREADBOARD
        val next = tiers.getOrNull(active.tierIndex + 1)

        val partsInTier = if (next == null) {
            clamped - active.minBuildSteps + 1
        } else {
            (clamped - active.minBuildSteps).coerceAtLeast(0)
        }
        val required = if (next == null) {
            1
        } else {
            (next.minBuildSteps - active.minBuildSteps).coerceAtLeast(1)
        }
        val progress = if (next == null) {
            1f
        } else {
            // Keep a minimum 16% blueprint foothold so the bench always looks actively under assembly
            (partsInTier.toFloat() / required.toFloat()).coerceIn(0.16f, 1f)
        }
        val unlocked = tiers.filter { clamped >= it.minBuildSteps }

        return ByteWorkshopState(
            totalBuildSteps = clamped,
            activeTier = active,
            nextTier = next,
            partsInTier = partsInTier,
            partsRequiredForNext = required,
            tierProgress = progress,
            unlockedTiers = unlocked
        )
    }
}
