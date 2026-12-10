package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Exercise
import com.example.ui.components.CodeSurfaceCard
import com.example.ui.components.PrinciplePillarChip
import com.example.ui.components.TactileOptionCard
import com.example.ui.components.highlightCodeLine
import com.example.ui.theme.CloudMuted
import com.example.ui.theme.CloudText
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeBgElevated
import com.example.ui.theme.CodeBorder
import com.example.ui.theme.CodeBugHighlight
import com.example.ui.theme.CodeLineNumber
import com.example.ui.theme.CodeSelectedHighlight
import com.example.ui.theme.CodeText
import com.example.ui.theme.CodeTextStyle
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FocusBorder
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint

data class ExerciseInteractionState(
    val canCheck: Boolean = false,
    val evaluateAnswer: () -> Boolean = { false },
    val correctAnswerSummary: String = ""
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseInteractiveCard(
    exercise: Exercise,
    locked: Boolean,
    darkZenSurface: Boolean = false,
    onStateChanged: (ExerciseInteractionState) -> Unit,
    onInstantSolved: (() -> Unit)? = null
) {
    val primaryText = if (darkZenSurface) CloudText else MaterialTheme.colorScheme.onBackground
    val secondaryText = if (darkZenSurface) CloudMuted else MaterialTheme.colorScheme.onSurfaceVariant
    val cardBg = if (darkZenSurface) FocusSurface else MaterialTheme.colorScheme.surface
    val cardBorder = if (darkZenSurface) FocusBorder else MaterialTheme.colorScheme.outline

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrinciplePillarChip(pillar = exercise.pillar, darkSurface = darkZenSurface)
            Text(
                text = exercise.difficulty.label,
                style = MaterialTheme.typography.labelSmall,
                color = secondaryText
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = exercise.prompt,
            style = MaterialTheme.typography.headlineSmall,
            color = primaryText
        )
        Spacer(Modifier.height(16.dp))

        when (exercise) {
            is Exercise.OutputPredictor -> {
                var selectedIdx by remember(exercise.id) { mutableIntStateOf(-1) }
                LaunchedEffect(exercise.id, selectedIdx) {
                    onStateChanged(
                        ExerciseInteractionState(
                            canCheck = selectedIdx >= 0,
                            evaluateAnswer = { selectedIdx == exercise.correctIndex },
                            correctAnswerSummary = exercise.options.getOrElse(exercise.correctIndex) { "" }
                        )
                    )
                }

                CodeSurfaceCard(code = exercise.codeSnippet)
                Spacer(Modifier.height(16.dp))

                exercise.options.forEachIndexed { idx, option ->
                    TactileOptionCard(
                        selected = selectedIdx == idx,
                        onClick = { if (!locked) selectedIdx = idx },
                        surfaceColor = cardBg,
                        borderColor = cardBorder,
                        accentColor = CobaltPrimary,
                        enabled = !locked,
                        testTag = "output_option_$idx",
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selectedIdx == idx) CobaltPrimary else cardBorder.copy(alpha = 0.5f),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selectedIdx == idx) PureWhite else primaryText
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = option,
                                style = MaterialTheme.typography.titleSmall,
                                color = primaryText
                            )
                        }
                    }
                }
            }

            is Exercise.FillBlank -> {
                var selectedIdx by remember(exercise.id) { mutableIntStateOf(-1) }
                LaunchedEffect(exercise.id, selectedIdx) {
                    onStateChanged(
                        ExerciseInteractionState(
                            canCheck = selectedIdx >= 0,
                            evaluateAnswer = { selectedIdx == exercise.correctIndex },
                            correctAnswerSummary = exercise.options.getOrElse(exercise.correctIndex) { "" }
                        )
                    )
                }

                val filledPreview = if (selectedIdx >= 0) {
                    "${exercise.codeBeforeBlank}[${exercise.options[selectedIdx]}]${exercise.codeAfterBlank}"
                } else {
                    "${exercise.codeBeforeBlank}[ _____ ]${exercise.codeAfterBlank}"
                }
                CodeSurfaceCard(code = filledPreview)
                Spacer(Modifier.height(16.dp))

                exercise.options.forEachIndexed { idx, option ->
                    TactileOptionCard(
                        selected = selectedIdx == idx,
                        onClick = { if (!locked) selectedIdx = idx },
                        surfaceColor = cardBg,
                        borderColor = cardBorder,
                        accentColor = EmeraldPrimary,
                        enabled = !locked,
                        testTag = "blank_option_$idx",
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        Text(
                            text = option,
                            style = CodeTextStyle.copy(fontSize = 14.sp),
                            color = primaryText
                        )
                    }
                }
            }

            is Exercise.BugHunter -> {
                var selectedLine by remember(exercise.id) { mutableIntStateOf(-1) }
                LaunchedEffect(exercise.id, selectedLine) {
                    onStateChanged(
                        ExerciseInteractionState(
                            canCheck = selectedLine >= 0,
                            evaluateAnswer = { selectedLine == exercise.buggyLineIndex },
                            correctAnswerSummary = "Line ${exercise.buggyLineIndex + 1}: ${exercise.fixSummary}"
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CodeBg,
                    border = BorderStroke(1.5.dp, CodeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BugReport,
                                contentDescription = "Tap the buggy line",
                                tint = CoralError,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "TAP THE BUGGY LINE BELOW",
                                style = MaterialTheme.typography.labelSmall,
                                color = CloudMuted
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        exercise.codeLines.forEachIndexed { idx, line ->
                            val isSelected = selectedLine == idx
                            val rowBg = when {
                                locked && idx == exercise.buggyLineIndex -> SuccessMint.copy(alpha = 0.25f)
                                isSelected && locked -> CodeBugHighlight
                                isSelected -> CodeSelectedHighlight
                                else -> Color.Transparent
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(rowBg)
                                    .testTag("bug_line_$idx")
                                    .clickable(enabled = !locked) { selectedLine = idx }
                                    .heightIn(min = 44.dp)
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = CodeTextStyle.copy(fontSize = 12.sp),
                                    color = if (isSelected) CobaltPrimary else CodeLineNumber,
                                    modifier = Modifier.width(26.dp)
                                )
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

            is Exercise.CodeBuilder -> {
                val allTokens = remember(exercise.id) {
                    (exercise.correctTokens + exercise.distractorTokens).shuffled()
                }
                val placedIndices = remember(exercise.id) { mutableStateListOf<Int>() }
                val haptic = LocalHapticFeedback.current

                LaunchedEffect(exercise.id, placedIndices.size) {
                    val assembled = placedIndices.map { allTokens[it] }
                    onStateChanged(
                        ExerciseInteractionState(
                            canCheck = placedIndices.isNotEmpty(),
                            evaluateAnswer = { assembled == exercise.correctTokens },
                            correctAnswerSummary = exercise.correctTokens.joinToString(" ")
                        )
                    )
                }

                // Code Assembly Drop Box
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CodeBg,
                    border = BorderStroke(1.5.dp, CodeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = exercise.starterContext,
                                style = CodeTextStyle.copy(fontSize = 12.sp),
                                color = CloudMuted,
                                modifier = Modifier.weight(1f)
                            )
                            if (placedIndices.isNotEmpty() && !locked) {
                                IconButton(
                                    onClick = { placedIndices.clear() },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("code_builder_reset")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Clear tokens",
                                        tint = CloudMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CodeBgElevated)
                                .border(1.dp, CodeBorder, RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            if (placedIndices.isEmpty()) {
                                Text(
                                    text = "Tap code blocks below to snap them into order...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CloudMuted,
                                    modifier = Modifier.align(Alignment.CenterStart)
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    placedIndices.forEachIndexed { pos, tokenIdx ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = CobaltPrimary.copy(alpha = 0.22f),
                                            border = BorderStroke(1.5.dp, CobaltPrimary),
                                            modifier = Modifier
                                                .clickable(enabled = !locked) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    placedIndices.removeAt(pos)
                                                }
                                        ) {
                                            Text(
                                                text = allTokens[tokenIdx],
                                                style = CodeTextStyle.copy(fontSize = 13.sp),
                                                color = PureWhite,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "CODE BLOCK BANK",
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryText
                )
                Spacer(Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    allTokens.forEachIndexed { idx, token ->
                        val used = idx in placedIndices
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (used) cardBorder.copy(alpha = 0.35f) else cardBg,
                            border = BorderStroke(
                                1.5.dp,
                                if (used) Color.Transparent else CobaltPrimary.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .testTag("token_chip_$idx")
                                .clickable(enabled = !used && !locked) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    placedIndices.add(idx)
                                }
                        ) {
                            Text(
                                text = token,
                                style = CodeTextStyle.copy(fontSize = 13.5.sp),
                                color = if (used) Color.Transparent else primaryText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            is Exercise.MatchPairs -> {
                val leftItems = remember(exercise.id) { exercise.pairs.map { it.first } }
                val rightItems = remember(exercise.id) { exercise.pairs.map { it.second }.shuffled() }
                val matchedLeft = remember(exercise.id) { mutableStateListOf<String>() }
                var pickedLeft by remember(exercise.id) { mutableStateOf<String?>(null) }
                var mismatchHint by remember(exercise.id) { mutableStateOf(false) }
                val haptic = LocalHapticFeedback.current

                val allMatched = matchedLeft.size == exercise.pairs.size

                LaunchedEffect(exercise.id, allMatched) {
                    onStateChanged(
                        ExerciseInteractionState(
                            canCheck = allMatched,
                            evaluateAnswer = { true },
                            correctAnswerSummary = exercise.pairs.joinToString(" · ") { "${it.first} = ${it.second}" }
                        )
                    )
                    if (allMatched) {
                        onInstantSolved?.invoke()
                    }
                }

                if (mismatchHint) {
                    Text(
                        text = "Not a match — check the first-principle relationship and try again!",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralError,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        leftItems.forEachIndexed { idx, left ->
                            val isMatched = left in matchedLeft
                            val isPicked = pickedLeft == left
                            TactileOptionCard(
                                selected = isPicked,
                                enabled = !isMatched && !locked,
                                accentColor = if (isMatched) SuccessMint else CobaltPrimary,
                                surfaceColor = if (isMatched) SuccessMint.copy(alpha = 0.14f) else cardBg,
                                borderColor = if (isMatched) SuccessMint else cardBorder,
                                testTag = "match_left_$idx",
                                onClick = {
                                    mismatchHint = false
                                    pickedLeft = left
                                }
                            ) {
                                Text(
                                    text = left,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isMatched) SuccessMint else primaryText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rightItems.forEachIndexed { idx, right ->
                            val ownerLeft = exercise.pairs.firstOrNull { it.second == right }?.first
                            val isMatched = ownerLeft != null && ownerLeft in matchedLeft
                            TactileOptionCard(
                                selected = false,
                                enabled = !isMatched && !locked && pickedLeft != null,
                                accentColor = if (isMatched) SuccessMint else CobaltPrimary,
                                surfaceColor = if (isMatched) SuccessMint.copy(alpha = 0.14f) else cardBg,
                                borderColor = if (isMatched) SuccessMint else cardBorder,
                                testTag = "match_right_$idx",
                                onClick = {
                                    val activeLeft = pickedLeft ?: return@TactileOptionCard
                                    val expectedRight = exercise.pairs.firstOrNull { it.first == activeLeft }?.second
                                    if (expectedRight == right) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        matchedLeft.add(activeLeft)
                                        pickedLeft = null
                                        mismatchHint = false
                                    } else {
                                        mismatchHint = true
                                        pickedLeft = null
                                    }
                                }
                            ) {
                                Text(
                                    text = right,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isMatched) SuccessMint else primaryText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
