package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.ArcadeSoundEngine
import com.example.audio.SoundCue
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOptionCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CloudMuted
import com.example.ui.theme.CloudText
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeBorder
import com.example.ui.theme.CodeTextStyle
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SuccessMintShadow
import com.example.ui.theme.VioletPrimary
import kotlin.math.ln
import kotlin.math.pow

private enum class BigOCurve(
    val label: String,
    val example: String,
    val color: Color
) {
    O_1("O(1)", "Array index / Hash lookup", SuccessMint),
    O_LOG_N("O(log n)", "Binary search halving", FocusTeal),
    O_N("O(n)", "Single pass / Sliding window", EmeraldPrimary),
    O_N_LOG_N("O(n log n)", "Merge sort / TimSort", AmberGold),
    O_N2("O(n²)", "Nested loop / Bubble sort", CobaltPrimary),
    O_2_N("O(2^n)", "Unmemoized recursion", CoralError);

    fun ops(n: Int): Double {
        val x = n.coerceAtLeast(1).toDouble()
        return when (this) {
            O_1 -> 1.0
            O_LOG_N -> (ln(x) / ln(2.0)).coerceAtLeast(1.0)
            O_N -> x
            O_N_LOG_N -> x * (ln(x) / ln(2.0)).coerceAtLeast(1.0)
            O_N2 -> x * x
            O_2_N -> if (n >= 50) 1e15 else 2.0.pow(x)
        }
    }
}

private data class ScaleChallenge(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

private val scaleChallenges = listOf(
    ScaleChallenge(
        prompt = "At n = 1,000,000 items, how many comparisons does O(log n) Binary Search need in the worst case?",
        options = listOf("~20 comparisons", "~1,000 comparisons", "~500,000 comparisons", "1,000,000 comparisons"),
        correctIndex = 0,
        explanation = "log2(1,000,000) is ~20! Halving the search space 20 times shrinks 1 million elements down to 1."
    ),
    ScaleChallenge(
        prompt = "A server runs 10^6 ops/sec. You double input n from 1,000 to 2,000 on an O(n²) algorithm. How does runtime change?",
        options = listOf("Doubles (2x)", "Quadruples (4x)", "Stays constant", "Increases by +1ms"),
        correctIndex = 1,
        explanation = "Quadratic scaling means (2n)² = 4n². Doubling data multiplies CPU work by 4x—that's why hidden nested loops crash production!"
    ),
    ScaleChallenge(
        prompt = "Which complexity fits inside a 16ms mobile frame budget (60fps) for n = 50,000 items?",
        options = listOf("O(n²)", "O(2^n)", "O(n) or O(log n)", "O(n!)"),
        correctIndex = 2,
        explanation = "At n = 50,000, O(n²) takes 2.5 billion ops (seconds of UI freeze), while O(n) takes 50k ops (<1ms)."
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BigOPlaygroundScreen(
    onExit: () -> Unit,
    onClaimLabXp: (xp: Long, label: String) -> Unit
) {
    BackHandler { onExit() }

    var quizMode by remember { mutableStateOf(false) }
    var nSlider by remember { mutableFloatStateOf(40f) }
    val activeCurves = remember {
        mutableStateListOf(
            BigOCurve.O_1,
            BigOCurve.O_LOG_N,
            BigOCurve.O_N,
            BigOCurve.O_N_LOG_N,
            BigOCurve.O_N2
        )
    }

    // Quiz state
    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableIntStateOf(-1) }
    var answeredQuiz by remember(quizIdx) { mutableStateOf(false) }
    var quizScore by remember { mutableIntStateOf(0) }

    val n = nSlider.toInt().coerceIn(2, 500)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            // Header
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onExit,
                                modifier = Modifier.testTag("bigo_close_btn")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close Big-O Lab")
                            }
                            Icon(
                                imageVector = Icons.Default.ShowChart,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "Big-O Growth Lab",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Feel algorithmic scaling from first principles",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (!quizMode) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bigo_tab_graph")
                                .clickable { quizMode = false }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            ) {
                                Text(
                                    text = "LIVE GRAPH",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (!quizMode) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (quizMode) VioletPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bigo_tab_quiz")
                                .clickable { quizMode = true }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            ) {
                                Text(
                                    text = "SCALE QUIZ (+XP)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (quizMode) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (!quizMode) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Input Size Slider Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "INPUT SIZE (n)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "n = $n items",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EmeraldPrimary
                                )
                            }
                            Slider(
                                value = nSlider,
                                onValueChange = { nSlider = it },
                                valueRange = 2f..500f,
                                colors = SliderDefaults.colors(
                                    thumbColor = EmeraldPrimary,
                                    activeTrackColor = EmeraldPrimary
                                ),
                                modifier = Modifier.testTag("bigo_n_slider")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(10, 50, 200, 500).forEach { preset ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (n == preset) EmeraldPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, if (n == preset) EmeraldPrimary else MaterialTheme.colorScheme.outline),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { nSlider = preset.toFloat() }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "n=$preset",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (n == preset) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Curve Filter Pills
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BigOCurve.entries.forEach { curve ->
                            val on = curve in activeCurves
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (on) curve.color.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, if (on) curve.color else MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .testTag("bigo_chip_${curve.name}")
                                    .clickable {
                                        if (on && activeCurves.size > 1) {
                                            activeCurves.remove(curve)
                                        } else if (!on) {
                                            activeCurves.add(curve)
                                        }
                                    }
                            ) {
                                Text(
                                    text = curve.label,
                                    style = CodeTextStyle.copy(fontSize = 12.sp),
                                    color = if (on) curve.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Live Canvas Growth Graph
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CodeBg,
                        border = BorderStroke(1.5.dp, CodeBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "OPERATIONS CURVE (CAPPED AT ${(n * 20).coerceAtLeast(100)} OPS VIEWPORT)",
                                style = MaterialTheme.typography.labelSmall,
                                color = CloudMuted
                            )
                            Spacer(Modifier.height(10.dp))
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                            ) {
                                val padL = 12f
                                val padB = 12f
                                val w = size.width - padL * 2f
                                val h = size.height - padB * 2f
                                val yMax = (n.toDouble() * 20.0).coerceAtLeast(100.0)

                                // Subtle horizontal grid lines
                                for (g in 0..4) {
                                    val y = padB + h * (g / 4f)
                                    drawLine(
                                        color = CodeBorder,
                                        start = Offset(padL, y),
                                        end = Offset(size.width - padL, y),
                                        strokeWidth = 1.5f
                                    )
                                }

                                activeCurves.forEach { curve ->
                                    val path = Path()
                                    val steps = 48
                                    var lastPt = Offset(padL, padB + h)
                                    for (s in 0..steps) {
                                        val frac = s / steps.toFloat()
                                        val sampleN = (1 + (n - 1) * frac).toInt().coerceAtLeast(1)
                                        val ops = curve.ops(sampleN).coerceAtMost(yMax)
                                        val x = padL + w * frac
                                        val y = padB + h - (ops / yMax).toFloat() * h
                                        if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                        lastPt = Offset(x, y)
                                    }
                                    drawPath(
                                        path = path,
                                        color = curve.color,
                                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                                    )
                                    drawCircle(
                                        color = curve.color,
                                        radius = 7f,
                                        center = lastPt
                                    )
                                }
                            }
                        }
                    }

                    // Operations & Real-World Latency Table
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "COST AT n = $n (AT 1M OPS/SEC)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            BigOCurve.entries.filter { it in activeCurves }.forEach { curve ->
                                val ops = curve.ops(n)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = curve.label,
                                            style = CodeTextStyle.copy(fontSize = 14.sp),
                                            color = curve.color
                                        )
                                        Text(
                                            text = curve.example,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatOps(ops),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = formatWallClock(ops),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = curve.color
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Tactile3DButton(
                        text = "TEST MY INTUITION (SCALE QUIZ)",
                        containerColor = EmeraldPrimary,
                        shadowColor = EmeraldShadow,
                        onClick = { quizMode = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "bigo_goto_quiz_btn"
                    )
                }
            } else {
                // Scale Quiz Tab
                val q = scaleChallenges[quizIdx]
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = "SCALE CHALLENGE ${quizIdx + 1}/${scaleChallenges.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = VioletPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = q.prompt,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(16.dp))

                    q.options.forEachIndexed { optIdx, opt ->
                        val isRight = answeredQuiz && optIdx == q.correctIndex
                        val isWrongPick = answeredQuiz && selectedOpt == optIdx && optIdx != q.correctIndex
                        val accent = when {
                            isRight -> SuccessMint
                            isWrongPick -> CoralError
                            else -> VioletPrimary
                        }
                        TactileOptionCard(
                            selected = selectedOpt == optIdx || isRight,
                            enabled = !answeredQuiz,
                            accentColor = accent,
                            onClick = {
                                selectedOpt = optIdx
                                answeredQuiz = true
                                if (optIdx == q.correctIndex) {
                                    quizScore += 1
                                    ArcadeSoundEngine.play(SoundCue.CORRECT)
                                } else {
                                    ArcadeSoundEngine.play(SoundCue.WRONG)
                                }
                            },
                            modifier = Modifier.padding(bottom = 10.dp),
                            testTag = "bigo_quiz_opt_$optIdx"
                        ) {
                            Text(text = opt, style = MaterialTheme.typography.titleSmall)
                        }
                    }

                    if (answeredQuiz) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CodeBg,
                            border = BorderStroke(1.5.dp, VioletPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = CloudText,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        val isLast = quizIdx + 1 >= scaleChallenges.size
                        Tactile3DButton(
                            text = if (isLast) "CLAIM +${20 + quizScore * 10} XP" else "NEXT SCALE CHALLENGE",
                            containerColor = if (isLast) SuccessMint else EmeraldPrimary,
                            shadowColor = if (isLast) SuccessMintShadow else EmeraldShadow,
                            onClick = {
                                if (isLast) {
                                    ArcadeSoundEngine.play(SoundCue.BOSS_VICTORY)
                                    onClaimLabXp((20 + quizScore * 10).toLong(), "Big-O Growth Lab")
                                } else {
                                    quizIdx += 1
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "bigo_quiz_next_btn"
                        )
                    }
                }
            }
        }
    }
}

private fun formatOps(ops: Double): String = when {
    ops >= 1e12 -> "> 1 Trillion"
    ops >= 1e6 -> String.format("%.1fM ops", ops / 1e6)
    ops >= 1e3 -> String.format("%.1fk ops", ops / 1e3)
    else -> "${ops.toLong()} ops"
}

private fun formatWallClock(ops: Double): String = when {
    ops >= 1e12 -> "Years (OOM/Hang!)"
    ops >= 1e6 -> String.format("%.2f sec", ops / 1e6)
    ops >= 1e3 -> String.format("%.1f ms", ops / 1e3)
    else -> "${ops.toLong()} µs"
}
