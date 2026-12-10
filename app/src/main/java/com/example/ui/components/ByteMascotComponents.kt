package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.audio.ArcadeSoundEngine
import com.example.audio.SoundCue
import com.example.domain.ByteEmotionSnapshot
import com.example.domain.ByteMood
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FocusBorder
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SuccessMintDark
import com.example.ui.theme.SuccessMintSoft
import com.example.ui.theme.SunburstYellow
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Semantic accent color for a given ByteMood, strictly honoring our token palette.
 */
@Composable
fun byteMoodAccent(mood: ByteMood): Color = when (mood) {
    ByteMood.CHEERFUL -> SuccessMint
    ByteMood.THINKING -> AmberGold
    ByteMood.HYPED -> EmeraldPrimary
    ByteMood.ENCOURAGING -> FocusTeal
    ByteMood.CALM_ZEN -> FocusTeal
    ByteMood.SLEEPY -> MaterialTheme.colorScheme.onSurfaceVariant
    ByteMood.DETERMINED -> EmeraldPrimary
    ByteMood.STARTLED -> CoralError
    ByteMood.PROUD -> AmberGold
}

/**
 * Animated Jetpack Compose Canvas rendering of Byte the coding frog with
 * round dark-rimmed glasses, blinking loop, breathing scale, hop/wince physics,
 * and 9 distinct emotional expressions.
 */
@Composable
fun ByteMascotCanvas(
    mood: ByteMood,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    pokeTrigger: Int = 0
) {
    val infiniteTransition = rememberInfiniteTransition(label = "byte_idle_motion")

    // Slow calm breathing vs gentle idle float
    val breathDuration = when (mood) {
        ByteMood.CALM_ZEN -> 3800
        ByteMood.SLEEPY -> 3400
        ByteMood.HYPED -> 620
        ByteMood.PROUD -> 820
        else -> 1800
    }
    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = breathDuration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "byte_breath"
    )

    // Natural eye blink loop
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(mood) {
        if (mood == ByteMood.CALM_ZEN || mood == ByteMood.PROUD) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(if (mood == ByteMood.SLEEPY) 2400L else 3300L)
            isBlinking = true
            delay(130L)
            isBlinking = false
        }
    }

    // One-shot reactive hop (on poke / hyped / proud) and horizontal shake (on startled)
    val hopAnim = remember { Animatable(0f) }
    val shakeAnim = remember { Animatable(0f) }

    LaunchedEffect(mood, pokeTrigger) {
        when {
            mood == ByteMood.STARTLED -> {
                shakeAnim.snapTo(0f)
                shakeAnim.animateTo(-7f, tween(45))
                shakeAnim.animateTo(7f, tween(55))
                shakeAnim.animateTo(-4f, tween(55))
                shakeAnim.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
            }

            mood == ByteMood.HYPED || mood == ByteMood.PROUD || pokeTrigger > 0 -> {
                hopAnim.snapTo(0f)
                hopAnim.animateTo(-7f, tween(110))
                hopAnim.animateTo(
                    0f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }

    val scaleY = when (mood) {
        ByteMood.CALM_ZEN -> 0.96f + breathPhase * 0.08f
        ByteMood.SLEEPY -> 0.97f + breathPhase * 0.04f
        ByteMood.HYPED -> 0.97f + breathPhase * 0.06f
        else -> 0.985f + breathPhase * 0.03f
    }
    val scaleX = when (mood) {
        ByteMood.CALM_ZEN -> 0.98f + breathPhase * 0.04f
        else -> 1f
    }
    val floatY = when (mood) {
        ByteMood.HYPED -> -breathPhase * 4.5f
        ByteMood.PROUD -> -breathPhase * 3.5f
        ByteMood.CHEERFUL -> -breathPhase * 2f
        else -> 0f
    }

    val ringColor = byteMoodAccent(mood)

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Byte mascot feeling ${mood.label}" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(size)
                .offset {
                    IntOffset(
                        x = shakeAnim.value.roundToInt(),
                        y = (hopAnim.value + floatY).roundToInt()
                    )
                }
                .graphicsLayer {
                    this.scaleX = scaleX
                    this.scaleY = scaleY
                }
        ) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.54f

            // Subtle breathing aura halo for Calm Zen & Hyped states
            if (mood == ByteMood.CALM_ZEN || mood == ByteMood.HYPED || mood == ByteMood.PROUD) {
                val auraAlpha = if (mood == ByteMood.CALM_ZEN) 0.14f + breathPhase * 0.14f else 0.16f
                drawCircle(
                    color = ringColor.copy(alpha = auraAlpha),
                    radius = w * (0.43f + breathPhase * 0.04f),
                    center = Offset(cx, cy)
                )
            }

            // Frog body + head silhouette (matching the friendly green Byte illustrations)
            val bodyW = w * 0.68f
            val bodyH = h * 0.60f
            val bodyLeft = cx - bodyW * 0.5f
            val bodyTop = cy - bodyH * 0.44f

            // Top eye bumps (left & right frog crown)
            val bumpR = w * 0.165f
            val leftEyeCenter = Offset(cx - w * 0.16f, cy - h * 0.14f)
            val rightEyeCenter = Offset(cx + w * 0.16f, cy - h * 0.14f)

            drawCircle(color = SuccessMint, radius = bumpR, center = leftEyeCenter)
            drawCircle(color = SuccessMint, radius = bumpR, center = rightEyeCenter)

            // Main rounded body
            drawRoundRect(
                color = SuccessMint,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(bodyW * 0.42f, bodyW * 0.42f)
            )

            // Soft lighter belly patch
            drawOval(
                color = SuccessMintSoft.copy(alpha = 0.65f),
                topLeft = Offset(cx - bodyW * 0.28f, cy + h * 0.04f),
                size = Size(bodyW * 0.56f, bodyH * 0.42f)
            )

            // Subtle outline around lower chin/body for crisp readability on light & dark surfaces
            drawRoundRect(
                color = SuccessMintDark.copy(alpha = 0.45f),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(bodyW * 0.42f, bodyW * 0.42f),
                style = Stroke(width = w * 0.025f)
            )

            // Signature Signal-Orange headband on DETERMINED (and Boss/Tower readiness)
            if (mood == ByteMood.DETERMINED || mood == ByteMood.STARTLED) {
                val bandY = cy - h * 0.27f
                drawRoundRect(
                    color = EmeraldPrimary,
                    topLeft = Offset(cx - bodyW * 0.48f, bandY),
                    size = Size(bodyW * 0.96f, h * 0.10f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                // Trailing headband tie on the left
                val tailPath = Path().apply {
                    moveTo(cx - bodyW * 0.46f, bandY + h * 0.04f)
                    lineTo(cx - bodyW * 0.64f, bandY - h * 0.03f)
                    lineTo(cx - bodyW * 0.58f, bandY + h * 0.10f)
                    close()
                }
                drawPath(tailPath, color = EmeraldPrimary)
            }

            // Tiny crown tick on PROUD
            if (mood == ByteMood.PROUD) {
                val crownY = cy - h * 0.34f
                val crownPath = Path().apply {
                    moveTo(cx - w * 0.12f, crownY + h * 0.07f)
                    lineTo(cx - w * 0.10f, crownY - h * 0.04f)
                    lineTo(cx - w * 0.03f, crownY + h * 0.02f)
                    lineTo(cx, crownY - h * 0.07f)
                    lineTo(cx + w * 0.03f, crownY + h * 0.02f)
                    lineTo(cx + w * 0.10f, crownY - h * 0.04f)
                    lineTo(cx + w * 0.12f, crownY + h * 0.07f)
                    close()
                }
                drawPath(crownPath, color = SunburstYellow)
            }

            // Eye whites inside the bumps
            val eyeR = w * 0.115f
            val glassR = w * 0.145f
            val strokeW = w * 0.042f

            fun drawClosedArcEye(center: Offset, smileUp: Boolean) {
                val arcPath = Path().apply {
                    val r = eyeR * 0.72f
                    moveTo(center.x - r, center.y)
                    quadraticTo(
                        center.x,
                        if (smileUp) center.y - r * 1.15f else center.y + r * 0.85f,
                        center.x + r,
                        center.y
                    )
                }
                drawPath(
                    path = arcPath,
                    color = InkPrimary,
                    style = Stroke(width = strokeW * 0.9f, cap = StrokeCap.Round)
                )
            }

            when {
                isBlinking -> {
                    drawLine(
                        color = InkPrimary,
                        start = Offset(leftEyeCenter.x - eyeR * 0.65f, leftEyeCenter.y),
                        end = Offset(leftEyeCenter.x + eyeR * 0.65f, leftEyeCenter.y),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = InkPrimary,
                        start = Offset(rightEyeCenter.x - eyeR * 0.65f, rightEyeCenter.y),
                        end = Offset(rightEyeCenter.x + eyeR * 0.65f, rightEyeCenter.y),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                }

                mood == ByteMood.CALM_ZEN -> {
                    drawClosedArcEye(leftEyeCenter, smileUp = false)
                    drawClosedArcEye(rightEyeCenter, smileUp = false)
                }

                mood == ByteMood.PROUD -> {
                    drawClosedArcEye(leftEyeCenter, smileUp = true)
                    drawClosedArcEye(rightEyeCenter, smileUp = true)
                }

                else -> {
                    // Open sclera
                    drawCircle(color = PureWhite, radius = eyeR, center = leftEyeCenter)
                    drawCircle(color = PureWhite, radius = eyeR, center = rightEyeCenter)

                    // Pupil offset & size by emotion
                    val pupilOffset = when (mood) {
                        ByteMood.THINKING -> Offset(eyeR * 0.28f, -eyeR * 0.22f)
                        ByteMood.DETERMINED -> Offset(0f, eyeR * 0.06f)
                        ByteMood.SLEEPY -> Offset(0f, eyeR * 0.22f)
                        else -> Offset(0f, 0f)
                    }
                    val pupilR = when (mood) {
                        ByteMood.STARTLED -> eyeR * 0.34f
                        ByteMood.HYPED -> eyeR * 0.64f
                        else -> eyeR * 0.54f
                    }
                    val lPupil = leftEyeCenter + pupilOffset
                    val rPupil = rightEyeCenter + pupilOffset

                    drawCircle(color = InkPrimary, radius = pupilR, center = lPupil)
                    drawCircle(color = InkPrimary, radius = pupilR, center = rPupil)

                    // Crisp specular catchlight dots
                    val glintR = pupilR * 0.34f
                    val glintShift = Offset(-pupilR * 0.3f, -pupilR * 0.32f)
                    drawCircle(color = PureWhite, radius = glintR, center = lPupil + glintShift)
                    drawCircle(color = PureWhite, radius = glintR, center = rPupil + glintShift)

                    if (mood == ByteMood.HYPED) {
                        val subGlint = Offset(pupilR * 0.32f, pupilR * 0.28f)
                        drawCircle(color = SunburstYellow, radius = glintR * 0.7f, center = lPupil + subGlint)
                        drawCircle(color = SunburstYellow, radius = glintR * 0.7f, center = rPupil + subGlint)
                    }

                    // Droopy eyelids for SLEEPY
                    if (mood == ByteMood.SLEEPY) {
                        drawRect(
                            color = SuccessMint,
                            topLeft = Offset(leftEyeCenter.x - eyeR, leftEyeCenter.y - eyeR),
                            size = Size(eyeR * 2f, eyeR * 1.05f)
                        )
                        drawRect(
                            color = SuccessMint,
                            topLeft = Offset(rightEyeCenter.x - eyeR, rightEyeCenter.y - eyeR),
                            size = Size(eyeR * 2f, eyeR * 1.05f)
                        )
                        drawLine(
                            color = InkPrimary,
                            start = Offset(leftEyeCenter.x - eyeR * 0.85f, leftEyeCenter.y + eyeR * 0.05f),
                            end = Offset(leftEyeCenter.x + eyeR * 0.85f, leftEyeCenter.y + eyeR * 0.05f),
                            strokeWidth = strokeW * 0.65f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = InkPrimary,
                            start = Offset(rightEyeCenter.x - eyeR * 0.85f, rightEyeCenter.y + eyeR * 0.05f),
                            end = Offset(rightEyeCenter.x + eyeR * 0.85f, rightEyeCenter.y + eyeR * 0.05f),
                            strokeWidth = strokeW * 0.65f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Signature round dark-rimmed glasses (frames + nose bridge)
            drawCircle(
                color = FocusBorder,
                radius = glassR,
                center = leftEyeCenter,
                style = Stroke(width = strokeW)
            )
            drawCircle(
                color = FocusBorder,
                radius = glassR,
                center = rightEyeCenter,
                style = Stroke(width = strokeW)
            )
            drawLine(
                color = FocusBorder,
                start = Offset(leftEyeCenter.x + glassR, leftEyeCenter.y),
                end = Offset(rightEyeCenter.x - glassR, rightEyeCenter.y),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Expressive eyebrows above glasses
            when (mood) {
                ByteMood.DETERMINED -> {
                    drawLine(
                        color = InkPrimary,
                        start = Offset(leftEyeCenter.x - eyeR * 0.7f, leftEyeCenter.y - eyeR * 0.95f),
                        end = Offset(leftEyeCenter.x + eyeR * 0.65f, leftEyeCenter.y - eyeR * 0.45f),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = InkPrimary,
                        start = Offset(rightEyeCenter.x + eyeR * 0.7f, rightEyeCenter.y - eyeR * 0.95f),
                        end = Offset(rightEyeCenter.x - eyeR * 0.65f, rightEyeCenter.y - eyeR * 0.45f),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                }

                ByteMood.ENCOURAGING -> {
                    drawLine(
                        color = InkPrimary,
                        start = Offset(leftEyeCenter.x - eyeR * 0.65f, leftEyeCenter.y - eyeR * 0.70f),
                        end = Offset(leftEyeCenter.x + eyeR * 0.55f, leftEyeCenter.y - eyeR * 1.05f),
                        strokeWidth = strokeW * 0.75f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = InkPrimary,
                        start = Offset(rightEyeCenter.x + eyeR * 0.65f, rightEyeCenter.y - eyeR * 0.70f),
                        end = Offset(rightEyeCenter.x - eyeR * 0.55f, rightEyeCenter.y - eyeR * 1.05f),
                        strokeWidth = strokeW * 0.75f,
                        cap = StrokeCap.Round
                    )
                }

                ByteMood.THINKING -> {
                    drawLine(
                        color = InkPrimary,
                        start = Offset(rightEyeCenter.x - eyeR * 0.55f, rightEyeCenter.y - eyeR * 1.15f),
                        end = Offset(rightEyeCenter.x + eyeR * 0.55f, rightEyeCenter.y - eyeR * 1.0f),
                        strokeWidth = strokeW * 0.75f,
                        cap = StrokeCap.Round
                    )
                }

                else -> Unit
            }

            // Tiny nostrils
            val nostrilY = cy + h * 0.01f
            drawCircle(color = SuccessMintDark, radius = w * 0.014f, center = Offset(cx - w * 0.032f, nostrilY))
            drawCircle(color = SuccessMintDark, radius = w * 0.014f, center = Offset(cx + w * 0.032f, nostrilY))

            // Rosy cheeks on warm/happy moods
            if (mood == ByteMood.CHEERFUL || mood == ByteMood.HYPED || mood == ByteMood.PROUD || mood == ByteMood.ENCOURAGING) {
                drawOval(
                    color = CoralError.copy(alpha = 0.25f),
                    topLeft = Offset(cx - w * 0.26f, cy + h * 0.03f),
                    size = Size(w * 0.09f, h * 0.05f)
                )
                drawOval(
                    color = CoralError.copy(alpha = 0.25f),
                    topLeft = Offset(cx + w * 0.17f, cy + h * 0.03f),
                    size = Size(w * 0.09f, h * 0.05f)
                )
            }

            // Mouth expression
            val mouthY = cy + h * 0.095f
            val mouthW = w * 0.14f
            when (mood) {
                ByteMood.HYPED, ByteMood.PROUD -> {
                    val openMouth = Path().apply {
                        moveTo(cx - mouthW, mouthY - h * 0.015f)
                        quadraticTo(cx, mouthY + h * 0.13f, cx + mouthW, mouthY - h * 0.015f)
                        close()
                    }
                    drawPath(openMouth, color = InkPrimary)
                }

                ByteMood.STARTLED -> {
                    drawCircle(
                        color = InkPrimary,
                        radius = w * 0.045f,
                        center = Offset(cx, mouthY + h * 0.02f),
                        style = Stroke(width = strokeW * 0.8f)
                    )
                    // Crisp cyan sweat drop on right temple
                    val dropX = cx + w * 0.34f
                    val dropY = cy - h * 0.22f
                    val dropPath = Path().apply {
                        moveTo(dropX, dropY - h * 0.08f)
                        quadraticTo(dropX + w * 0.055f, dropY + h * 0.02f, dropX, dropY + h * 0.04f)
                        quadraticTo(dropX - w * 0.055f, dropY + h * 0.02f, dropX, dropY - h * 0.08f)
                        close()
                    }
                    drawPath(dropPath, color = FocusTeal)
                }

                ByteMood.DETERMINED -> {
                    val firmMouth = Path().apply {
                        moveTo(cx - mouthW * 0.85f, mouthY + h * 0.02f)
                        quadraticTo(cx, mouthY - h * 0.025f, cx + mouthW * 0.85f, mouthY + h * 0.02f)
                    }
                    drawPath(
                        firmMouth,
                        color = InkPrimary,
                        style = Stroke(width = strokeW * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                ByteMood.THINKING -> {
                    drawLine(
                        color = InkPrimary,
                        start = Offset(cx - mouthW * 0.65f, mouthY + h * 0.01f),
                        end = Offset(cx + mouthW * 0.7f, mouthY - h * 0.015f),
                        strokeWidth = strokeW * 0.8f,
                        cap = StrokeCap.Round
                    )
                }

                ByteMood.SLEEPY -> {
                    drawCircle(
                        color = InkPrimary,
                        radius = w * 0.03f,
                        center = Offset(cx, mouthY + h * 0.01f)
                    )
                    // Minimal geometric z-ticks drifting upward on top right
                    val zAlpha = 0.45f + breathPhase * 0.4f
                    val zx = cx + w * 0.31f
                    val zy = cy - h * 0.33f - breathPhase * h * 0.05f
                    drawLine(
                        color = FocusBorder.copy(alpha = zAlpha),
                        start = Offset(zx - w * 0.04f, zy),
                        end = Offset(zx + w * 0.04f, zy),
                        strokeWidth = strokeW * 0.6f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = FocusBorder.copy(alpha = zAlpha),
                        start = Offset(zx + w * 0.04f, zy),
                        end = Offset(zx - w * 0.04f, zy + h * 0.07f),
                        strokeWidth = strokeW * 0.6f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = FocusBorder.copy(alpha = zAlpha),
                        start = Offset(zx - w * 0.04f, zy + h * 0.07f),
                        end = Offset(zx + w * 0.04f, zy + h * 0.07f),
                        strokeWidth = strokeW * 0.6f,
                        cap = StrokeCap.Round
                    )
                }

                else -> {
                    val smile = Path().apply {
                        moveTo(cx - mouthW * 0.85f, mouthY - h * 0.005f)
                        quadraticTo(cx, mouthY + h * 0.085f, cx + mouthW * 0.85f, mouthY - h * 0.005f)
                    }
                    drawPath(
                        smile,
                        color = InkPrimary,
                        style = Stroke(width = strokeW * 0.85f, cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

/**
 * Compact, hardware-instrument styled companion strip showing the live animated
 * ByteMascotCanvas paired with a crisp mood tag and contextual speech caption.
 * Supports tap-to-poke interaction when poke captions or onPoke are supplied.
 */
@Composable
fun ByteCompanionStrip(
    snapshot: ByteEmotionSnapshot,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    darkSurface: Boolean = false,
    onPoke: (() -> Unit)? = null,
    testTag: String? = null
) {
    val haptic = LocalHapticFeedback.current
    var pokeCount by remember(snapshot.mood) { mutableIntStateOf(0) }
    val activeCaption = remember(snapshot, pokeCount) {
        if (pokeCount > 0 && snapshot.pokeCaptions.isNotEmpty()) {
            snapshot.pokeCaptions[(pokeCount - 1) % snapshot.pokeCaptions.size]
        } else {
            snapshot.caption
        }
    }
    val moodColor = byteMoodAccent(snapshot.mood)
    val bgColor = if (darkSurface) {
        com.example.ui.theme.FocusSurface
    } else {
        MaterialTheme.colorScheme.background
    }
    val borderColor = if (darkSurface) {
        FocusBorder
    } else {
        MaterialTheme.colorScheme.outline
    }
    val textColor = if (darkSurface) PureWhite else MaterialTheme.colorScheme.onSurface
    val mutedColor = if (darkSurface) PureWhite.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
    val interactive = onPoke != null || snapshot.pokeCaptions.isNotEmpty()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .let { if (testTag != null) it.testTag(testTag) else it }
            .let { base ->
                if (interactive) {
                    base.clickable(role = Role.Button) {
                        pokeCount += 1
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        ArcadeSoundEngine.play(SoundCue.TAP)
                        onPoke?.invoke()
                    }
                } else {
                    base
                }
            },
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 12.dp,
                vertical = if (compact) 8.dp else 10.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ByteMascotCanvas(
                mood = snapshot.mood,
                size = if (compact) 42.dp else 50.dp,
                pokeTrigger = pokeCount
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(moodColor)
                    )
                    Text(
                        text = snapshot.moodTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = moodColor
                    )
                    if (interactive && !compact) {
                        Text(
                            text = "· TAP BYTE",
                            style = MaterialTheme.typography.labelSmall,
                            color = mutedColor
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                AnimatedContent(
                    targetState = activeCaption,
                    label = "byte_caption_swap"
                ) { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Framed hardware-styled illustrated portrait card paired with Byte's current mood indicator.
 */
@Composable
fun BytePortraitCard(
    mood: ByteMood,
    contentDescription: String,
    modifier: Modifier = Modifier,
    height: Dp = 156.dp,
    darkSurface: Boolean = false
) {
    val borderColor = if (darkSurface) FocusBorder else MaterialTheme.colorScheme.outline
    val surfaceColor = if (darkSurface) com.example.ui.theme.FocusCanvas else MaterialTheme.colorScheme.surface
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = mood.portraitResId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = InkPrimary.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(byteMoodAccent(mood))
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = mood.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite
                    )
                }
            }
        }
    }
}
