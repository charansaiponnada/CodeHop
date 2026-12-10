package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.ArcadeSoundEngine
import com.example.audio.SoundCue
import com.example.domain.PrinciplePillar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderShadow
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeBorder
import com.example.ui.theme.CodeComment
import com.example.ui.theme.CodeFunction
import com.example.ui.theme.CodeKeyword
import com.example.ui.theme.CodeLineNumber
import com.example.ui.theme.CodeString
import com.example.ui.theme.CodeText
import com.example.ui.theme.CodeTextStyle
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SunburstYellow
import com.example.ui.theme.VioletPrimary

/**
 * Machined mechanical keycap button with crisp 2.5dp press travel
 * and spring return physics.
 */
@Composable
fun Tactile3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = EmeraldPrimary,
    shadowColor: Color = EmeraldShadow,
    contentColor: Color = PureWhite,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = 50.dp,
    lipDepth: Dp = 2.5.dp,
    testTag: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipDepth else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "tactile_press_offset"
    )

    val effectiveBg = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant
    val effectiveShadow = if (enabled) shadowColor else MaterialTheme.colorScheme.outline
    val effectiveContent = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .height(height + lipDepth)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    ArcadeSoundEngine.play(SoundCue.TAP)
                    onClick()
                }
            )
    ) {
        // Bottom 3D lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(effectiveShadow)
        )
        // Top pressable cap
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .background(effectiveBg),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = effectiveContent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = effectiveContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TactileOptionCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.secondary,
    shadowColor: Color = MaterialTheme.colorScheme.outlineVariant,
    surfaceColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    enabled: Boolean = true,
    testTag: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val lip = 2.dp
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lip else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "option_card_offset"
    )
    val shape = RoundedCornerShape(10.dp)
    val resolvedBorder = if (selected) accentColor else borderColor
    val resolvedShadow = if (selected) accentColor else shadowColor
    // Composite selected tint onto surfaceColor so the bottom keycap lip never bleeds through
    val resolvedBg = if (selected) {
        accentColor.copy(alpha = 0.11f).compositeOver(surfaceColor)
    } else {
        surfaceColor
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lip)
                .clip(shape)
                .background(resolvedShadow)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lip)
                .offset(y = pressOffset)
                .clip(shape)
                .background(resolvedBg)
                .border(BorderStroke(if (selected) 1.5.dp else 1.dp, resolvedBorder), shape)
                .heightIn(min = 50.dp)
                .padding(contentPadding)
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                content()
            }
        }
    }
}

enum class PathNodeState {
    LOCKED,
    ACTIVE,
    COMPLETED
}

@Composable
fun TactilePathNode(
    title: String,
    nodeState: PathNodeState,
    crownLevel: Int,
    accentColor: Color,
    shadowColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val lip = 6.dp
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && nodeState != PathNodeState.LOCKED) lip else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "path_node_offset"
    )

    val bg = when (nodeState) {
        PathNodeState.LOCKED -> SoftBorder
        PathNodeState.ACTIVE -> accentColor
        PathNodeState.COMPLETED -> if (crownLevel >= 3) SunburstYellow else accentColor
    }
    val sh = when (nodeState) {
        PathNodeState.LOCKED -> BorderShadow
        PathNodeState.ACTIVE -> shadowColor
        PathNodeState.COMPLETED -> if (crownLevel >= 3) AmberGold else shadowColor
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        if (nodeState == PathNodeState.ACTIVE) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, accentColor),
                shadowElevation = 3.dp,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(
                    text = "START",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(width = 76.dp, height = 74.dp)
                .let { if (testTag != null) it.testTag(testTag) else it }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = nodeState != PathNodeState.LOCKED,
                    role = Role.Button,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            // Outer active ring
            if (nodeState == PathNodeState.ACTIVE) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .border(3.dp, accentColor.copy(alpha = 0.35f), CircleShape)
                )
            }
            // Shadow lip
            Box(
                modifier = Modifier
                    .padding(top = lip)
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(sh)
            )
            // Pressable cap
            Box(
                modifier = Modifier
                    .offset(y = pressOffset)
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                val icon = when (nodeState) {
                    PathNodeState.LOCKED -> Icons.Default.Lock
                    PathNodeState.ACTIVE -> Icons.Default.PlayArrow
                    PathNodeState.COMPLETED -> if (crownLevel >= 2) Icons.Default.Star else Icons.Default.Check
                }
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (nodeState == PathNodeState.LOCKED) InkMuted else PureWhite,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = if (nodeState == PathNodeState.LOCKED) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onBackground
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (crownLevel > 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) { idx ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (idx < crownLevel) SunburstYellow else SoftBorder,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PrinciplePillarChip(
    pillar: PrinciplePillar,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false
) {
    val tint = when (pillar) {
        PrinciplePillar.AI_CODE_AUDIT -> CoralError
        PrinciplePillar.MEMORY_LAYOUT -> VioletPrimary
        PrinciplePillar.TIME_SPACE -> AmberGold
        PrinciplePillar.CONCURRENCY -> FocusTeal
        else -> MaterialTheme.colorScheme.secondary
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = tint.copy(alpha = if (darkSurface) 0.18f else 0.10f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.4f))
    ) {
        Text(
            text = pillar.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = if (darkSurface) tint.copy(alpha = 0.95f) else tint,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun CodeSurfaceCard(
    code: String,
    modifier: Modifier = Modifier,
    showLineNumbers: Boolean = true
) {
    val lines = remember(code) { code.lines() }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CodeBg,
        border = BorderStroke(1.dp, CodeBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            lines.forEachIndexed { idx, line ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(vertical = 1.dp)
                ) {
                    if (showLineNumbers) {
                        Text(
                            text = "${idx + 1}",
                            style = CodeTextStyle.copy(fontSize = 12.sp),
                            color = CodeLineNumber,
                            modifier = Modifier.width(24.dp)
                        )
                    }
                    Text(
                        text = highlightCodeLine(line),
                        style = CodeTextStyle,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private val codeKeywords = setOf(
    "fun", "val", "var", "if", "else", "for", "while", "return", "in", "def", "class",
    "struct", "int", "int32", "const", "auto", "func", "chan", "make", "defer",
    "async", "await", "function", "type", "let", "guard", "try", "catch", "suspend",
    "private", "volatile", "boolean", "true", "false", "null", "None", "unknown", "any"
)

fun highlightCodeLine(line: String) = buildAnnotatedString {
    val commentIdx = listOf(line.indexOf("//"), line.indexOf("#"))
        .filter { it >= 0 }
        .minOrNull()
    val codePart = if (commentIdx != null) line.substring(0, commentIdx) else line
    val commentPart = if (commentIdx != null) line.substring(commentIdx) else ""

    val tokenRegex = Regex("""("[^"]*"|'[^']*'|[A-Za-z_][A-Za-z0-9_]*|\d+|[^A-Za-z0-9_"']+)""")
    tokenRegex.findAll(codePart).forEach { match ->
        val token = match.value
        val color = when {
            token.startsWith("\"") || token.startsWith("'") -> CodeString
            token in codeKeywords -> CodeKeyword
            token.all { it.isDigit() } -> AmberGold
            codePart.indexOf("$token(") >= 0 -> CodeFunction
            else -> CodeText
        }
        withStyle(SpanStyle(color = color, fontWeight = if (token in codeKeywords) FontWeight.Bold else FontWeight.Medium)) {
            append(token)
        }
    }
    if (commentPart.isNotEmpty()) {
        withStyle(SpanStyle(color = CodeComment)) {
            append(commentPart)
        }
    }
}
