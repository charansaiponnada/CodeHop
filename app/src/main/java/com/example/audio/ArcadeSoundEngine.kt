package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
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
 * tactile arcade chimes. Automatically stays silent when muted or in Strict Zen mode.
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

    fun play(cue: SoundCue, comboStep: Int = 0) {
        if (!_soundEnabled.value || zenSuppressed) return
        scope.launch {
            runCatching {
                val samples = synthesize(cue, comboStep)
                playPcm(samples)
            }
        }
    }

    private fun synthesize(cue: SoundCue, comboStep: Int): ShortArray = when (cue) {
        SoundCue.TAP -> renderNotes(
            listOf(Note(freqHz = 620.0, durationMs = 28, volume = 0.20, decay = 18.0))
        )

        SoundCue.CORRECT -> renderNotes(
            listOf(
                Note(freqHz = 523.25, durationMs = 70, volume = 0.30, decay = 8.0), // C5
                Note(freqHz = 659.25, durationMs = 75, volume = 0.32, decay = 8.0), // E5
                Note(freqHz = 783.99, durationMs = 130, volume = 0.34, decay = 6.0) // G5
            )
        )

        SoundCue.WRONG -> renderNotes(
            listOf(
                Note(freqHz = 240.0, durationMs = 95, volume = 0.28, decay = 7.0),
                Note(freqHz = 185.0, durationMs = 140, volume = 0.26, decay = 6.0)
            )
        )

        SoundCue.COMBO_UP -> {
            val base = 523.25 * (1.0 + (comboStep.coerceIn(0, 6) * 0.08))
            renderNotes(
                listOf(
                    Note(freqHz = base, durationMs = 55, volume = 0.28, decay = 10.0),
                    Note(freqHz = base * 1.25, durationMs = 70, volume = 0.32, decay = 8.0),
                    Note(freqHz = base * 1.5, durationMs = 110, volume = 0.35, decay = 6.0)
                )
            )
        }

        SoundCue.GHOST_OVERTAKE -> renderNotes(
            listOf(
                Note(freqHz = 587.33, durationMs = 60, volume = 0.30, decay = 9.0),  // D5
                Note(freqHz = 880.00, durationMs = 65, volume = 0.32, decay = 8.0),  // A5
                Note(freqHz = 1174.66, durationMs = 140, volume = 0.34, decay = 6.0) // D6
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

    private data class Note(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Double,
        val decay: Double
    )

    private fun renderNotes(notes: List<Note>): ShortArray {
        val totalSamples = notes.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
        val buffer = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (SAMPLE_RATE * note.durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE.toDouble()
                val progress = i.toDouble() / count.coerceAtLeast(1).toDouble()
                val attack = (i.toDouble() / 60.0).coerceAtMost(1.0)
                val env = attack * exp(-note.decay * progress)
                // Warm sine + subtle 2nd harmonic for crisp arcade chime clarity
                val wave = 0.80 * sin(2.0 * PI * note.freqHz * t) +
                    0.20 * sin(2.0 * PI * note.freqHz * 2.0 * t)
                val sample = (wave * env * note.volume * Short.MAX_VALUE).toInt()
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
