package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.domain.ByteCraftTier
import com.example.domain.ByteMood
import com.example.domain.DayTimePhase
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderShadow
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeBorder
import com.example.ui.theme.CodeFunction
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FocusBorder
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SuccessMintDark
import com.example.ui.theme.SuccessMintSoft
import com.example.ui.theme.SunburstYellow
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class ByteActionPose(val label: String) {
    CRAFT("CRAFT"),
    WAVE("WAVE"),
    SCAN("SCAN"),
    CHEER("CHEER")
}

/**
 * Rive / Duolingo-inspired articulated animated action figure of Byte the coding frog
 * standing on a collector's pedestal beside an evolving workbench invention.
 * Features cel-shaded layered vectors, volume-preserving squash-and-stretch physics,
 * glossy glasses glare, tongue smile rig, and 4 interactive state-machine poses.
 */
@Composable
fun ByteActionFigureCanvas(
    mood: ByteMood,
    tier: ByteCraftTier,
    visualStage: Int,
    modifier: Modifier = Modifier,
    calmMode: Boolean = false,
    celebrationBoost: Boolean = false,
    actionPose: ByteActionPose = ByteActionPose.CRAFT,
    timePhase: DayTimePhase = DayTimePhase.current(),
    streakDays: Int = 0,
    actionTrigger: Int = 0,
    darkSurface: Boolean? = null
) {
    val isDark = darkSurface ?: (MaterialTheme.colorScheme.background.luminance() < 0.4f)
    val infinite = rememberInfiniteTransition(label = "byte_action_figure_loop")
    val slowMotion = calmMode || timePhase == DayTimePhase.NIGHT

    val breathPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                when {
                    calmMode -> 4000
                    timePhase == DayTimePhase.NIGHT -> 3400
                    timePhase == DayTimePhase.EVENING -> 2400
                    else -> 1700
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "figure_breath"
    )

    val craftCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                when {
                    slowMotion -> 4200
                    timePhase == DayTimePhase.EVENING -> 1900
                    else -> 1150
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "figure_craft_arm"
    )

    val continuousSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (calmMode) 9000 else 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "invention_spin"
    )

    // Natural eye blink
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(mood, calmMode) {
        if (calmMode || mood == ByteMood.CALM_ZEN || mood == ByteMood.PROUD) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(3200L)
            isBlinking = true
            delay(125L)
            isBlinking = false
        }
    }

    // Reactive tap / pose state-machine burst with volume-preserving squash & stretch
    val actionJump = remember { Animatable(0f) }
    val squashFactor = remember { Animatable(1f) }
    val headTilt = remember { Animatable(0f) }
    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(actionTrigger, celebrationBoost, actionPose) {
        if (actionTrigger > 0 || celebrationBoost || actionPose != ByteActionPose.CRAFT) {
            headTilt.animateTo(
                when (actionPose) {
                    ByteActionPose.SCAN -> 8f
                    ByteActionPose.WAVE -> -6f
                    ByteActionPose.CHEER -> -8f
                    ByteActionPose.CRAFT -> 0f
                },
                spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )
            if (actionTrigger > 0 || celebrationBoost || actionPose == ByteActionPose.CHEER) {
                squashFactor.animateTo(0.84f, tween(70))
                actionJump.animateTo(1f, tween(135))
                squashFactor.animateTo(1.13f, tween(135))
                burstProgress.snapTo(0f)
                burstProgress.animateTo(1f, tween(340))
                actionJump.animateTo(
                    0f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                )
                squashFactor.animateTo(0.89f, tween(80))
                squashFactor.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                burstProgress.snapTo(0f)
            }
            if (actionPose == ByteActionPose.CRAFT) {
                headTilt.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
            }
        } else {
            headTilt.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
        }
    }

    val plateBg = if (isDark) FocusSurface else PureWhite
    val plateBorder = if (isDark) FocusBorder else SoftBorder
    val benchTop = if (isDark) CodeBorder else BorderShadow
    val benchLeg = if (isDark) FocusBorder else InkPrimary.copy(alpha = 0.65f)
    val accent = if (calmMode) FocusTeal else EmeraldPrimary

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics {
                contentDescription = "Animated ${tier.code} Byte action figure crafting ${tier.inventionName}"
            }
    ) {
        val w = size.width
        val h = size.height
        val floorY = h * 0.87f

        // 0. Dynamic time-of-day backdrop horizon & celestial dial (AM -> DAY -> EVE -> LATE)
        val sunColor = when (timePhase) {
            DayTimePhase.MORNING -> AmberGold
            DayTimePhase.AFTERNOON -> EmeraldPrimary
            DayTimePhase.EVENING -> FocusTeal
            DayTimePhase.NIGHT -> CobaltPrimary
        }
        val dialX = when (timePhase) {
            DayTimePhase.MORNING -> w * 0.62f
            DayTimePhase.AFTERNOON -> w * 0.72f
            DayTimePhase.EVENING -> w * 0.82f
            DayTimePhase.NIGHT -> w * 0.88f
        }
        val dialY = when (timePhase) {
            DayTimePhase.MORNING -> h * 0.25f
            DayTimePhase.AFTERNOON -> h * 0.16f
            DayTimePhase.EVENING -> h * 0.24f
            DayTimePhase.NIGHT -> h * 0.20f
        }
        drawLine(
            color = plateBorder.copy(alpha = 0.55f),
            start = Offset(w * 0.54f, h * 0.28f),
            end = Offset(w * 0.94f, h * 0.28f),
            strokeWidth = 1f
        )
        if (timePhase == DayTimePhase.NIGHT) {
            // Crisp geometric crescent moon + 3 quiet star points at Late Night
            val moonR = h * 0.055f
            drawCircle(
                color = sunColor.copy(alpha = 0.18f),
                radius = moonR * 1.65f,
                center = Offset(dialX, dialY)
            )
            drawCircle(
                color = SunburstYellow.copy(alpha = 0.88f),
                radius = moonR,
                center = Offset(dialX, dialY)
            )
            drawCircle(
                color = plateBg,
                radius = moonR * 0.82f,
                center = Offset(dialX + moonR * 0.42f, dialY - moonR * 0.14f)
            )
            val starAlpha = 0.35f + breathPhase * 0.45f
            drawCircle(color = SunburstYellow.copy(alpha = starAlpha), radius = 1.8f, center = Offset(w * 0.58f, h * 0.15f))
            drawCircle(color = FocusTeal.copy(alpha = starAlpha * 0.85f), radius = 1.6f, center = Offset(w * 0.71f, h * 0.12f))
            drawCircle(color = SunburstYellow.copy(alpha = starAlpha * 0.75f), radius = 1.4f, center = Offset(w * 0.79f, h * 0.19f))
        } else {
            drawCircle(
                color = sunColor.copy(alpha = 0.16f + breathPhase * 0.06f),
                radius = h * 0.088f,
                center = Offset(dialX, dialY)
            )
            drawCircle(
                color = sunColor,
                radius = h * 0.034f,
                center = Offset(dialX, dialY)
            )
            if (timePhase == DayTimePhase.MORNING) {
                // Crisp rising sun rays in Morning
                for (deg in listOf(-150.0, -90.0, -30.0)) {
                    val rad = deg * PI / 180.0
                    val r1 = h * 0.055f
                    val r2 = h * 0.095f
                    drawLine(
                        color = AmberGold.copy(alpha = 0.55f),
                        start = Offset(dialX + (cos(rad) * r1).toFloat(), dialY + (sin(rad) * r1).toFloat()),
                        end = Offset(dialX + (cos(rad) * r2).toFloat(), dialY + (sin(rad) * r2).toFloat()),
                        strokeWidth = 1.8f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // 1. Subtle technical ruler floor line & calibration ticks
        drawLine(
            color = plateBorder,
            start = Offset(w * 0.04f, floorY),
            end = Offset(w * 0.96f, floorY),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
        val tickCount = 12
        for (i in 0..tickCount) {
            val tx = w * (0.06f + 0.88f * (i.toFloat() / tickCount))
            val tickH = if (i % 3 == 0) h * 0.045f else h * 0.025f
            drawLine(
                color = plateBorder,
                start = Offset(tx, floorY),
                end = Offset(tx, floorY + tickH),
                strokeWidth = 1.5f
            )
        }

        // 2. Collector's Action-Figure Pedestal (left) + Rhythmic Focus Breathing Rings
        val figureCx = w * 0.28f
        val pedW = w * 0.28f
        val pedH = h * 0.085f

        if (calmMode || mood == ByteMood.CALM_ZEN) {
            // Rhythmic Focus Mode breathing aura expanding & contracting smoothly behind Byte
            val breathCenter = Offset(figureCx, floorY - h * 0.38f)
            val outerR = minOf(w, h) * (0.28f + breathPhase * 0.14f)
            val innerR = minOf(w, h) * (0.18f + breathPhase * 0.10f)
            drawCircle(
                color = FocusTeal.copy(alpha = 0.08f + breathPhase * 0.09f),
                radius = outerR,
                center = breathCenter
            )
            drawCircle(
                color = FocusTeal.copy(alpha = 0.26f + breathPhase * 0.28f),
                radius = outerR,
                center = breathCenter,
                style = Stroke(width = 1.6f)
            )
            drawCircle(
                color = FocusTeal.copy(alpha = 0.18f + (1f - breathPhase) * 0.22f),
                radius = innerR,
                center = breathCenter,
                style = Stroke(width = 1.4f)
            )
        }

        drawRoundRect(
            color = FocusBorder,
            topLeft = Offset(figureCx - pedW * 0.5f, floorY - pedH),
            size = Size(pedW, pedH),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Collector accent LED strip / Streak pips on pedestal front
        val ledColor = when {
            burstProgress.value > 0.05f -> SunburstYellow
            streakDays >= 3 && !calmMode -> AmberGold
            else -> accent
        }
        if (streakDays > 0 && !calmMode) {
            val litPips = streakDays.coerceIn(1, 5)
            val pipCount = 5
            val pipGap = pedW * 0.14f
            val startX = figureCx - ((pipCount - 1) * pipGap) * 0.5f
            val pipY = floorY - pedH * 0.44f
            for (i in 0 until pipCount) {
                val lit = i < litPips
                drawCircle(
                    color = if (lit) ledColor else plateBorder.copy(alpha = 0.35f),
                    radius = if (lit) pedH * 0.18f else pedH * 0.13f,
                    center = Offset(startX + i * pipGap, pipY)
                )
            }
        } else {
            drawRoundRect(
                color = ledColor,
                topLeft = Offset(figureCx - pedW * 0.34f, floorY - pedH * 0.52f),
                size = Size(pedW * 0.68f, pedH * 0.22f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }

        // 3. Industrial Workbench Table (right)
        val benchLeft = w * 0.49f
        val benchRight = w * 0.94f
        val benchW = benchRight - benchLeft
        val benchSurfaceY = h * 0.64f
        val benchThick = h * 0.055f

        // Workbench legs
        drawLine(
            color = benchLeg,
            start = Offset(benchLeft + benchW * 0.12f, benchSurfaceY + benchThick),
            end = Offset(benchLeft + benchW * 0.12f, floorY),
            strokeWidth = w * 0.018f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = benchLeg,
            start = Offset(benchRight - benchW * 0.12f, benchSurfaceY + benchThick),
            end = Offset(benchRight - benchW * 0.12f, floorY),
            strokeWidth = w * 0.018f,
            cap = StrokeCap.Round
        )
        // Crossbar
        drawLine(
            color = plateBorder,
            start = Offset(benchLeft + benchW * 0.12f, floorY - h * 0.09f),
            end = Offset(benchRight - benchW * 0.12f, floorY - h * 0.09f),
            strokeWidth = w * 0.01f
        )
        // Tabletop
        drawRoundRect(
            color = benchTop,
            topLeft = Offset(benchLeft, benchSurfaceY),
            size = Size(benchW, benchThick),
            cornerRadius = CornerRadius(5f, 5f)
        )

        // 4. Draw the evolving MK Invention sitting on the workbench
        val benchCx = (benchLeft + benchRight) * 0.5f
        val toolContactPoint = drawWorkbenchInvention(
            tier = tier,
            visualStage = visualStage,
            benchCx = benchCx,
            benchTopY = benchSurfaceY,
            benchW = benchW,
            stageH = h,
            spinDeg = continuousSpin,
            pulse = craftCycle,
            calmMode = calmMode,
            cardBg = plateBg
        )

        // 5. Draw Articulated Action-Figure Byte with volume-preserving squash & stretch
        val jumpOffset = -actionJump.value * h * 0.10f
        val breathBob = (breathPhase - 0.5f) * h * 0.018f
        val feetY = floorY - pedH + jumpOffset
        val baseUnit = minOf(w * 0.34f, h * 0.72f)
        val unit = baseUnit * squashFactor.value
        val unitW = baseUnit / sqrt(squashFactor.value.coerceIn(0.75f, 1.30f))

        val hipY = feetY - unit * 0.24f
        val torsoTopY = hipY - unit * 0.28f + breathBob
        val headCy = torsoTopY - unit * 0.21f

        // Articulated Legs + Knee Rivets + Collector Boots
        val legSpread = unitW * 0.14f
        val leftHip = Offset(figureCx - legSpread, hipY)
        val rightHip = Offset(figureCx + legSpread, hipY)
        val kneeBend = if (actionJump.value > 0.2f) unitW * 0.035f else 0f
        val leftKnee = Offset(leftHip.x - kneeBend, (hipY + feetY) * 0.5f)
        val rightKnee = Offset(rightHip.x + kneeBend, (hipY + feetY) * 0.5f)
        val leftFoot = Offset(leftHip.x - unitW * 0.02f, feetY - unit * 0.055f)
        val rightFoot = Offset(rightHip.x + unitW * 0.02f, feetY - unit * 0.055f)

        val limbStroke = unitW * 0.105f
        drawLine(SuccessMintDark, leftHip, leftKnee, limbStroke, StrokeCap.Round)
        drawLine(SuccessMintDark, leftKnee, leftFoot, limbStroke, StrokeCap.Round)
        drawLine(SuccessMintDark, rightHip, rightKnee, limbStroke, StrokeCap.Round)
        drawLine(SuccessMintDark, rightKnee, rightFoot, limbStroke, StrokeCap.Round)

        // Action-figure visible knee ball-joints
        drawJointPin(leftKnee, unitW * 0.048f)
        drawJointPin(rightKnee, unitW * 0.048f)

        // Flat collectible boots
        drawRoundRect(
            color = FocusBorder,
            topLeft = Offset(leftFoot.x - unitW * 0.095f, feetY - unit * 0.07f),
            size = Size(unitW * 0.19f, unit * 0.07f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawRoundRect(
            color = FocusBorder,
            topLeft = Offset(rightFoot.x - unitW * 0.085f, feetY - unit * 0.07f),
            size = Size(unitW * 0.19f, unit * 0.07f),
            cornerRadius = CornerRadius(5f, 5f)
        )

        // Left stabilizing / waving arm (waves warmly in WAVE / CHEER pose!)
        val leftShoulder = Offset(figureCx - unitW * 0.21f, torsoTopY + unit * 0.08f)
        val isWaving = actionPose == ByteActionPose.WAVE || actionPose == ByteActionPose.CHEER || celebrationBoost || actionJump.value > 0.25f
        val waveOsc = if (actionPose == ByteActionPose.WAVE) (craftCycle - 0.5f) * unit * 0.14f else 0f
        val leftArmLift = if (isWaving) -unit * 0.22f + waveOsc else unit * 0.09f - breathPhase * unit * 0.03f
        val leftElbow = Offset(leftShoulder.x - unitW * 0.12f, leftShoulder.y + unit * 0.08f + leftArmLift * 0.35f)
        val leftHand = Offset(leftElbow.x - unitW * 0.05f + waveOsc * 0.45f, leftElbow.y + leftArmLift * 0.65f)
        drawLine(SuccessMintDark, leftShoulder, leftElbow, unitW * 0.115f, StrokeCap.Round)
        drawLine(SuccessMintDark, leftElbow, leftHand, unitW * 0.108f, StrokeCap.Round)
        drawLine(SuccessMint, leftShoulder, leftElbow, unitW * 0.092f, StrokeCap.Round)
        drawLine(SuccessMint, leftElbow, leftHand, unitW * 0.086f, StrokeCap.Round)
        drawJointPin(leftShoulder, unitW * 0.046f)
        drawJointPin(leftElbow, unitW * 0.038f)

        // Articulated Torso + crisp dark contour + rhythmic breathing chest expansion
        val breathScale = if (calmMode) 1f + (breathPhase - 0.5f) * 0.09f else 1f + (breathPhase - 0.5f) * 0.03f
        val torsoW = unitW * 0.42f * breathScale
        val torsoH = unit * 0.30f * (1f + (breathPhase - 0.5f) * (if (calmMode) 0.06f else 0.02f))
        drawRoundRect(
            color = SuccessMintDark,
            topLeft = Offset(figureCx - torsoW * 0.5f - 1.5f, torsoTopY - 1.5f),
            size = Size(torsoW + 3f, torsoH + 3f),
            cornerRadius = CornerRadius(unitW * 0.115f, unitW * 0.115f)
        )
        drawRoundRect(
            color = SuccessMint,
            topLeft = Offset(figureCx - torsoW * 0.5f, torsoTopY),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(unitW * 0.11f, unitW * 0.11f)
        )
        drawOval(
            color = SuccessMintSoft.copy(alpha = 0.78f),
            topLeft = Offset(figureCx - torsoW * 0.30f, torsoTopY + torsoH * 0.18f),
            size = Size(torsoW * 0.60f, torsoH * 0.64f)
        )
        drawLine(
            color = SuccessMintDark.copy(alpha = 0.5f),
            start = Offset(figureCx - torsoW * 0.44f, torsoTopY + torsoH * 0.72f),
            end = Offset(figureCx + torsoW * 0.44f, torsoTopY + torsoH * 0.72f),
            strokeWidth = unit * 0.02f
        )

        // Tier-upgraded Action-Figure Body Gear
        // MK-II+: Utility Tool Belt
        if (tier.tierIndex >= 1) {
            drawRoundRect(
                color = FocusBorder,
                topLeft = Offset(figureCx - torsoW * 0.52f, torsoTopY + torsoH * 0.68f),
                size = Size(torsoW * 1.04f, torsoH * 0.22f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = AmberGold,
                topLeft = Offset(figureCx - torsoW * 0.14f, torsoTopY + torsoH * 0.66f),
                size = Size(torsoW * 0.28f, torsoH * 0.26f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
        // MK-IV+: Cobalt Mechanical Chestplate
        if (tier.tierIndex >= 3) {
            drawRoundRect(
                color = CobaltPrimary,
                topLeft = Offset(figureCx - torsoW * 0.36f, torsoTopY + torsoH * 0.12f),
                size = Size(torsoW * 0.72f, torsoH * 0.44f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawCircle(
                color = if (calmMode) FocusTeal else CodeFunction,
                radius = unit * 0.036f,
                center = Offset(figureCx, torsoTopY + torsoH * 0.34f)
            )
        }
        // MK-V+: Dual Shoulder Armor Pads
        if (tier.tierIndex >= 4) {
            drawRoundRect(
                color = FocusBorder,
                topLeft = Offset(leftShoulder.x - unit * 0.075f, leftShoulder.y - unit * 0.065f),
                size = Size(unit * 0.14f, unit * 0.11f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawLine(
                color = EmeraldPrimary,
                start = Offset(leftShoulder.x - unit * 0.05f, leftShoulder.y - unit * 0.02f),
                end = Offset(leftShoulder.x + unit * 0.04f, leftShoulder.y - unit * 0.02f),
                strokeWidth = unit * 0.024f,
                cap = StrokeCap.Round
            )
        }

        // 6. Articulated Head with tilt + Layered Cel Shading + Glasses + Tier Headgear
        rotate(degrees = headTilt.value, pivot = Offset(figureCx, headCy)) {
            drawFigureHead(
                cx = figureCx,
                cy = headCy,
                unit = (unit + unitW) * 0.5f,
                mood = when {
                    calmMode -> ByteMood.CALM_ZEN
                    actionPose == ByteActionPose.CHEER -> ByteMood.PROUD
                    actionPose == ByteActionPose.SCAN -> ByteMood.THINKING
                    else -> mood
                },
                tier = tier,
                isBlinking = isBlinking
            )
        }

        // 7. Articulated Right Crafting Arm + Upgrading Tool reaching toward workbench!
        val rightShoulder = Offset(figureCx + unitW * 0.21f, torsoTopY + unit * 0.08f)
        val swingWave = if (calmMode) craftCycle * 0.25f else craftCycle
        val raisedPose = (actionJump.value > 0.25f || celebrationBoost || actionPose == ByteActionPose.CHEER)
        val targetHandX = when {
            raisedPose -> rightShoulder.x + unitW * 0.24f
            actionPose == ByteActionPose.SCAN -> rightShoulder.x + unitW * 0.28f
            else -> rightShoulder.x + unitW * 0.30f + swingWave * unitW * 0.08f
        }
        val targetHandY = when {
            raisedPose -> rightShoulder.y - unit * 0.24f
            actionPose == ByteActionPose.SCAN -> rightShoulder.y - unit * 0.08f
            else -> rightShoulder.y + unit * 0.08f - swingWave * unit * 0.13f
        }
        val rightElbow = Offset(
            (rightShoulder.x + targetHandX) * 0.5f - unitW * 0.02f,
            (rightShoulder.y + targetHandY) * 0.5f + unit * 0.09f
        )
        val rightHand = Offset(targetHandX, targetHandY)

        drawLine(SuccessMintDark, rightShoulder, rightElbow, unitW * 0.115f, StrokeCap.Round)
        drawLine(SuccessMintDark, rightElbow, rightHand, unitW * 0.108f, StrokeCap.Round)
        drawLine(SuccessMint, rightShoulder, rightElbow, unitW * 0.092f, StrokeCap.Round)
        drawLine(SuccessMint, rightElbow, rightHand, unitW * 0.086f, StrokeCap.Round)
        drawJointPin(rightShoulder, unitW * 0.048f)
        drawJointPin(rightElbow, unitW * 0.040f)

        // MK-V+ Right shoulder armor pad
        if (tier.tierIndex >= 4) {
            drawRoundRect(
                color = FocusBorder,
                topLeft = Offset(rightShoulder.x - unit * 0.065f, rightShoulder.y - unit * 0.065f),
                size = Size(unit * 0.14f, unit * 0.11f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawLine(
                color = EmeraldPrimary,
                start = Offset(rightShoulder.x - unit * 0.04f, rightShoulder.y - unit * 0.02f),
                end = Offset(rightShoulder.x + unit * 0.05f, rightShoulder.y - unit * 0.02f),
                strokeWidth = unit * 0.024f,
                cap = StrokeCap.Round
            )
        }

        // Draw upgrading handheld tool in right hand
        val toolTip = drawTierTool(
            hand = rightHand,
            tier = tier,
            unit = unit,
            swingWave = swingWave,
            raisedPose = raisedPose,
            targetPoint = toolContactPoint
        )

        // 8. Crisp geometric craft sparks right when tool taps invention (non-calm mode)
        if (!calmMode && !raisedPose && swingWave < 0.18f) {
            val sparkAlpha = (1f - swingWave / 0.18f).coerceIn(0f, 1f)
            val sparkOrigin = Offset(
                (toolTip.x + toolContactPoint.x) * 0.5f,
                (toolTip.y + toolContactPoint.y) * 0.5f
            )
            val sparkColor = when {
                tier.tierIndex >= 5 -> FocusTeal
                tier.tierIndex >= 3 -> SunburstYellow
                else -> EmeraldPrimary
            }
            val angles = listOf(-120.0, -55.0, 20.0)
            angles.forEach { deg ->
                val rad = deg * PI / 180.0
                val inner = unit * 0.03f
                val outer = unit * (0.08f + (1f - sparkAlpha) * 0.05f)
                drawLine(
                    color = sparkColor.copy(alpha = sparkAlpha),
                    start = Offset(
                        sparkOrigin.x + (cos(rad) * inner).toFloat(),
                        sparkOrigin.y + (sin(rad) * inner).toFloat()
                    ),
                    end = Offset(
                        sparkOrigin.x + (cos(rad) * outer).toFloat(),
                        sparkOrigin.y + (sin(rad) * outer).toFloat()
                    ),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )
            }
        }

        // 9. Action-tap reaction burst around Byte's head & workbench + Streak/Sleepy ambient emotes
        if (!calmMode && (streakDays >= 3 || mood == ByteMood.HYPED || mood == ByteMood.PROUD)) {
            val emberY = headCy - unit * 0.36f - breathPhase * unit * 0.09f
            val emberX = figureCx - unitW * 0.28f
            val emberR = unit * 0.042f
            val diamond = Path().apply {
                moveTo(emberX, emberY - emberR)
                lineTo(emberX + emberR * 0.72f, emberY)
                lineTo(emberX, emberY + emberR)
                lineTo(emberX - emberR * 0.72f, emberY)
                close()
            }
            drawPath(diamond, color = AmberGold.copy(alpha = 0.62f + breathPhase * 0.32f))
        } else if (mood == ByteMood.SLEEPY && !calmMode) {
            // Subtle floating rest pulse dots drifting upward in sleepy/late-night mode
            val drift = breathPhase * unit * 0.14f
            drawCircle(
                color = CobaltPrimary.copy(alpha = 0.55f - breathPhase * 0.3f),
                radius = unit * 0.025f,
                center = Offset(figureCx - unitW * 0.24f, headCy - unit * 0.30f - drift)
            )
            drawCircle(
                color = CobaltPrimary.copy(alpha = 0.38f - breathPhase * 0.2f),
                radius = unit * 0.018f,
                center = Offset(figureCx - unitW * 0.30f, headCy - unit * 0.38f - drift * 1.2f)
            )
        }

        if (burstProgress.value > 0.02f && burstProgress.value < 0.98f) {
            val p = burstProgress.value
            val alpha = (1f - p).coerceIn(0f, 1f)
            // Reaction shockwave & spark ticks directly around Byte on tap
            val headBurstCenter = Offset(figureCx, headCy - unit * 0.08f)
            drawCircle(
                color = accent.copy(alpha = alpha * 0.55f),
                radius = unit * (0.28f + p * 0.26f),
                center = headBurstCenter,
                style = Stroke(width = 2.2f)
            )
            val burstCenter = Offset(benchCx, benchSurfaceY - h * 0.18f)
            val r1 = unit * (0.12f + p * 0.24f)
            val r2 = unit * (0.20f + p * 0.30f)
            for (i in 0 until 6) {
                val rad = (i * 60.0) * PI / 180.0
                drawLine(
                    color = accent.copy(alpha = alpha),
                    start = Offset(burstCenter.x + (cos(rad) * r1).toFloat(), burstCenter.y + (sin(rad) * r1).toFloat()),
                    end = Offset(burstCenter.x + (cos(rad) * r2).toFloat(), burstCenter.y + (sin(rad) * r2).toFloat()),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawJointPin(center: Offset, radius: Float) {
    drawCircle(color = FocusBorder, radius = radius, center = center)
    drawCircle(color = PureWhite.copy(alpha = 0.7f), radius = radius * 0.42f, center = center)
}

private fun DrawScope.drawFigureHead(
    cx: Float,
    cy: Float,
    unit: Float,
    mood: ByteMood,
    tier: ByteCraftTier,
    isBlinking: Boolean
) {
    val headW = unit * 0.56f
    val headH = unit * 0.40f
    val leftEye = Offset(cx - unit * 0.135f, cy - unit * 0.105f)
    val rightEye = Offset(cx + unit * 0.135f, cy - unit * 0.105f)
    val bumpR = unit * 0.135f
    val eyeR = unit * 0.092f
    val glassR = unit * 0.118f
    val strokeW = unit * 0.032f

    // Crisp dark contour + frog eye bumps + head
    drawCircle(color = SuccessMintDark, radius = bumpR + strokeW * 0.45f, center = leftEye)
    drawCircle(color = SuccessMintDark, radius = bumpR + strokeW * 0.45f, center = rightEye)
    drawRoundRect(
        color = SuccessMintDark,
        topLeft = Offset(cx - headW * 0.5f - strokeW * 0.45f, cy - headH * 0.44f - strokeW * 0.45f),
        size = Size(headW + strokeW * 0.9f, headH + strokeW * 0.9f),
        cornerRadius = CornerRadius(headW * 0.44f, headW * 0.44f)
    )
    drawCircle(color = SuccessMint, radius = bumpR, center = leftEye)
    drawCircle(color = SuccessMint, radius = bumpR, center = rightEye)
    drawRoundRect(
        color = SuccessMint,
        topLeft = Offset(cx - headW * 0.5f, cy - headH * 0.44f),
        size = Size(headW, headH),
        cornerRadius = CornerRadius(headW * 0.44f, headW * 0.44f)
    )
    // Cel-shaded top highlight crescents on eye crowns
    drawOval(
        color = PureWhite.copy(alpha = 0.25f),
        topLeft = Offset(leftEye.x - bumpR * 0.5f, leftEye.y - bumpR * 0.8f),
        size = Size(bumpR * 0.85f, bumpR * 0.36f)
    )
    drawOval(
        color = PureWhite.copy(alpha = 0.25f),
        topLeft = Offset(rightEye.x - bumpR * 0.5f, rightEye.y - bumpR * 0.8f),
        size = Size(bumpR * 0.85f, bumpR * 0.36f)
    )
    // Soft lighter cheek muzzle
    drawOval(
        color = SuccessMintSoft.copy(alpha = 0.72f),
        topLeft = Offset(cx - headW * 0.28f, cy + headH * 0.02f),
        size = Size(headW * 0.56f, headH * 0.44f)
    )

    // MK-III+ Signal-Orange Visor Headband
    if (tier.tierIndex >= 2 || mood == ByteMood.DETERMINED) {
        val bandY = cy - headH * 0.50f
        drawRoundRect(
            color = EmeraldPrimary,
            topLeft = Offset(cx - headW * 0.48f, bandY),
            size = Size(headW * 0.96f, unit * 0.075f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        val tail = Path().apply {
            moveTo(cx - headW * 0.46f, bandY + unit * 0.03f)
            lineTo(cx - headW * 0.68f, bandY - unit * 0.02f)
            lineTo(cx - headW * 0.62f, bandY + unit * 0.08f)
            close()
        }
        drawPath(tail, color = EmeraldPrimary)
    }

    // MK-VI Collector Gold Crest
    if (tier.tierIndex >= 5 || mood == ByteMood.PROUD) {
        val crownY = cy - headH * 0.58f
        val crown = Path().apply {
            moveTo(cx - unit * 0.10f, crownY + unit * 0.05f)
            lineTo(cx - unit * 0.08f, crownY - unit * 0.04f)
            lineTo(cx - unit * 0.02f, crownY + unit * 0.01f)
            lineTo(cx, crownY - unit * 0.07f)
            lineTo(cx + unit * 0.02f, crownY + unit * 0.01f)
            lineTo(cx + unit * 0.08f, crownY - unit * 0.04f)
            lineTo(cx + unit * 0.10f, crownY + unit * 0.05f)
            close()
        }
        drawPath(crown, color = SunburstYellow)
    }

    // Eyes
    when {
        isBlinking || mood == ByteMood.CALM_ZEN -> {
            drawLine(
                color = InkPrimary,
                start = Offset(leftEye.x - eyeR * 0.65f, leftEye.y),
                end = Offset(leftEye.x + eyeR * 0.65f, leftEye.y),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = InkPrimary,
                start = Offset(rightEye.x - eyeR * 0.65f, rightEye.y),
                end = Offset(rightEye.x + eyeR * 0.65f, rightEye.y),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }

        mood == ByteMood.PROUD -> {
            listOf(leftEye, rightEye).forEach { c ->
                val arc = Path().apply {
                    val r = eyeR * 0.72f
                    moveTo(c.x - r, c.y + r * 0.1f)
                    quadraticTo(c.x, c.y - r * 1.1f, c.x + r, c.y + r * 0.1f)
                }
                drawPath(arc, color = InkPrimary, style = Stroke(width = strokeW, cap = StrokeCap.Round))
            }
        }

        else -> {
            drawCircle(PureWhite, eyeR, leftEye)
            drawCircle(PureWhite, eyeR, rightEye)
            val lookX = eyeR * 0.22f // looking gently right toward the workbench!
            val pupilR = eyeR * 0.54f
            drawCircle(InkPrimary, pupilR, Offset(leftEye.x + lookX, leftEye.y))
            drawCircle(InkPrimary, pupilR, Offset(rightEye.x + lookX, rightEye.y))
            drawCircle(PureWhite, pupilR * 0.34f, Offset(leftEye.x + lookX - pupilR * 0.25f, leftEye.y - pupilR * 0.28f))
            drawCircle(PureWhite, pupilR * 0.34f, Offset(rightEye.x + lookX - pupilR * 0.25f, rightEye.y - pupilR * 0.28f))
        }
    }

    // Glossy diagonal glasses lens glare + round dark-rimmed frames
    drawLine(
        color = PureWhite.copy(alpha = 0.35f),
        start = Offset(leftEye.x - glassR * 0.52f, leftEye.y - glassR * 0.32f),
        end = Offset(leftEye.x - glassR * 0.14f, leftEye.y - glassR * 0.68f),
        strokeWidth = strokeW * 0.45f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = PureWhite.copy(alpha = 0.35f),
        start = Offset(rightEye.x - glassR * 0.52f, rightEye.y - glassR * 0.32f),
        end = Offset(rightEye.x - glassR * 0.14f, rightEye.y - glassR * 0.68f),
        strokeWidth = strokeW * 0.45f,
        cap = StrokeCap.Round
    )
    drawCircle(FocusBorder, glassR, leftEye, style = Stroke(width = strokeW))
    drawCircle(FocusBorder, glassR, rightEye, style = Stroke(width = strokeW))
    drawLine(
        color = FocusBorder,
        start = Offset(leftEye.x + glassR, leftEye.y),
        end = Offset(rightEye.x - glassR, rightEye.y),
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )

    // Cheeks + mouth/tongue expression
    drawOval(
        color = CoralError.copy(alpha = 0.25f),
        topLeft = Offset(cx - unit * 0.22f, cy + unit * 0.03f),
        size = Size(unit * 0.08f, unit * 0.045f)
    )
    drawOval(
        color = CoralError.copy(alpha = 0.25f),
        topLeft = Offset(cx + unit * 0.14f, cy + unit * 0.03f),
        size = Size(unit * 0.08f, unit * 0.045f)
    )

    val mouthY = cy + unit * 0.07f
    val mouthW = unit * 0.115f
    if (mood == ByteMood.PROUD || mood == ByteMood.HYPED) {
        val cheerMouth = Path().apply {
            moveTo(cx - mouthW, mouthY - unit * 0.01f)
            quadraticTo(cx, mouthY + unit * 0.11f, cx + mouthW, mouthY - unit * 0.01f)
            close()
        }
        drawPath(cheerMouth, color = InkPrimary)
        drawOval(
            color = CoralError.copy(alpha = 0.85f),
            topLeft = Offset(cx - mouthW * 0.45f, mouthY + unit * 0.025f),
            size = Size(mouthW * 0.90f, unit * 0.035f)
        )
    } else {
        val smile = Path().apply {
            moveTo(cx - mouthW, mouthY)
            quadraticTo(cx, mouthY + unit * 0.075f, cx + mouthW, mouthY)
        }
        drawPath(smile, color = InkPrimary, style = Stroke(width = strokeW * 0.85f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawTierTool(
    hand: Offset,
    tier: ByteCraftTier,
    unit: Float,
    swingWave: Float,
    raisedPose: Boolean,
    targetPoint: Offset
): Offset {
    val angle = if (raisedPose) -0.9f else 0.25f - swingWave * 0.55f
    val len = unit * 0.28f
    val tip = Offset(
        hand.x + (cos(angle.toDouble()) * len).toFloat(),
        hand.y + (sin(angle.toDouble()) * len).toFloat()
    )

    when (tier) {
        ByteCraftTier.MK1_BREADBOARD -> {
            // Silver pocket wrench
            drawLine(FocusBorder, hand, tip, unit * 0.045f, StrokeCap.Round)
            drawCircle(FocusBorder, unit * 0.052f, tip, style = Stroke(width = unit * 0.025f))
        }

        ByteCraftTier.MK2_LOGIC_GATE -> {
            // Soldering iron with heated amber tip
            val mid = Offset((hand.x + tip.x) * 0.52f, (hand.y + tip.y) * 0.52f)
            drawLine(EmeraldPrimary, hand, mid, unit * 0.055f, StrokeCap.Round)
            drawLine(BorderShadow, mid, tip, unit * 0.028f, StrokeCap.Round)
            drawCircle(AmberGold, unit * 0.03f, tip)
        }

        ByteCraftTier.MK3_SERVO_SWITCH -> {
            // Precision calipers
            drawLine(EmeraldPrimary, hand, tip, unit * 0.045f, StrokeCap.Round)
            drawLine(FocusBorder, tip, Offset(tip.x + unit * 0.04f, tip.y + unit * 0.06f), unit * 0.026f, StrokeCap.Round)
            drawLine(FocusBorder, tip, Offset(tip.x - unit * 0.04f, tip.y + unit * 0.06f), unit * 0.026f, StrokeCap.Round)
        }

        ByteCraftTier.MK4_OSCILLOSCOPE -> {
            // Cobalt oscilloscope probe
            drawLine(CobaltPrimary, hand, tip, unit * 0.048f, StrokeCap.Round)
            drawCircle(CodeFunction, unit * 0.032f, tip)
        }

        ByteCraftTier.MK5_MICRO_BOT -> {
            // Arc welder
            val mid = Offset((hand.x + tip.x) * 0.55f, (hand.y + tip.y) * 0.55f)
            drawLine(FocusBorder, hand, mid, unit * 0.06f, StrokeCap.Round)
            drawLine(SunburstYellow, mid, tip, unit * 0.03f, StrokeCap.Round)
        }

        ByteCraftTier.MK6_COMPILER_CORE -> {
            // Precision calibration laser emitter
            drawLine(SunburstYellow, hand, tip, unit * 0.052f, StrokeCap.Round)
            if (!raisedPose) {
                drawLine(
                    color = FocusTeal.copy(alpha = 0.55f),
                    start = tip,
                    end = targetPoint,
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
    return tip
}

private fun DrawScope.drawWorkbenchInvention(
    tier: ByteCraftTier,
    visualStage: Int,
    benchCx: Float,
    benchTopY: Float,
    benchW: Float,
    stageH: Float,
    spinDeg: Float,
    pulse: Float,
    calmMode: Boolean,
    cardBg: Color
): Offset {
    val invW = benchW * 0.78f
    val invH = stageH * 0.42f
    val left = benchCx - invW * 0.5f

    when (tier) {
        ByteCraftTier.MK1_BREADBOARD -> {
            val boardH = invH * 0.46f
            val top = benchTopY - boardH
            drawRoundRect(
                color = cardBg,
                topLeft = Offset(left, top),
                size = Size(invW, boardH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = FocusBorder,
                topLeft = Offset(left, top),
                size = Size(invW, boardH),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2f)
            )
            // Pin grid dots
            for (r in 0..1) {
                for (c in 0..4) {
                    drawCircle(
                        color = BorderShadow,
                        radius = 2.5f,
                        center = Offset(left + invW * (0.14f + c * 0.18f), top + boardH * (0.34f + r * 0.34f))
                    )
                }
            }
            // Stage 2+: jumper wires
            if (visualStage >= 2) {
                drawLine(
                    color = CobaltPrimary,
                    start = Offset(left + invW * 0.16f, top + boardH * 0.34f),
                    end = Offset(left + invW * 0.50f, top - boardH * 0.26f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = CobaltPrimary,
                    start = Offset(left + invW * 0.50f, top - boardH * 0.26f),
                    end = Offset(left + invW * 0.68f, top + boardH * 0.34f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
            // Stage 3+: blinking LEDs
            val ledOn = calmMode || pulse > 0.45f
            drawCircle(
                color = if (ledOn) SuccessMint else SuccessMintDark,
                radius = invW * 0.065f,
                center = Offset(left + invW * 0.32f, top - invW * 0.05f)
            )
            if (visualStage >= 3) {
                drawCircle(
                    color = if (!ledOn) EmeraldPrimary else AmberGold,
                    radius = invW * 0.065f,
                    center = Offset(left + invW * 0.78f, top - invW * 0.05f)
                )
            }
            return Offset(benchCx, top)
        }

        ByteCraftTier.MK2_LOGIC_GATE -> {
            val boardH = invH * 0.56f
            val top = benchTopY - boardH
            drawRoundRect(
                color = SuccessMintDark,
                topLeft = Offset(left, top),
                size = Size(invW, boardH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Copper PCB traces
            drawLine(AmberGold, Offset(left + invW * 0.1f, top + boardH * 0.5f), Offset(left + invW * 0.9f, top + boardH * 0.5f), 2.5f)
            drawLine(AmberGold, Offset(benchCx, top + boardH * 0.16f), Offset(benchCx, top + boardH * 0.84f), 2.5f)
            // Dual logic IC chip
            drawRoundRect(
                color = InkPrimary,
                topLeft = Offset(benchCx - invW * 0.22f, top + boardH * 0.22f),
                size = Size(invW * 0.44f, boardH * 0.56f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Pulsing logic gate output LED
            drawCircle(
                color = if (pulse > 0.4f || calmMode) CodeFunction else FocusBorder,
                radius = invW * 0.055f,
                center = Offset(left + invW * 0.84f, top + boardH * 0.26f)
            )
            if (visualStage >= 3) {
                drawCircle(
                    color = EmeraldPrimary,
                    radius = invW * 0.05f,
                    center = Offset(left + invW * 0.16f, top + boardH * 0.26f)
                )
            }
            return Offset(benchCx, top + boardH * 0.3f)
        }

        ByteCraftTier.MK3_SERVO_SWITCH -> {
            val baseH = invH * 0.42f
            val baseTop = benchTopY - baseH
            // Mechanical deck base
            drawRoundRect(
                color = FocusBorder,
                topLeft = Offset(left, baseTop),
                size = Size(invW, baseH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Pressing Signal-Orange keycap on left
            val pressDrop = if (calmMode) 0f else pulse * 6f
            drawRoundRect(
                color = EmeraldPrimary,
                topLeft = Offset(left + invW * 0.10f, baseTop - baseH * 0.42f + pressDrop),
                size = Size(invW * 0.36f, baseH * 0.48f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            // Rotating brass servo gear on right
            val gearCenter = Offset(left + invW * 0.74f, baseTop - baseH * 0.22f)
            val gearR = invW * 0.18f
            rotate(degrees = spinDeg, pivot = gearCenter) {
                for (i in 0 until 6) {
                    val deg = i * 60f
                    rotate(degrees = deg, pivot = gearCenter) {
                        drawRoundRect(
                            color = AmberGold,
                            topLeft = Offset(gearCenter.x - gearR * 0.22f, gearCenter.y - gearR * 1.25f),
                            size = Size(gearR * 0.44f, gearR * 2.5f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
            }
            drawCircle(color = AmberGold, radius = gearR, center = gearCenter)
            drawCircle(color = FocusBorder, radius = gearR * 0.42f, center = gearCenter)
            return gearCenter
        }

        ByteCraftTier.MK4_OSCILLOSCOPE -> {
            val boxH = invH * 0.84f
            val top = benchTopY - boxH
            drawRoundRect(
                color = FocusBorder,
                topLeft = Offset(left, top),
                size = Size(invW, boxH),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // CRT Phosphor Screen
            val scrLeft = left + invW * 0.09f
            val scrTop = top + boxH * 0.13f
            val scrW = invW * 0.62f
            val scrH = boxH * 0.72f
            drawRoundRect(
                color = CodeBg,
                topLeft = Offset(scrLeft, scrTop),
                size = Size(scrW, scrH),
                cornerRadius = CornerRadius(5f, 5f)
            )
            // Live scrolling sine wave inside CRT
            val wavePath = Path()
            val phaseShift = spinDeg * (PI / 180.0)
            val steps = 18
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val wx = scrLeft + scrW * (0.08f + 0.84f * t)
                val wy = scrTop + scrH * 0.5f + (sin(t * 2.0 * PI * 1.5 + phaseShift) * scrH * 0.28).toFloat()
                if (i == 0) wavePath.moveTo(wx, wy) else wavePath.lineTo(wx, wy)
            }
            drawPath(wavePath, color = CodeFunction, style = Stroke(width = 2.6f, cap = StrokeCap.Round))

            // Side rotary dials
            val dialX = left + invW * 0.84f
            drawCircle(CobaltPrimary, invW * 0.075f, Offset(dialX, top + boxH * 0.34f))
            drawCircle(EmeraldPrimary, invW * 0.065f, Offset(dialX, top + boxH * 0.66f))
            return Offset(scrLeft + scrW * 0.5f, scrTop + scrH * 0.35f)
        }

        ByteCraftTier.MK5_MICRO_BOT -> {
            val botHop = if (calmMode) 0f else -pulse * stageH * 0.055f
            val botBaseY = benchTopY + botHop
            val bodyW = invW * 0.56f
            val bodyH = invH * 0.54f
            val bodyTop = botBaseY - bodyH - invH * 0.16f

            // Tiny servo legs
            drawLine(FocusBorder, Offset(benchCx - bodyW * 0.25f, bodyTop + bodyH), Offset(benchCx - bodyW * 0.25f, botBaseY), 4f, StrokeCap.Round)
            drawLine(FocusBorder, Offset(benchCx + bodyW * 0.25f, bodyTop + bodyH), Offset(benchCx + bodyW * 0.25f, botBaseY), 4f, StrokeCap.Round)

            // Antenna
            drawLine(FocusBorder, Offset(benchCx, bodyTop), Offset(benchCx, bodyTop - invH * 0.18f), 3f, StrokeCap.Round)
            drawCircle(if (pulse > 0.5f) EmeraldPrimary else FocusTeal, 4.5f, Offset(benchCx, bodyTop - invH * 0.20f))

            // Chassis
            drawRoundRect(
                color = CobaltPrimary,
                topLeft = Offset(benchCx - bodyW * 0.5f, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // Glowing visor screen
            drawRoundRect(
                color = CodeBg,
                topLeft = Offset(benchCx - bodyW * 0.38f, bodyTop + bodyH * 0.18f),
                size = Size(bodyW * 0.76f, bodyH * 0.42f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Twin cyan robot eyes
            drawCircle(FocusTeal, 3.6f, Offset(benchCx - bodyW * 0.16f, bodyTop + bodyH * 0.39f))
            drawCircle(FocusTeal, 3.6f, Offset(benchCx + bodyW * 0.16f, bodyTop + bodyH * 0.39f))

            // Waving mini robot arm
            val waveY = bodyTop + bodyH * 0.28f - pulse * 8f
            drawLine(
                color = AmberGold,
                start = Offset(benchCx + bodyW * 0.5f, bodyTop + bodyH * 0.46f),
                end = Offset(benchCx + bodyW * 0.72f, waveY),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
            return Offset(benchCx, bodyTop + bodyH * 0.4f)
        }

        ByteCraftTier.MK6_COMPILER_CORE -> {
            val baseH = invH * 0.18f
            // Magnetic pedestal base
            drawRoundRect(
                color = FocusBorder,
                topLeft = Offset(benchCx - invW * 0.34f, benchTopY - baseH),
                size = Size(invW * 0.68f, baseH),
                cornerRadius = CornerRadius(5f, 5f)
            )
            val hoverY = benchTopY - invH * 0.62f - pulse * stageH * 0.04f
            val coreCenter = Offset(benchCx, hoverY)
            val outerR = invW * 0.34f

            // Counter-rotating concentric orbital rings
            rotate(degrees = spinDeg, pivot = coreCenter) {
                drawOval(
                    color = FocusTeal,
                    topLeft = Offset(coreCenter.x - outerR, coreCenter.y - outerR * 0.46f),
                    size = Size(outerR * 2f, outerR * 0.92f),
                    style = Stroke(width = 2.6f)
                )
            }
            rotate(degrees = -spinDeg * 0.85f + 60f, pivot = coreCenter) {
                drawOval(
                    color = SunburstYellow,
                    topLeft = Offset(coreCenter.x - outerR * 0.88f, coreCenter.y - outerR * 0.40f),
                    size = Size(outerR * 1.76f, outerR * 0.80f),
                    style = Stroke(width = 2.4f)
                )
            }

            // Inner diamond compiler core
            val coreR = outerR * 0.40f
            val diamond = Path().apply {
                moveTo(coreCenter.x, coreCenter.y - coreR)
                lineTo(coreCenter.x + coreR, coreCenter.y)
                lineTo(coreCenter.x, coreCenter.y + coreR)
                lineTo(coreCenter.x - coreR, coreCenter.y)
                close()
            }
            drawPath(diamond, color = EmeraldPrimary)
            drawCircle(color = PureWhite, radius = coreR * 0.32f, center = coreCenter)
            return coreCenter
        }
    }
}
