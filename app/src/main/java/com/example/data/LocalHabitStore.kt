package com.example.data

import android.content.Context
import com.example.audio.ArcadeSoundEngine
import com.example.data.firebase.LessonProgressDoc
import com.example.data.firebase.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class MasteryBadge(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlocked: Boolean,
    val progressLabel: String
)

data class ByteCompanionRank(
    val level: Int,
    val title: String,
    val xpIntoLevel: Long,
    val xpForNextLevel: Long,
    val progress: Float
)

enum class AppExperienceMode(val label: String, val subtitle: String) {
    FULL_ARCADE(
        label = "Full Arcade",
        subtitle = "All games, Invariant Tower, Brain Puzzles, Labs, and Gem boosters"
    ),
    GOAL_FOCUS(
        label = "Goal Focus",
        subtitle = "Distraction-free path tuned strictly to your active learning goal"
    )
}

data class HabitState(
    val dailyActivity: Map<String, Int> = emptyMap(),
    val soundEnabled: Boolean = true,
    val customFocusIntention: String = "Verify invariants before trusting code",
    val auditBestStreak: Int = 0,
    val auditTotalReviewed: Int = 0,
    val labTracesCompleted: Int = 0,
    val ghostWins: Int = 0,
    val towerBestFloor: Int = 0,
    val towerTotalFloors: Int = 0,
    val xpBoosterCharges: Int = 0,
    val towerArmorBooster: Boolean = false,
    val towerScannerCharges: Int = 1,
    val experienceMode: AppExperienceMode = AppExperienceMode.FULL_ARCADE
)

/**
 * Per-user local persistence for the 28-day streak heatmap, audio mute toggle,
 * custom focus goals, Audit Arena streaks, Ghost wins, and unlockable Solo Mastery badges.
 */
class LocalHabitStore(
    context: Context,
    private val sessionKey: String
) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "codehop_habit_${sessionKey.take(24)}",
        Context.MODE_PRIVATE
    )

    private val _state = MutableStateFlow(load())
    val state: StateFlow<HabitState> = _state.asStateFlow()

    init {
        ArcadeSoundEngine.setSoundEnabled(_state.value.soundEnabled)
    }

    fun toggleSound(): Boolean {
        val next = !_state.value.soundEnabled
        val updated = _state.value.copy(soundEnabled = next)
        _state.value = updated
        save(updated)
        ArcadeSoundEngine.setSoundEnabled(next)
        return next
    }

    fun setFocusIntention(intention: String) {
        val cleaned = intention.trim().ifBlank { "Verify invariants before trusting code" }.take(64)
        val updated = _state.value.copy(customFocusIntention = cleaned)
        _state.value = updated
        save(updated)
    }

    fun setExperienceMode(mode: AppExperienceMode) {
        val updated = _state.value.copy(experienceMode = mode)
        _state.value = updated
        save(updated)
    }

    fun toggleExperienceMode(): AppExperienceMode {
        val next = if (_state.value.experienceMode == AppExperienceMode.FULL_ARCADE) {
            AppExperienceMode.GOAL_FOCUS
        } else {
            AppExperienceMode.FULL_ARCADE
        }
        setExperienceMode(next)
        return next
    }

    fun recordDailyActivity(dayKey: String = todayUtcKey(), countDelta: Int = 1) {
        val map = _state.value.dailyActivity.toMutableMap()
        map[dayKey] = (map[dayKey] ?: 0) + countDelta.coerceAtLeast(1)
        // Prune older entries beyond last 60 days to keep prefs tiny
        val pruned = map.entries.sortedByDescending { it.key }.take(60).associate { it.key to it.value }
        val updated = _state.value.copy(dailyActivity = pruned)
        _state.value = updated
        save(updated)
    }

    fun recordAuditSession(reviewedCount: Int, bestStreakInRun: Int, dayKey: String = todayUtcKey()) {
        val cur = _state.value
        val map = cur.dailyActivity.toMutableMap()
        map[dayKey] = (map[dayKey] ?: 0) + 1
        val updated = cur.copy(
            dailyActivity = map,
            auditBestStreak = maxOf(cur.auditBestStreak, bestStreakInRun),
            auditTotalReviewed = cur.auditTotalReviewed + reviewedCount.coerceAtLeast(0)
        )
        _state.value = updated
        save(updated)
    }

    fun recordLabTrace(dayKey: String = todayUtcKey()) {
        val cur = _state.value
        val map = cur.dailyActivity.toMutableMap()
        map[dayKey] = (map[dayKey] ?: 0) + 1
        val updated = cur.copy(
            dailyActivity = map,
            labTracesCompleted = cur.labTracesCompleted + 1
        )
        _state.value = updated
        save(updated)
    }

    fun recordGhostWin(dayKey: String = todayUtcKey()) {
        val cur = _state.value
        val map = cur.dailyActivity.toMutableMap()
        map[dayKey] = (map[dayKey] ?: 0) + 1
        val updated = cur.copy(
            dailyActivity = map,
            ghostWins = cur.ghostWins + 1
        )
        _state.value = updated
        save(updated)
    }

    fun recordTowerRun(floorsCleared: Int, dayKey: String = todayUtcKey()) {
        val cur = _state.value
        val map = cur.dailyActivity.toMutableMap()
        map[dayKey] = (map[dayKey] ?: 0) + 1
        val updated = cur.copy(
            dailyActivity = map,
            towerBestFloor = maxOf(cur.towerBestFloor, floorsCleared),
            towerTotalFloors = cur.towerTotalFloors + floorsCleared.coerceAtLeast(0),
            towerArmorBooster = false
        )
        _state.value = updated
        save(updated)
    }

    fun addXpBoosterCharge() {
        val cur = _state.value
        val updated = cur.copy(xpBoosterCharges = (cur.xpBoosterCharges + 1).coerceAtMost(10))
        _state.value = updated
        save(updated)
    }

    fun consumeXpBoosterIfActive(): Boolean {
        val cur = _state.value
        if (cur.xpBoosterCharges <= 0) return false
        val updated = cur.copy(xpBoosterCharges = (cur.xpBoosterCharges - 1).coerceAtLeast(0))
        _state.value = updated
        save(updated)
        return true
    }

    fun equipTowerArmorBooster() {
        val updated = _state.value.copy(towerArmorBooster = true)
        _state.value = updated
        save(updated)
    }

    fun addTowerScanners(count: Int = 2) {
        val cur = _state.value
        val updated = cur.copy(towerScannerCharges = (cur.towerScannerCharges + count).coerceAtMost(12))
        _state.value = updated
        save(updated)
    }

    fun consumeTowerScanner(): Boolean {
        val cur = _state.value
        if (cur.towerScannerCharges <= 0) return false
        val updated = cur.copy(towerScannerCharges = (cur.towerScannerCharges - 1).coerceAtLeast(0))
        _state.value = updated
        save(updated)
        return true
    }

    fun last28DayKeys(nowMs: Long = System.currentTimeMillis()): List<String> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return (27 downTo 0).map { daysAgo ->
            sdf.format(Date(nowMs - daysAgo * 86_400_000L))
        }
    }

    private fun todayUtcKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(System.currentTimeMillis()))
    }

    private fun load(): HabitState {
        val sound = prefs.getBoolean(KEY_SOUND, true)
        val intention = prefs.getString(KEY_INTENTION, "Verify invariants before trusting code")
            ?: "Verify invariants before trusting code"
        val auditBest = prefs.getInt(KEY_AUDIT_BEST, 0)
        val auditTotal = prefs.getInt(KEY_AUDIT_TOTAL, 0)
        val labTraces = prefs.getInt(KEY_LAB_TRACES, 0)
        val ghostWins = prefs.getInt(KEY_GHOST_WINS, 0)
        val towerBest = prefs.getInt(KEY_TOWER_BEST, 0)
        val towerTotal = prefs.getInt(KEY_TOWER_TOTAL, 0)
        val xpBoosts = prefs.getInt(KEY_XP_BOOST, 0)
        val armorBoost = prefs.getBoolean(KEY_TOWER_ARMOR, false)
        val scanners = prefs.getInt(KEY_TOWER_SCANNERS, 1)
        val modeName = prefs.getString(KEY_EXPERIENCE_MODE, AppExperienceMode.FULL_ARCADE.name)
        val experienceMode = AppExperienceMode.entries.firstOrNull { it.name == modeName }
            ?: AppExperienceMode.FULL_ARCADE
        val activityMap = mutableMapOf<String, Int>()
        val rawMap = prefs.getString(KEY_HEATMAP, null)
        if (!rawMap.isNullOrBlank()) {
            runCatching {
                val obj = JSONObject(rawMap)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    activityMap[k] = obj.optInt(k, 0)
                }
            }
        }
        return HabitState(
            dailyActivity = activityMap,
            soundEnabled = sound,
            customFocusIntention = intention,
            auditBestStreak = auditBest,
            auditTotalReviewed = auditTotal,
            labTracesCompleted = labTraces,
            ghostWins = ghostWins,
            towerBestFloor = towerBest,
            towerTotalFloors = towerTotal,
            xpBoosterCharges = xpBoosts,
            towerArmorBooster = armorBoost,
            towerScannerCharges = scanners,
            experienceMode = experienceMode
        )
    }

    private fun save(s: HabitState) {
        val obj = JSONObject()
        s.dailyActivity.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit()
            .putBoolean(KEY_SOUND, s.soundEnabled)
            .putString(KEY_INTENTION, s.customFocusIntention)
            .putInt(KEY_AUDIT_BEST, s.auditBestStreak)
            .putInt(KEY_AUDIT_TOTAL, s.auditTotalReviewed)
            .putInt(KEY_LAB_TRACES, s.labTracesCompleted)
            .putInt(KEY_GHOST_WINS, s.ghostWins)
            .putInt(KEY_TOWER_BEST, s.towerBestFloor)
            .putInt(KEY_TOWER_TOTAL, s.towerTotalFloors)
            .putInt(KEY_XP_BOOST, s.xpBoosterCharges)
            .putBoolean(KEY_TOWER_ARMOR, s.towerArmorBooster)
            .putInt(KEY_TOWER_SCANNERS, s.towerScannerCharges)
            .putString(KEY_EXPERIENCE_MODE, s.experienceMode.name)
            .putString(KEY_HEATMAP, obj.toString())
            .apply()
    }

    companion object {
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_INTENTION = "focus_intention"
        private const val KEY_AUDIT_BEST = "audit_best_streak"
        private const val KEY_AUDIT_TOTAL = "audit_total_reviewed"
        private const val KEY_LAB_TRACES = "lab_traces_completed"
        private const val KEY_GHOST_WINS = "ghost_wins"
        private const val KEY_TOWER_BEST = "tower_best_floor"
        private const val KEY_TOWER_TOTAL = "tower_total_floors"
        private const val KEY_XP_BOOST = "xp_booster_charges"
        private const val KEY_TOWER_ARMOR = "tower_armor_booster"
        private const val KEY_TOWER_SCANNERS = "tower_scanner_charges"
        private const val KEY_EXPERIENCE_MODE = "experience_mode"
        private const val KEY_HEATMAP = "daily_heatmap_json"

        fun computeByteRank(xp: Long, towerBestFloor: Int): ByteCompanionRank {
            val effectiveXp = xp.coerceAtLeast(0L) + towerBestFloor * 20L
            val xpPerLevel = 120L
            val level = ((effectiveXp / xpPerLevel) + 1L).toInt().coerceIn(1, 99)
            val xpInto = effectiveXp % xpPerLevel
            val title = when {
                level >= 15 -> "Grandmaster Architect"
                level >= 10 -> "Systems Sentinel"
                level >= 7 -> "Invariant Knight"
                level >= 4 -> "Cache Ninja"
                level >= 2 -> "Stack Hopper"
                else -> "Spark Tadpole"
            }
            return ByteCompanionRank(
                level = level,
                title = title,
                xpIntoLevel = xpInto,
                xpForNextLevel = xpPerLevel,
                progress = (xpInto.toFloat() / xpPerLevel.toFloat()).coerceIn(0f, 1f)
            )
        }

        fun evaluateBadges(
            profile: UserProfile,
            lessonProgress: Map<String, LessonProgressDoc>,
            habit: HabitState
        ): List<MasteryBadge> {
            val bossCount = lessonProgress.keys.count { it.startsWith("boss_") }
            val activeDays = habit.dailyActivity.values.count { it > 0 }
            return listOf(
                MasteryBadge(
                    id = "first_spark",
                    title = "First Spark",
                    subtitle = "Complete your first lesson or trace",
                    unlocked = profile.lessonsCompletedTotal >= 1L || habit.labTracesCompleted >= 1,
                    progressLabel = if (profile.lessonsCompletedTotal >= 1L || habit.labTracesCompleted >= 1) "Unlocked" else "0/1"
                ),
                MasteryBadge(
                    id = "boss_slayer",
                    title = "Boss Slayer",
                    subtitle = "Conquer a Unit Boss Exam",
                    unlocked = bossCount >= 1,
                    progressLabel = "$bossCount won"
                ),
                MasteryBadge(
                    id = "ghost_buster",
                    title = "Ghost Buster",
                    subtitle = "Beat your Personal Best Ghost in Blitz",
                    unlocked = habit.ghostWins >= 1,
                    progressLabel = "${habit.ghostWins} beat"
                ),
                MasteryBadge(
                    id = "audit_hawk",
                    title = "Audit Hawk",
                    subtitle = "Hit a 3+ streak in AI-Code Audit Arena",
                    unlocked = habit.auditBestStreak >= 3,
                    progressLabel = "${habit.auditBestStreak.coerceAtMost(3)}/3"
                ),
                MasteryBadge(
                    id = "machine_thinker",
                    title = "Machine Thinker",
                    subtitle = "Complete 2 Ground-Up Machine Lab traces",
                    unlocked = habit.labTracesCompleted >= 2,
                    progressLabel = "${habit.labTracesCompleted.coerceAtMost(2)}/2"
                ),
                MasteryBadge(
                    id = "deep_zen",
                    title = "Deep Flow",
                    subtitle = "Log 5+ minutes in Zen Focus Sprints",
                    unlocked = profile.focusMinutesTotal >= 5L,
                    progressLabel = "${profile.focusMinutesTotal.coerceAtMost(5L)}/5m"
                ),
                MasteryBadge(
                    id = "habit_forge",
                    title = "Habit Forge",
                    subtitle = "Build a 3+ day streak or active heatmap days",
                    unlocked = profile.streakDays >= 3L || activeDays >= 3,
                    progressLabel = "${maxOf(profile.streakDays.toInt(), activeDays).coerceAtMost(3)}/3d"
                ),
                MasteryBadge(
                    id = "polyglot_architect",
                    title = "Tower Climber",
                    subtitle = "Reach Floor 5 in Invariant Tower",
                    unlocked = habit.towerBestFloor >= 5,
                    progressLabel = "F${habit.towerBestFloor.coerceAtMost(5)}/5"
                )
            )
        }
    }
}
