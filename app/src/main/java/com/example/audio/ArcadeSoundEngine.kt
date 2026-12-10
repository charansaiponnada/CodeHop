package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.domain.ByteMood
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.exp
import kotlin.math.sin

enum class SoundCue {
    TAP,
    CORRECT,
    WRONG,
    COMBO_UP,
    BOSS_VICTORY,
    GHOST_OVERTAKE,
    BADGE_UNLOCK
}

/**
 * Zero-asset, zero-permission PCM waveform synthesizer for crisp retro-modern
 * tactile arcade chimes and Byte mascot emotional vocalizations.
 * Automatically stays silent when muted or in Strict Zen mode.
 */
object ArcadeSoundEngine {

    private const val SAMPLE_RATE = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    @Volatile
    private var zenSuppressed: Boolean = false

    fun setSoundEnabled(enabled: Boolean) {
        _soundEnabled.value = enabled
    }

    fun setZenSuppressed(suppressed: Boolean) {
        zenSuppressed = suppressed
    }

    fun isZenSuppressed(): Boolean = zenSuppressed

    fun play(cue: SoundCue, comboStep: Int = 0) {
        if (!_soundEnabled.value || zenSuppressed) return
        scope.launch {
            runCatching {
                val samples = synthesize(cue, comboStep)
                playPcm(samples)
            }
        }
    }

    /**
     * Plays a distinct synthetic arcade sound tailored to Byte's current emotional state
     * when tapped, switching moods, or reacting to an answer.
     */
    fun playMoodReaction(
        mood: ByteMood,
        isTap: Boolean = true,
        comboStep: Int = 0
    ) {
        if (!_soundEnabled.value || zenSuppressed) return
        scope.launch {
            runCatching {
                val samples = synthesizeMood(mood, isTap, comboStep)
                playPcm(samples)
            }
        }
    }

    internal fun synthesize(cue: SoundCue, comboStep: Int = 0): ShortArray = when (cue) {
        SoundCue.TAP -> renderNotes(
            listOf(Note(freqHz = 620.0, freqEndHz = 700.0, durationMs = 28, volume = 0.20, decay = 18.0, wave = WaveShape.TRIANGLE))
        )

        SoundCue.CORRECT -> renderNotes(
            listOf(
                Note(freqHz = 523.25, durationMs = 68, volume = 0.30, decay = 8.0, wave = WaveShape.WARM_SINE), // C5
                Note(freqHz = 659.25, durationMs = 74, volume = 0.32, decay = 8.0, wave = WaveShape.WARM_SINE), // E5
                Note(freqHz = 783.99, freqEndHz = 805.0, durationMs = 130, volume = 0.34, decay = 6.0, wave = WaveShape.TRIANGLE) // G5
            )
        )

        SoundCue.WRONG -> renderNotes(
            listOf(
                Note(freqHz = 250.0, freqEndHz = 220.0, durationMs = 95, volume = 0.28, decay = 7.0, wave = WaveShape.SOFT_SQUARE),
                Note(freqHz = 190.0, freqEndHz = 155.0, durationMs = 140, volume = 0.26, decay = 6.0, wave = WaveShape.SOFT_SQUARE)
            )
        )

        SoundCue.COMBO_UP -> {
            val base = 523.25 * (1.0 + (comboStep.coerceIn(0, 6) * 0.08))
            renderNotes(
                listOf(
                    Note(freqHz = base, durationMs = 52, volume = 0.28, decay = 10.0, wave = WaveShape.TRIANGLE),
                    Note(freqHz = base * 1.25, durationMs = 66, volume = 0.32, decay = 8.0, wave = WaveShape.TRIANGLE),
                    Note(freqHz = base * 1.5, freqEndHz = base * 1.56, durationMs = 115, volume = 0.35, decay = 6.0, wave = WaveShape.WARM_SINE)
                )
            )
        }

        SoundCue.GHOST_OVERTAKE -> renderNotes(
            listOf(
                Note(freqHz = 587.33, durationMs = 60, volume = 0.30, decay = 9.0, wave = WaveShape.TRIANGLE),  // D5
                Note(freqHz = 880.00, durationMs = 65, volume = 0.32, decay = 8.0, wave = WaveShape.TRIANGLE),  // A5
                Note(freqHz = 1174.66, durationMs = 140, volume = 0.34, decay = 6.0, wave = WaveShape.WARM_SINE) // D6
            )
        )

        SoundCue.BADGE_UNLOCK -> renderNotes(
            listOf(
                Note(freqHz = 523.25, durationMs = 65, volume = 0.28, decay = 8.0),
                Note(freqHz = 659.25, durationMs = 65, volume = 0.30, decay = 8.0),
                Note(freqHz = 783.99, durationMs = 65, volume = 0.32, decay = 8.0),
                Note(freqHz = 1046.50, durationMs = 180, volume = 0.36, decay = 5.0)
            )
        )

        SoundCue.BOSS_VICTORY -> renderNotes(
            listOf(
                Note(freqHz = 523.25, durationMs = 80, volume = 0.32, decay = 7.0),  // C5
                Note(freqHz = 659.25, durationMs = 80, volume = 0.34, decay = 7.0),  // E5
                Note(freqHz = 783.99, durationMs = 80, volume = 0.36, decay = 7.0),  // G5
                Note(freqHz = 1046.50, durationMs = 240, volume = 0.38, decay = 4.5) // C6
            )
        )
    }

    internal fun synthesizeMood(
        mood: ByteMood,
        isTap: Boolean = true,
        comboStep: Int = 0
    ): ShortArray = when (mood) {
        ByteMood.CHEERFUL -> renderNotes(
            // Playful frog-hop double chirp
            listOf(
                Note(freqHz = 440.0, freqEndHz = 660.0, durationMs = 52, volume = 0.26, decay = 9.0, wave = WaveShape.TRIANGLE),
                Note(freqHz = 659.25, freqEndHz = 880.0, durationMs = if (isTap) 72 else 105, volume = 0.30, decay = 7.5, wave = WaveShape.WARM_SINE)
            )
        )

        ByteMood.HYPED -> {
            val lift = 1.0 + (comboStep.coerceIn(0, 5) * 0.07)
            renderNotes(
                // Energetic ascending arcade power-up arpeggio
                listOf(
                    Note(freqHz = 523.25 * lift, durationMs = 42, volume = 0.28, decay = 10.0, wave = WaveShape.TRIANGLE),
                    Note(freqHz = 659.25 * lift, durationMs = 46, volume = 0.30, decay = 9.0, wave = WaveShape.TRIANGLE),
                    Note(freqHz = 783.99 * lift, durationMs = 50, volume = 0.32, decay = 8.5, wave = WaveShape.TRIANGLE),
                    Note(freqHz = 1046.50 * lift, freqEndHz = 1120.0 * lift, durationMs = 115, volume = 0.34, decay = 6.0, wave = WaveShape.WARM_SINE)
                )
            )
        }

        ByteMood.PROUD -> renderNotes(
            // Celebratory major-9th chime
            listOf(
                Note(freqHz = 587.33, durationMs = 62, volume = 0.28, decay = 8.0, wave = WaveShape.WARM_SINE),
                Note(freqHz = 739.99, durationMs = 68, volume = 0.30, decay = 7.5, wave = WaveShape.WARM_SINE),
                Note(freqHz = 880.00, durationMs = 74, volume = 0.32, decay = 7.0, wave = WaveShape.TRIANGLE),
                Note(freqHz = 1174.66, durationMs = 160, volume = 0.34, decay = 5.0, wave = WaveShape.WARM_SINE)
            )
        )

        ByteMood.THINKING -> renderNotes(
            // Curious rising sonar / workbench scanner ping
            listOf(
                Note(freqHz = 520.0, freqEndHz = 560.0, durationMs = 45, volume = 0.22, decay = 11.0, wave = WaveShape.WARM_SINE),
                Note(freqHz = 690.0, freqEndHz = 755.0, durationMs = 82, volume = 0.24, decay = 9.0, wave = WaveShape.TRIANGLE)
            )
        )

        ByteMood.ENCOURAGING -> renderNotes(
            // Warm reassuring major-third nudge
            listOf(
                Note(freqHz = 392.00, freqEndHz = 415.0, durationMs = 68, volume = 0.24, decay = 8.5, wave = WaveShape.WARM_SINE),
                Note(freqHz = 493.88, freqEndHz = 523.25, durationMs = 105, volume = 0.26, decay = 7.0, wave = WaveShape.WARM_SINE)
            )
        )

        ByteMood.CALM_ZEN -> renderNotes(
            // Soft pentatonic singing-bowl breath tone
            listOf(
                Note(freqHz = 432.0, durationMs = 120, volume = 0.16, decay = 5.5, wave = WaveShape.PURE_SINE),
                Note(freqHz = 648.0, durationMs = 150, volume = 0.14, decay = 5.0, wave = WaveShape.PURE_SINE)
            )
        )

        ByteMood.SLEEPY -> renderNotes(
            // Gentle descending sleepy sigh blip
            listOf(
                Note(freqHz = 360.0, freqEndHz = 290.0, durationMs = 95, volume = 0.18, decay = 7.5, wave = WaveShape.PURE_SINE),
                Note(freqHz = 270.0, freqEndHz = 215.0, durationMs = 125, volume = 0.16, decay = 6.5, wave = WaveShape.PURE_SINE)
            )
        )

        ByteMood.DETERMINED -> renderNotes(
            // Crisp mechanical lock-in click + firm fifth
            listOf(
                Note(freqHz = 330.0, durationMs = 38, volume = 0.26, decay = 13.0, wave = WaveShape.SOFT_SQUARE),
                Note(freqHz = 493.88, freqEndHz = 520.0, durationMs = 84, volume = 0.30, decay = 8.0, wave = WaveShape.TRIANGLE)
            )
        )

        ByteMood.STARTLED -> renderNotes(
            // Quick comic wobble chirp on impact or startled poke
            listOf(
                Note(freqHz = 540.0, freqEndHz = 290.0, durationMs = 58, volume = 0.26, decay = 9.0, wave = WaveShape.SOFT_SQUARE),
                Note(freqHz = 260.0, freqEndHz = 380.0, durationMs = 74, volume = 0.24, decay = 8.5, wave = WaveShape.TRIANGLE)
            )
        )
    }

    private enum class WaveShape {
        PURE_SINE,
        WARM_SINE,
        TRIANGLE,
        SOFT_SQUARE
    }

    private data class Note(
        val freqHz: Double,
        val freqEndHz: Double = freqHz,
        val durationMs: Int,
        val volume: Double,
        val decay: Double,
        val wave: WaveShape = WaveShape.WARM_SINE
    )

    private fun renderNotes(notes: List<Note>): ShortArray {
        val totalSamples = notes.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
        val buffer = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (SAMPLE_RATE * note.durationMs) / 1000
            var phase = 0.0
            for (i in 0 until count) {
                val progress = i.toDouble() / count.coerceAtLeast(1).toDouble()
                val instantFreq = note.freqHz + (note.freqEndHz - note.freqHz) * progress
                phase += 2.0 * PI * instantFreq / SAMPLE_RATE.toDouble()
                val attack = (i.toDouble() / 70.0).coerceAtMost(1.0)
                val env = attack * exp(-note.decay * progress)
                val waveVal = when (note.wave) {
                    WaveShape.PURE_SINE -> sin(phase)
                    WaveShape.WARM_SINE -> 0.80 * sin(phase) + 0.20 * sin(phase * 2.0)
                    WaveShape.TRIANGLE -> (2.0 / PI) * asin(sin(phase))
                    WaveShape.SOFT_SQUARE -> 0.65 * sin(phase) + 0.25 * sin(phase * 3.0) + 0.10 * sin(phase * 5.0)
                }
                val sample = (waveVal * env * note.volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[offset + i] = sample.toShort()
            }
            offset += count
        }
        return buffer
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        val byteCount = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteCount)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = (samples.size * 1000L) / SAMPLE_RATE + 40L
            Thread.sleep(sleepMs)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}
