package com.example.domain

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.HabitState
import com.example.data.firebase.UserProfile
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Local clock phase driving Byte's time-of-day mood, greeting, and workbench atmosphere.
 */
enum class DayTimePhase(
    val code: String,
    val label: String
) {
    MORNING("AM", "Morning"),
    AFTERNOON("DAY", "Afternoon"),
    EVENING("EVE", "Evening"),
    NIGHT("LATE", "Late Night");

    companion object {
        fun fromHour(hourOfDay: Int): DayTimePhase = when (hourOfDay) {
            in 5..11 -> MORNING
            in 12..16 -> AFTERNOON
            in 17..21 -> EVENING
            else -> NIGHT
        }

        fun current(): DayTimePhase {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            return fromHour(hour)
        }

        fun formattedLocalClock(): String {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            return sdf.format(Date(System.currentTimeMillis()))
        }
    }
}

/**
 * 9 distinct emotional states for Byte, CodeHop's coding frog companion.
 */
enum class ByteMood(
    val label: String,
    val tag: String,
    @DrawableRes val portraitResId: Int
) {
    CHEERFUL(
        label = "Cheerful",
        tag = "READY",
        portraitResId = R.drawable.img_mascot_welcome_1796825070106
    ),
    THINKING(
        label = "Thinking",
        tag = "THINKING",
        portraitResId = R.drawable.byte_mascot_thinking_1796872146564
    ),
    HYPED(
        label = "Hyped",
        tag = "ON FIRE",
        portraitResId = R.drawable.img_mascot_victory_1796825068623
    ),
    ENCOURAGING(
        label = "Encouraging",
        tag = "GOT THIS",
        portraitResId = R.drawable.byte_mascot_thinking_1796872146564
    ),
    CALM_ZEN(
        label = "Calm Zen",
        tag = "ZEN FLOW",
        portraitResId = R.drawable.img_mascot_focus_1796825070774
    ),
    SLEEPY(
        label = "Sleepy",
        tag = "WARM UP",
        portraitResId = R.drawable.img_mascot_welcome_1796825070106
    ),
    DETERMINED(
        label = "Determined",
        tag = "LOCKED IN",
        portraitResId = R.drawable.byte_mascot_determined_1796872146063
    ),
    STARTLED(
        label = "Startled",
        tag = "IMPACT",
        portraitResId = R.drawable.byte_mascot_determined_1796872146063
    ),
    PROUD(
        label = "Proud",
        tag = "VICTORY",
        portraitResId = R.drawable.img_mascot_victory_1796825068623
    )
}

data class ByteEmotionSnapshot(
    val mood: ByteMood,
    val moodTag: String,
    val caption: String,
    @DrawableRes val portraitResId: Int = mood.portraitResId,
    val pokeCaptions: List<String> = emptyList(),
    val timePhase: DayTimePhase = DayTimePhase.current()
)

/**
 * 100% deterministic, AI-free emotion resolver mapping live app telemetry and local time
 * into Byte's emotional states, expressions, and short companion lines.
 */
object ByteEmotionEngine {

    private fun todayUtcKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(System.currentTimeMillis()))
    }

    fun resolveHomeMood(
        profile: UserProfile,
        habitState: HabitState,
        isFocusMode: Boolean,
        hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    ): ByteEmotionSnapshot {
        val todayCount = habitState.dailyActivity[todayUtcKey()] ?: 0
        val phase = DayTimePhase.fromHour(hourOfDay)

        if (isFocusMode) {
            val focusLine = when (phase) {
                DayTimePhase.MORNING -> "Quiet morning session — build one clean mental model first."
                DayTimePhase.AFTERNOON -> if (todayCount > 0) "Steady afternoon rhythm. Stay with your active goal." else "Midday deep focus ready. Zero noise."
                DayTimePhase.EVENING -> "Calm evening review — reinforce today's invariants before rest."
                DayTimePhase.NIGHT -> "Low-glare late session — one short drill, zero burnout."
            }
            return ByteEmotionSnapshot(
                mood = if (phase == DayTimePhase.NIGHT && todayCount == 0) ByteMood.SLEEPY else ByteMood.CALM_ZEN,
                moodTag = "ZEN · ${phase.label.uppercase()}",
                caption = focusLine,
                timePhase = phase,
                pokeCaptions = listOf(
                    "Breathe in, trace the logic, breathe out.",
                    "Zero noise. Just clean mental models.",
                    "Short daily focus compounds faster than cramming."
                )
            )
        }

        return when {
            profile.hearts <= 1L -> ByteEmotionSnapshot(
                mood = ByteMood.ENCOURAGING,
                moodTag = "LOW HEARTS",
                caption = "Down to ${profile.hearts} heart. Tap Hearts for a free 60s Rescue refill.",
                timePhase = phase,
                pokeCaptions = listOf(
                    "Mistakes are data. Rescue drills refill all 5 hearts free.",
                    "Focus Sprint never drops hearts — great for warming up."
                )
            )

            todayCount >= 3 || profile.streakDays >= 5L -> ByteEmotionSnapshot(
                mood = if (phase == DayTimePhase.NIGHT) ByteMood.PROUD else ByteMood.HYPED,
                moodTag = if (profile.streakDays >= 2L) "${profile.streakDays}D STREAK · ${phase.code}" else "MOMENTUM · ${phase.code}",
                caption = when {
                    phase == DayTimePhase.NIGHT -> "Strong work today (${profile.streakDays}d streak). Wrap cleanly tonight."
                    profile.streakDays >= 2L -> "${profile.streakDays}-day streak active this ${phase.label.lowercase()}. Ready for the next node?"
                    else -> "$todayCount sessions logged today. Workbench is running hot."
                },
                timePhase = phase,
                pokeCaptions = listOf(
                    "Keep the combo rolling — try an Invariant Tower climb.",
                    "Your mental models are getting sharper every session.",
                    "Boss Exams grant 2x XP when you're ready."
                )
            )

            (phase == DayTimePhase.NIGHT && todayCount == 0) ||
                (todayCount == 0 && profile.lessonsCompletedTotal > 0L && phase == DayTimePhase.MORNING) ->
                ByteEmotionSnapshot(
                    mood = ByteMood.SLEEPY,
                    moodTag = "${phase.label.uppercase()} · WARM UP",
                    caption = if (phase == DayTimePhase.NIGHT) {
                        "Late night session — run one calm 3-minute review before calling it."
                    } else {
                        "Good morning. One 3-minute warm-up wakes up today's streak."
                    },
                    timePhase = phase,
                    pokeCaptions = listOf(
                        "One short drill locks today's habit tile in place.",
                        "Even 3 minutes keeps your SM-2 retention curve high.",
                        "Tap Run Drill below whenever you're ready."
                    )
                )

            else -> ByteEmotionSnapshot(
                mood = if (phase == DayTimePhase.EVENING) ByteMood.CALM_ZEN else ByteMood.CHEERFUL,
                moodTag = "${phase.label.uppercase()} · READY",
                caption = when (phase) {
                    DayTimePhase.MORNING -> "Morning session ready. 3 minutes sharpens core CS instincts."
                    DayTimePhase.AFTERNOON -> if (todayCount > 0) "Good midday pace. Pick the next node when ready." else "Afternoon workbench ready — trace a lesson or lab."
                    DayTimePhase.EVENING -> if (todayCount > 0) "Solid evening progress. Consolidate one weak spot." else "Evening check-in — keep your streak alive in 3 minutes."
                    DayTimePhase.NIGHT -> "Quiet late-night pass. One focused drill keeps today green."
                },
                timePhase = phase,
                pokeCaptions = listOf(
                    "Always verify boundary inputs (0, 1, empty) before running.",
                    "Toggle Focus in the header anytime for a quiet workspace.",
                    "Open Studio on the right to inspect Byte's MK builds."
                )
            )
        }
    }

    fun resolveLessonMood(
        feedbackState: Boolean?,
        showMentalHint: Boolean,
        combo: Int,
        isBoss: Boolean,
        bossSecondsLeft: Int,
        hearts: Long
    ): ByteEmotionSnapshot {
        return when {
            feedbackState == false && isBoss -> ByteEmotionSnapshot(
                mood = ByteMood.STARTLED,
                moodTag = "BOSS HIT",
                caption = if (hearts <= 1L) "Last Boss heart! Read the invariant carefully."
                else "Tough hit — steady your breath and take the next one."
            )

            feedbackState == false -> ByteEmotionSnapshot(
                mood = ByteMood.ENCOURAGING,
                moodTag = "RETRY QUEUED",
                caption = "Good catch to learn now. Check the rule below — we'll nail it next try."
            )

            feedbackState == true && combo >= 3 -> ByteEmotionSnapshot(
                mood = ByteMood.HYPED,
                moodTag = "COMBO x$combo",
                caption = "x$combo streak! Your first-principles instincts are locked in."
            )

            feedbackState == true -> ByteEmotionSnapshot(
                mood = ByteMood.PROUD,
                moodTag = "VERIFIED",
                caption = "Clean logic! That mental model just got stronger."
            )

            showMentalHint -> ByteEmotionSnapshot(
                mood = ByteMood.THINKING,
                moodTag = "HINT OPEN",
                caption = "Trace one small input step by step. Notice what never changes."
            )

            isBoss && bossSecondsLeft <= 20 -> ByteEmotionSnapshot(
                mood = ByteMood.STARTLED,
                moodTag = "${bossSecondsLeft}S LEFT",
                caption = "Final stretch! Trust your invariant and lock it in."
            )

            isBoss -> ByteEmotionSnapshot(
                mood = ByteMood.DETERMINED,
                moodTag = "BOSS EXAM",
                caption = "Headband on. No hints — prove the unit under pressure."
            )

            combo >= 2 -> ByteEmotionSnapshot(
                mood = ByteMood.HYPED,
                moodTag = "COMBO x$combo",
                caption = "On a roll! Keep the streak alive."
            )

            else -> ByteEmotionSnapshot(
                mood = ByteMood.THINKING,
                moodTag = "ANALYZING",
                caption = "Read carefully — spot the invariant before choosing."
            )
        }
    }

    fun resolveTowerMood(
        phase: String,
        shields: Int,
        feverMultiplier: Int,
        justTookDamage: Boolean,
        isBossFloor: Boolean,
        extracted: Boolean = false
    ): ByteEmotionSnapshot {
        return when (phase) {
            "LOBBY" -> ByteEmotionSnapshot(
                mood = ByteMood.DETERMINED,
                moodTag = "CLIMB READY",
                caption = "Pack your boosters. Every 3rd floor drafts a Relic; every 5th is a Boss."
            )

            "RELIC_DRAFT" -> ByteEmotionSnapshot(
                mood = ByteMood.THINKING,
                moodTag = "RELIC DRAFT",
                caption = "Choose a passive perk carefully — synergy wins deep floors."
            )

            "SUMMARY" -> if (extracted) {
                ByteEmotionSnapshot(
                    mood = ByteMood.PROUD,
                    moodTag = "EXTRACTED",
                    caption = "Smart extraction! 100% of your vault is safely banked."
                )
            } else {
                ByteEmotionSnapshot(
                    mood = ByteMood.ENCOURAGING,
                    moodTag = "SALVAGED",
                    caption = "Shields broke, but 40% salvage is yours. Ready for another climb?"
                )
            }

            else -> when {
                justTookDamage -> ByteEmotionSnapshot(
                    mood = ByteMood.STARTLED,
                    moodTag = "SHIELD HIT",
                    caption = if (shields <= 1) "Down to 1 shield! Consider banking your vault after this floor."
                    else "Shield absorbed the blow. Recalibrate and keep climbing."
                )

                isBossFloor -> ByteEmotionSnapshot(
                    mood = ByteMood.DETERMINED,
                    moodTag = "GUARDIAN BOSS",
                    caption = "Boss floor ahead — 3x vault loot if you hold the invariant!"
                )

                feverMultiplier >= 3 -> ByteEmotionSnapshot(
                    mood = ByteMood.HYPED,
                    moodTag = "FEVER x$feverMultiplier",
                    caption = "x$feverMultiplier Fever multiplier active! Vault points are soaring."
                )

                else -> ByteEmotionSnapshot(
                    mood = ByteMood.DETERMINED,
                    moodTag = "CLIMBING",
                    caption = "$shields shields holding. Verify each step before committing."
                )
            }
        }
    }

    fun resolveFocusMood(strictZen: Boolean, active: Boolean): ByteEmotionSnapshot {
        return ByteEmotionSnapshot(
            mood = ByteMood.CALM_ZEN,
            moodTag = if (strictZen) "STRICT ZEN" else "FLOW STATE",
            caption = if (!active) {
                "Pick your sprint length. Byte will hold a calm pace beside you."
            } else if (strictZen) {
                "Breathe slowly. One clean thought per prompt."
            } else {
                "Deep flow locked in. Zero hearts lost, pure understanding."
            }
        )
    }

    fun resolveProfileMood(
        profile: UserProfile,
        habitState: HabitState,
        isFocusMode: Boolean
    ): ByteEmotionSnapshot {
        return when {
            isFocusMode -> ByteEmotionSnapshot(
                mood = ByteMood.CALM_ZEN,
                moodTag = "GOAL FOCUS",
                caption = "Calm workspace active. Tracking steady daily minutes."
            )

            profile.streakDays >= 3L || habitState.towerBestFloor >= 5 -> ByteEmotionSnapshot(
                mood = ByteMood.PROUD,
                moodTag = "STRONG FORM",
                caption = "Consistent habits show up in your heatmap. Keep building!"
            )

            else -> ByteEmotionSnapshot(
                mood = ByteMood.CHEERFUL,
                moodTag = "ACTIVE",
                caption = "Tap Byte anytime — every drill levels up your companion rank."
            )
        }
    }
}
