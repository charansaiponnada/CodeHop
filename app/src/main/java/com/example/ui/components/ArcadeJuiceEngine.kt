package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SunburstYellow
import com.example.ui.theme.VioletPrimary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure-Kotlin synthesized arcade sound engine (zero external audio asset files,
 * zero network calls, 100% toggleable via user settings).
 */
object ArcadeSoundFx {
    @Volatile
    var enabled: Boolean = true

    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private const val SAMPLE_RATE = 22050

    private val comboScaleHz = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        783.99, // G5
        880.00, // A5
        1046.50 // C6
    )

    fun playTap() {
        if (!enabled) return
        playSequence(listOf(ToneStep(880.0, 22, 0.14)))
    }

    fun playCorrect(combo: Int = 1) {
        if (!enabled) return
        val idx = (combo.coerceAtLeast(1) - 1).coerceAtMost(comboScaleHz.lastIndex)
        val root = comboScaleHz[idx]
        playSequence(
            listOf(
                ToneStep(root, 75, 0.24),
                ToneStep(root * 1.25, 115, 0.26)
            )
        )
    }

    fun playWrong() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneStep(246.94, 95, 0.22),
                ToneStep(185.00, 140, 0.20)
            )
        )
    }

    fun playVictoryFanfare() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneStep(523.25, 85, 0.24),
                ToneStep(659.25, 85, 0.24),
                ToneStep(783.99, 95, 0.25),
                ToneStep(1046.50, 210, 0.28)
            )
        )
    }

    fun playChestOpen() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneStep(587.33, 65, 0.22),
                ToneStep(739.99, 65, 0.24),
                ToneStep(880.00, 75, 0.26),
                ToneStep(1174.66, 180, 0.28)
            )
        )
    }

    private data class ToneStep(val freqHz: Double, val durationMs: Int, val volume: Double)

    private fun playSequence(steps: List<ToneStep>) {
        audioScope.launch {
            runCatching {
                val totalSamples = steps.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val pcm = ShortArray(totalSamples)
                var cursor = 0
                for (step in steps) {
                    val count = (SAMPLE_RATE * step.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / SAMPLE_RATE.toDouble()
                        val progress = i.toDouble() / count.coerceAtLeast(1).toDouble()
                        val attack = (i / 110.0).coerceIn(0.0, 1.0)
                        val decay = exp(-3.4 * progress)
                        val envelope = attack * decay
                        val wave = sin(2.0 * PI * step.freqHz * t) +
                            0.28 * sin(2.0 * PI * step.freqHz * 2.0 * t)
                        val sample = (wave * envelope * step.volume * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        if (cursor < pcm.size) {
                            pcm[cursor++] = sample.toShort()
                        }
                    }
                }

                val bufferBytes = pcm.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(bufferBytes)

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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(minBuf)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val totalMs = steps.sumOf { it.durationMs }.toLong() + 60L
                delay(totalMs)
                track.stop()
                track.release()
            }
        }
    }
}

private data class ConfettiParticle(
    val xStartFrac: Float,
    val vx: Float,
    val vy: Float,
    val sizeDp: Float,
    val color: Color,
    val spinSpeed: Float,
    val isCircle: Boolean
)

/**
 * Full-screen non-blocking confetti burst triggered whenever [burstKey] increases (> 0).
 */
@Composable
fun CelebrationConfettiOverlay(
    burstKey: Int,
    modifier: Modifier = Modifier
) {
    if (burstKey <= 0) return

    val palette = remember {
        listOf(EmeraldPrimary, CobaltPrimary, SuccessMint, AmberGold, SunburstYellow, VioletPrimary, FocusTeal)
    }
    val particles = remember(burstKey) {
        val rng = Random(burstKey * 9973 + 17)
        List(44) {
            ConfettiParticle(
                xStartFrac = 0.25f + rng.nextFloat() * 0.50f,
                vx = (rng.nextFloat() - 0.5f) * 620f,
                vy = -(360f + rng.nextFloat() * 520f),
                sizeDp = 6f + rng.nextFloat() * 6f,
                color = palette[rng.nextInt(palette.size)],
                spinSpeed = (rng.nextFloat() - 0.5f) * 520f,
                isCircle = rng.nextBoolean()
            )
        }
    }

    val progress = remember(burstKey) { Animatable(0f) }
    LaunchedEffect(burstKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1250, easing = LinearEasing)
        )
    }

    val t = progress.value
    if (t >= 0.99f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val gravity = 1480f
        val alpha = (1f - (t * t)).coerceIn(0f, 1f)
        val startY = size.height * 0.42f
        particles.forEach { p ->
            val px = size.width * p.xStartFrac + p.vx * t
            val py = startY + p.vy * t + 0.5f * gravity * t * t
            if (py in -40f..(size.height + 40f)) {
                val pxSize = p.sizeDp.dp.toPx()
                val drawColor = p.color.copy(alpha = alpha)
                if (p.isCircle) {
                    drawCircle(
                        color = drawColor,
                        radius = pxSize * 0.5f,
                        center = Offset(px, py)
                    )
                } else {
                    rotate(degrees = p.spinSpeed * t, pivot = Offset(px, py)) {
                        drawRect(
                            color = drawColor,
                            topLeft = Offset(px - pxSize * 0.5f, py - pxSize * 0.3f),
                            size = Size(pxSize, pxSize * 0.6f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Floating arcade badge popup (e.g., "+25 XP · x3 COMBO!") that springs into view and fades out.
 */
@Composable
fun FloatingRewardBanner(
    message: String?,
    accent: Color = SuccessMint,
    modifier: Modifier = Modifier
) {
    var visible by remember(message) { mutableStateOf(message != null) }
    LaunchedEffect(message) {
        if (message != null) {
            visible = true
            delay(1300L)
            visible = false
        }
    }
    val driftY by animateFloatAsState(
        targetValue = if (visible) -18f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "reward_drift_y"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = visible && message != null,
            enter = fadeIn(tween(150)) + scaleIn(spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)),
            exit = fadeOut(tween(260))
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accent,
                shadowElevation = 6.dp,
                modifier = Modifier.offset { IntOffset(0, driftY.roundToInt()) }
            ) {
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/**
 * Wraps any interactive card so that incrementing [shakeKey] delivers a crisp horizontal shake.
 */
@Composable
fun ShakeableContainer(
    shakeKey: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val offsetX = remember { Animatable(0f) }
    LaunchedEffect(shakeKey) {
        if (shakeKey > 0) {
            val pattern = listOf(-18f, 16f, -12f, 10f, -6f, 0f)
            for (dx in pattern) {
                offsetX.animateTo(dx, animationSpec = tween(durationMillis = 38))
            }
        }
    }
    Box(
        modifier = modifier.offset { IntOffset(offsetX.value.roundToInt(), 0) }
    ) {
        content()
    }
}
