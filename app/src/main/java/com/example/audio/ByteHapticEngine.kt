package com.example.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.example.domain.ByteMood

/**
 * Tactile haptic waveform engine for Byte's emotional states, mascot taps,
 * and correct-answer streaks. Uses Android VibrationEffect waveforms when
 * available and falls back gracefully to Compose HapticFeedback.
 */
object ByteHapticEngine {

    private data class HapticPattern(
        val timingsMs: LongArray,
        val amplitudes: IntArray,
        val fallback: HapticFeedbackType
    )

    fun performMoodReaction(
        context: Context,
        fallbackHaptic: HapticFeedback?,
        mood: ByteMood,
        isTap: Boolean = true
    ) {
        if (ArcadeSoundEngine.isZenSuppressed() && !isTap) return
        val pattern = patternForMood(mood, isTap)
        dispatch(context, fallbackHaptic, pattern)
    }

    fun performCorrectAnswer(
        context: Context,
        fallbackHaptic: HapticFeedback?,
        combo: Int = 1,
        calibratedProof: Boolean = false
    ) {
        if (ArcadeSoundEngine.isZenSuppressed()) return
        val mood = when {
            calibratedProof || combo >= 4 -> ByteMood.PROUD
            combo >= 2 -> ByteMood.HYPED
            else -> ByteMood.CHEERFUL
        }
        dispatch(context, fallbackHaptic, patternForMood(mood, isTap = false))
    }

    fun performWrongAnswer(
        context: Context,
        fallbackHaptic: HapticFeedback?,
        highStakes: Boolean = false
    ) {
        if (ArcadeSoundEngine.isZenSuppressed()) return
        val mood = if (highStakes) ByteMood.STARTLED else ByteMood.ENCOURAGING
        dispatch(context, fallbackHaptic, patternForMood(mood, isTap = false))
    }

    private fun patternForMood(mood: ByteMood, isTap: Boolean): HapticPattern = when (mood) {
        ByteMood.CHEERFUL -> HapticPattern(
            timingsMs = longArrayOf(0, 14, 38, if (isTap) 18 else 26),
            amplitudes = intArrayOf(0, 110, 0, if (isTap) 150 else 185),
            fallback = HapticFeedbackType.TextHandleMove
        )

        ByteMood.HYPED -> HapticPattern(
            timingsMs = longArrayOf(0, 16, 32, 20, 32, 30),
            amplitudes = intArrayOf(0, 125, 0, 175, 0, 225),
            fallback = HapticFeedbackType.LongPress
        )

        ByteMood.PROUD -> HapticPattern(
            timingsMs = longArrayOf(0, 20, 42, 16, 36, 40),
            amplitudes = intArrayOf(0, 140, 0, 120, 0, 240),
            fallback = HapticFeedbackType.LongPress
        )

        ByteMood.THINKING -> HapticPattern(
            timingsMs = longArrayOf(0, 10, 52, 12),
            amplitudes = intArrayOf(0, 85, 0, 110),
            fallback = HapticFeedbackType.TextHandleMove
        )

        ByteMood.ENCOURAGING -> HapticPattern(
            timingsMs = longArrayOf(0, 18, 56, 14),
            amplitudes = intArrayOf(0, 100, 0, 80),
            fallback = HapticFeedbackType.TextHandleMove
        )

        ByteMood.CALM_ZEN -> HapticPattern(
            timingsMs = longArrayOf(0, 28),
            amplitudes = intArrayOf(0, 62),
            fallback = HapticFeedbackType.TextHandleMove
        )

        ByteMood.SLEEPY -> HapticPattern(
            timingsMs = longArrayOf(0, 22),
            amplitudes = intArrayOf(0, 48),
            fallback = HapticFeedbackType.TextHandleMove
        )

        ByteMood.DETERMINED -> HapticPattern(
            timingsMs = longArrayOf(0, 24),
            amplitudes = intArrayOf(0, 180),
            fallback = HapticFeedbackType.LongPress
        )

        ByteMood.STARTLED -> HapticPattern(
            timingsMs = longArrayOf(0, 30, 40, 34),
            amplitudes = intArrayOf(0, 195, 0, 170),
            fallback = HapticFeedbackType.LongPress
        )
    }

    private fun dispatch(
        context: Context,
        fallbackHaptic: HapticFeedback?,
        pattern: HapticPattern
    ) {
        val vibrated = runCatching {
            val vibrator = resolveVibrator(context) ?: return@runCatching false
            if (!vibrator.hasVibrator()) return@runCatching false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (vibrator.hasAmplitudeControl()) {
                    VibrationEffect.createWaveform(pattern.timingsMs, pattern.amplitudes, -1)
                } else {
                    VibrationEffect.createWaveform(pattern.timingsMs, -1)
                }
                vibrator.vibrate(effect)
                true
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern.timingsMs, -1)
                true
            }
        }.getOrDefault(false)

        if (!vibrated) {
            fallbackHaptic?.performHapticFeedback(pattern.fallback)
        }
    }

    private fun resolveVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
