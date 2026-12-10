package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.ArcadeSoundEngine
import com.example.audio.SoundCue
import com.example.domain.BrainPuzzleCatalog
import com.example.domain.StoryChoice
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOptionCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralShadow
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.FocusBorder
import com.example.ui.theme.FocusCanvas
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.FocusTealShadow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SuccessMintDark
import com.example.ui.theme.SuccessMintShadow
import com.example.ui.theme.SuccessMintSoft
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletShadow

enum class BrainPuzzleTab(val label: String, val icon: ImageVector) {
    WORDLE("ByteWordle", Icons.Default.GridView),
    STORY("War Room", Icons.Default.AutoStories),
    BIT_LOGIC("Bit Logic", Icons.Default.Memory)
}

private enum class TileMark { EMPTY, ABSENT, PRESENT, CORRECT }

@Composable
fun BrainPuzzlesScreen(
    initialTab: BrainPuzzleTab = BrainPuzzleTab.WORDLE,
    onExit: () -> Unit,
    onClaimPuzzleReward: (xp: Long, gems: Long, title: String) -> Unit
) {
    var activeTab by remember { mutableStateOf(initialTab) }

    BackHandler { onExit() }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onExit,
                                modifier = Modifier.testTag("brain_puzzles_close_btn")
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Close Brain Puzzles",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "CS Brain Arcade",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            color = EmeraldPrimary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "CRITICAL THINKING",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // 3-Mode Hardware Selector Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BrainPuzzleTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("puzzle_tab_${tab.name}")
                                    .clickable {
                                        ArcadeSoundEngine.play(SoundCue.TAP)
                                        activeTab = tab
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (selected) EmeraldShadow else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = null,
                                        tint = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            ) {
                when (activeTab) {
                    BrainPuzzleTab.WORDLE -> ByteWordlePane(onClaimReward = onClaimPuzzleReward)
                    BrainPuzzleTab.STORY -> IncidentStoryModePane(onClaimReward = onClaimPuzzleReward)
                    BrainPuzzleTab.BIT_LOGIC -> BitLogicPuzzlePane(onClaimReward = onClaimPuzzleReward)
                }
            }
        }
    }
}

@Composable
private fun ByteWordlePane(
    onClaimReward: (xp: Long, gems: Long, title: String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val deck = remember { BrainPuzzleCatalog.wordleEntries.shuffled() }
    var puzzleIndex by remember { mutableIntStateOf(0) }
    val entry = deck[puzzleIndex % deck.size]
    val target = entry.word

    val guesses = remember(puzzleIndex) { mutableStateListOf<String>() }
    var currentInput by remember(puzzleIndex) { mutableStateOf("") }
    var showClue by remember(puzzleIndex) { mutableStateOf(false) }
    var rewardClaimed by remember(puzzleIndex) { mutableStateOf(false) }

    val won = guesses.any { it == target }
    val lost = !won && guesses.size >= 6
    val finished = won || lost

    fun evaluateGuess(guess: String, answer: String): List<TileMark> {
        val result = MutableList(5) { TileMark.ABSENT }
        val remaining = answer.toCharArray()
        for (i in 0 until 5) {
            if (guess[i] == answer[i]) {
                result[i] = TileMark.CORRECT
                remaining[i] = '*'
            }
        }
        for (i in 0 until 5) {
            if (result[i] != TileMark.CORRECT) {
                val foundIdx = remaining.indexOf(guess[i])
                if (foundIdx >= 0) {
                    result[i] = TileMark.PRESENT
                    remaining[foundIdx] = '*'
                }
            }
        }
        return result
    }

    // Track best known mark per keyboard letter
    val keyMarks = remember(guesses.size, puzzleIndex) {
        val map = mutableMapOf<Char, TileMark>()
        guesses.forEach { g ->
            val marks = evaluateGuess(g, target)
            g.forEachIndexed { idx, ch ->
                val prev = map[ch]
                val next = marks[idx]
                if (prev == null || next.ordinal > prev.ordinal) {
                    map[ch] = next
                }
            }
        }
        map
    }

    fun submitCurrentGuess() {
        if (finished || currentInput.length != 5) return
        val guess = currentInput
        guesses.add(guess)
        currentInput = ""
        if (guess == target) {
            ArcadeSoundEngine.play(SoundCue.BOSS_VICTORY)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else if (guesses.size >= 6) {
            ArcadeSoundEngine.play(SoundCue.WRONG)
        } else {
            val marks = evaluateGuess(guess, target)
            if (marks.any { it == TileMark.CORRECT || it == TileMark.PRESENT }) {
                ArcadeSoundEngine.play(SoundCue.CORRECT)
            } else {
                ArcadeSoundEngine.play(SoundCue.TAP)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Info + Clue Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "BYTEWORDLE #${(puzzleIndex % deck.size) + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Category: ${entry.category} · 5-Letter CS Term",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AmberSoft,
                    border = BorderStroke(1.dp, AmberGold),
                    modifier = Modifier
                        .testTag("wordle_clue_btn")
                        .clickable {
                            showClue = true
                            ArcadeSoundEngine.play(SoundCue.TAP)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = "Show CS clue",
                            tint = AmberShadow,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "CLUE",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberShadow
                        )
                    }
                }
                IconButton(
                    onClick = {
                        puzzleIndex++
                        ArcadeSoundEngine.play(SoundCue.TAP)
                    },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("wordle_next_btn")
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "New CS Word",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        AnimatedVisibility(visible = showClue) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = FocusCanvas,
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "CLUE: ${entry.clue}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // 6x5 Wordle Matrix
        Column(
            modifier = Modifier.widthIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (row in 0 until 6) {
                val submitted = row < guesses.size
                val isCurrentRow = row == guesses.size && !finished
                val rowText = when {
                    submitted -> guesses[row]
                    isCurrentRow -> currentInput
                    else -> ""
                }
                val marks = if (submitted) evaluateGuess(rowText, target) else List(5) { TileMark.EMPTY }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (col in 0 until 5) {
                        val ch = rowText.getOrNull(col)?.toString() ?: ""
                        val mark = marks[col]
                        val bg = when (mark) {
                            TileMark.CORRECT -> SuccessMint
                            TileMark.PRESENT -> AmberGold
                            TileMark.ABSENT -> FocusSurface
                            TileMark.EMPTY -> MaterialTheme.colorScheme.surface
                        }
                        val borderCol = when {
                            mark != TileMark.EMPTY -> bg
                            isCurrentRow && ch.isNotEmpty() -> EmeraldPrimary
                            else -> MaterialTheme.colorScheme.outline
                        }
                        val textCol = when (mark) {
                            TileMark.EMPTY -> MaterialTheme.colorScheme.onSurface
                            TileMark.PRESENT -> FocusCanvas
                            else -> PureWhite
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.05f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .border(2.dp, borderCol, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ch,
                                style = MaterialTheme.typography.headlineMedium,
                                color = textCol
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (finished) {
            val earnedXp = if (won) (55L - (guesses.size - 1) * 6L).coerceAtLeast(25L) else 15L
            val earnedGems = if (won) 12L else 4L
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (won) SuccessMintSoft else CoralSoft,
                border = BorderStroke(1.5.dp, if (won) SuccessMint else CoralError)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (won) "CRACKED: $target (${guesses.size}/6)" else "TERM WAS: $target",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (won) SuccessMintDark else CoralError
                        )
                        Text(
                            text = "+$earnedXp XP · +$earnedGems G",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (won) SuccessMintDark else CoralShadow
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = entry.firstPrincipleTakeaway,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (won) SuccessMintDark else CoralShadow
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!rewardClaimed) {
                            Tactile3DButton(
                                text = "CLAIM +$earnedXp XP",
                                onClick = {
                                    rewardClaimed = true
                                    onClaimReward(earnedXp, earnedGems, "ByteWordle ($target)")
                                },
                                containerColor = SuccessMint,
                                shadowColor = SuccessMintShadow,
                                height = 44.dp,
                                modifier = Modifier.weight(1f),
                                testTag = "wordle_claim_btn"
                            )
                        }
                        Tactile3DButton(
                            text = "NEXT WORD",
                            onClick = {
                                if (!rewardClaimed) {
                                    onClaimReward(earnedXp, earnedGems, "ByteWordle ($target)")
                                }
                                puzzleIndex++
                            },
                            containerColor = EmeraldPrimary,
                            shadowColor = EmeraldShadow,
                            height = 44.dp,
                            modifier = Modifier.weight(1f),
                            testTag = "wordle_play_again_btn"
                        )
                    }
                }
            }
        } else {
            // Compact Hardware QWERTY Keyboard
            val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                rows.forEachIndexed { rowIdx, keys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (rowIdx == 2) {
                            // ENTER key
                            Box(
                                modifier = Modifier
                                    .weight(1.55f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (currentInput.length == 5) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(
                                        1.dp,
                                        if (currentInput.length == 5) EmeraldShadow else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .testTag("wordle_key_enter")
                                    .clickable(enabled = currentInput.length == 5) { submitCurrentGuess() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "GO",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (currentInput.length == 5) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        keys.forEach { letter ->
                            val mark = keyMarks[letter]
                            val keyBg = when (mark) {
                                TileMark.CORRECT -> SuccessMint
                                TileMark.PRESENT -> AmberGold
                                TileMark.ABSENT -> FocusSurface
                                null, TileMark.EMPTY -> MaterialTheme.colorScheme.surface
                            }
                            val keyText = when (mark) {
                                TileMark.CORRECT, TileMark.ABSENT -> PureWhite
                                TileMark.PRESENT -> FocusCanvas
                                null, TileMark.EMPTY -> MaterialTheme.colorScheme.onSurface
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(keyBg)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(7.dp))
                                    .clickable {
                                        if (currentInput.length < 5) {
                                            currentInput += letter
                                            ArcadeSoundEngine.play(SoundCue.TAP)
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = 13.sp,
                                    color = keyText
                                )
                            }
                        }

                        if (rowIdx == 2) {
                            // BACKSPACE key
                            Box(
                                modifier = Modifier
                                    .weight(1.45f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                    .testTag("wordle_key_backspace")
                                    .clickable {
                                        if (currentInput.isNotEmpty()) {
                                            currentInput = currentInput.dropLast(1)
                                            ArcadeSoundEngine.play(SoundCue.TAP)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Backspace,
                                    contentDescription = "Backspace",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IncidentStoryModePane(
    onClaimReward: (xp: Long, gems: Long, title: String) -> Unit
) {
    val chapters = remember { BrainPuzzleCatalog.storyChapters }
    var selectedChapterIdx by remember { mutableIntStateOf(-1) }
    var sceneIdx by remember(selectedChapterIdx) { mutableIntStateOf(0) }
    var stability by remember(selectedChapterIdx) { mutableIntStateOf(70) }
    var optimalHits by remember(selectedChapterIdx) { mutableIntStateOf(0) }
    var chosenChoice by remember(selectedChapterIdx, sceneIdx) { mutableStateOf<StoryChoice?>(null) }
    var chapterFinished by remember(selectedChapterIdx) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        if (selectedChapterIdx < 0) {
            Text(
                text = "INCIDENT WAR ROOM",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Step into real production emergencies. Diagnose bottlenecks, protect invariants, and make Staff-level engineering calls.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))

            chapters.forEachIndexed { idx, ch ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("story_chapter_${ch.id}")
                        .clickable {
                            ArcadeSoundEngine.play(SoundCue.TAP)
                            selectedChapterIdx = idx
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = FocusCanvas,
                    border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.65f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = EmeraldPrimary.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = ch.codeName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = ch.difficultyTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = ch.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = ch.briefing,
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.80f)
                        )
                        Spacer(Modifier.height(12.dp))
                        Tactile3DButton(
                            text = "LAUNCH MISSION",
                            onClick = { selectedChapterIdx = idx },
                            containerColor = EmeraldPrimary,
                            shadowColor = EmeraldShadow,
                            height = 42.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            val chapter = chapters[selectedChapterIdx]
            if (chapterFinished) {
                val earnedXp = (40L + optimalHits * 25L).coerceAtLeast(40L)
                val earnedGems = (10L + optimalHits * 5L)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = FocusCanvas,
                    border = BorderStroke(2.dp, if (stability >= 65) SuccessMint else AmberGold)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${chapter.codeName} POSTMORTEM",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberGold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (optimalHits == 3) "STAFF ENGINEER RATING" else if (stability >= 55) "INCIDENT RESOLVED" else "SURVIVED BROWNOUT",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Optimal Calls: $optimalHits / ${chapter.scenes.size} · Final System Stability: $stability%",
                            style = MaterialTheme.typography.titleSmall,
                            color = SuccessMint
                        )
                        Spacer(Modifier.height(16.dp))
                        Tactile3DButton(
                            text = "BANK +$earnedXp XP & +$earnedGems G",
                            onClick = {
                                onClaimReward(earnedXp, earnedGems, chapter.title)
                                selectedChapterIdx = -1
                            },
                            containerColor = SuccessMint,
                            shadowColor = SuccessMintShadow,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "story_claim_btn"
                        )
                    }
                }
            } else {
                val scene = chapter.scenes[sceneIdx]

                // Stability Telemetry Terminal
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = FocusCanvas,
                    border = BorderStroke(1.5.dp, FocusBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Terminal,
                                    contentDescription = null,
                                    tint = SuccessMint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${chapter.codeName} · ${scene.sceneTitle}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite
                                )
                            }
                            Text(
                                text = "STABILITY $stability%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (stability >= 65) SuccessMint else if (stability >= 40) AmberGold else CoralError
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (stability / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = if (stability >= 65) SuccessMint else if (stability >= 40) AmberGold else CoralError,
                            trackColor = PureWhite.copy(alpha = 0.14f)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = scene.telemetryLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = FocusTeal
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = scene.narrative,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.92f)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (chosenChoice == null) {
                    Text(
                        text = "CHOOSE YOUR ENGINEERING CALL:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    scene.choices.forEachIndexed { idx, choice ->
                        TactileOptionCard(
                            selected = false,
                            onClick = {
                                chosenChoice = choice
                                stability = (stability + choice.stabilityDelta).coerceIn(10, 100)
                                if (choice.isOptimal) {
                                    optimalHits++
                                    ArcadeSoundEngine.play(SoundCue.CORRECT)
                                } else {
                                    ArcadeSoundEngine.play(SoundCue.WRONG)
                                }
                            },
                            accentColor = EmeraldPrimary,
                            modifier = Modifier.padding(bottom = 10.dp),
                            testTag = "story_choice_$idx"
                        ) {
                            Column {
                                Text(
                                    text = choice.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = choice.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    val c = chosenChoice!!
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (c.isOptimal) SuccessMintSoft else CoralSoft,
                        border = BorderStroke(1.5.dp, if (c.isOptimal) SuccessMint else CoralError)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (c.isOptimal) Icons.Default.CheckCircle else Icons.Default.Error,
                                    contentDescription = null,
                                    tint = if (c.isOptimal) SuccessMintDark else CoralError,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (c.isOptimal) "OPTIMAL CALL (${if (c.stabilityDelta >= 0) "+" else ""}${c.stabilityDelta}% Stability)"
                                    else "PRODUCTION IMPACT (${c.stabilityDelta}% Stability)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (c.isOptimal) SuccessMintDark else CoralError
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = c.outcomeNarrative,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (c.isOptimal) SuccessMintDark else CoralShadow
                            )
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = FocusCanvas,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = c.engineeringLaw,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Tactile3DButton(
                                text = if (sceneIdx < chapter.scenes.lastIndex) "NEXT INCIDENT PHASE" else "VIEW POSTMORTEM",
                                onClick = {
                                    if (sceneIdx < chapter.scenes.lastIndex) {
                                        sceneIdx++
                                    } else {
                                        ArcadeSoundEngine.play(SoundCue.BOSS_VICTORY)
                                        chapterFinished = true
                                    }
                                },
                                containerColor = if (c.isOptimal) SuccessMint else EmeraldPrimary,
                                shadowColor = if (c.isOptimal) SuccessMintShadow else EmeraldShadow,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "story_next_scene_btn"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BitLogicPuzzlePane(
    onClaimReward: (xp: Long, gems: Long, title: String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val challenges = remember { BrainPuzzleCatalog.bitLogicChallenges }
    var idx by remember { mutableIntStateOf(0) }
    val challenge = challenges[idx % challenges.size]

    var currentMask by remember(idx) { mutableIntStateOf(challenge.initialMask) }
    var showHint by remember(idx) { mutableStateOf(false) }
    var solved by remember(idx) { mutableStateOf(false) }

    val bitWeights = listOf(8, 4, 2, 1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "REGISTER PUZZLE ${(idx % challenges.size) + 1}/${challenges.size}",
                style = MaterialTheme.typography.labelLarge,
                color = FocusTeal
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = AmberSoft,
                modifier = Modifier.clickable { showHint = !showHint }
            ) {
                Text(
                    text = if (showHint) "HIDE HINT" else "HINT",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberShadow,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Hardware Register Prompt Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = FocusCanvas,
            border = BorderStroke(1.5.dp, FocusTeal.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = challenge.prompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite.copy(alpha = 0.88f)
                )
                AnimatedVisibility(visible = showHint) {
                    Text(
                        text = "Hint: ${challenge.hint}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberGold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // 4-Bit LED Keycap Toggle Switches
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            bitWeights.forEachIndexed { pos, weight ->
                val isOn = (currentMask and weight) != 0
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bit_toggle_$weight")
                        .clickable(enabled = !solved) {
                            currentMask = currentMask xor weight
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            ArcadeSoundEngine.play(SoundCue.TAP)
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isOn) EmeraldPrimary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, if (isOn) EmeraldShadow else MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isOn) "1" else "0",
                            style = MaterialTheme.typography.displayLarge,
                            color = if (isOn) PureWhite else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "2^${3 - pos} ($weight)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOn) PureWhite.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Live Decimal / Hex / Binary Telemetry Strip
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "BIN: ${currentMask.toString(2).padStart(4, '0')}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "DEC: $currentMask",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary
                )
                Text(
                    text = "HEX: 0x${currentMask.toString(16).uppercase()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = CobaltPrimary
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (!solved) {
            Tactile3DButton(
                text = "VERIFY REGISTER",
                onClick = {
                    if (currentMask == challenge.targetMask) {
                        solved = true
                        ArcadeSoundEngine.play(SoundCue.BOSS_VICTORY)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    } else {
                        ArcadeSoundEngine.play(SoundCue.WRONG)
                    }
                },
                containerColor = FocusTeal,
                shadowColor = FocusTealShadow,
                modifier = Modifier.fillMaxWidth(),
                testTag = "bit_verify_btn"
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SuccessMintSoft,
                border = BorderStroke(1.5.dp, SuccessMint)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "REGISTER VERIFIED! +30 XP · +8 GEMS",
                        style = MaterialTheme.typography.titleSmall,
                        color = SuccessMintDark
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = challenge.law,
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessMintDark
                    )
                    Spacer(Modifier.height(12.dp))
                    Tactile3DButton(
                        text = "CLAIM & NEXT REGISTER",
                        onClick = {
                            onClaimReward(30L, 8L, challenge.title)
                            idx++
                        },
                        containerColor = SuccessMint,
                        shadowColor = SuccessMintShadow,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "bit_next_btn"
                    )
                }
            }
        }
    }
}
