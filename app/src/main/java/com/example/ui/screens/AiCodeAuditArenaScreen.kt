package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.ArcadeSoundEngine
import com.example.audio.SoundCue
import com.example.domain.PrinciplePillar
import com.example.ui.components.PrinciplePillarChip
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.highlightCodeLine
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CloudMuted
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeBorder
import com.example.ui.theme.CodeBugHighlight
import com.example.ui.theme.CodeLineNumber
import com.example.ui.theme.CodeSelectedHighlight
import com.example.ui.theme.CodeTextStyle
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralShadow
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SuccessMintDark
import com.example.ui.theme.SuccessMintShadow
import com.example.ui.theme.SuccessMintSoft
import com.example.ui.theme.VioletPrimary

data class AuditPrCase(
    val id: String,
    val prNumber: String,
    val language: String,
    val title: String,
    val spec: String,
    val pillar: PrinciplePillar,
    val codeLines: List<String>,
    val isCleanCode: Boolean,
    val buggyLineIndex: Int, // -1 if clean
    val postMortem: String
)

private object AuditArenaCatalog {
    val allCases: List<AuditPrCase> = listOf(
        AuditPrCase(
            id = "audit_py_default_arg",
            prNumber = "PR #401",
            language = "PYTHON",
            title = "Append user tags with default list",
            spec = "Return a fresh list containing the tag when no existing list is supplied.",
            pillar = PrinciplePillar.MEMORY_LAYOUT,
            codeLines = listOf(
                "def add_tag(tag: str, tags: list[str] = []):",
                "    tags.append(tag)",
                "    return tags"
            ),
            isCleanCode = false,
            buggyLineIndex = 0,
            postMortem = "Mutable default `tags=[]` is allocated ONCE at function definition time in Python. Every call without `tags` mutates the same shared list in memory! Use `tags=None`."
        ),
        AuditPrCase(
            id = "audit_kt_bsearch_clean",
            prNumber = "PR #402",
            language = "KOTLIN",
            title = "Overflow-safe binary search midpoint",
            spec = "Find target index in a sorted IntArray without integer overflow.",
            pillar = PrinciplePillar.LOOP_INVARIANT,
            codeLines = listOf(
                "fun search(a: IntArray, target: Int): Int {",
                "    var lo = 0; var hi = a.lastIndex",
                "    while (lo <= hi) {",
                "        val mid = lo + (hi - lo) / 2",
                "        when {",
                "            a[mid] == target -> return mid",
                "            a[mid] < target -> lo = mid + 1",
                "            else -> hi = mid - 1",
                "        }",
                "    }",
                "    return -1",
                "}"
            ),
            isCleanCode = true,
            buggyLineIndex = -1,
            postMortem = "Clean PR! Closed interval `[lo, hi]`, overflow-safe `lo + (hi - lo) / 2`, and strict `mid + 1` / `mid - 1` shrinking guarantee termination in O(log n). Approve sound code!"
        ),
        AuditPrCase(
            id = "audit_js_hidden_quad",
            prNumber = "PR #403",
            language = "TYPESCRIPT",
            title = "Deduplicate 100k user IDs in O(n)",
            spec = "Remove duplicate IDs efficiently for large payloads.",
            pillar = PrinciplePillar.TIME_SPACE,
            codeLines = listOf(
                "function dedupe(ids: string[]): string[] {",
                "  const out: string[] = [];",
                "  for (const id of ids) {",
                "    if (!out.includes(id)) out.push(id);",
                "  }",
                "  return out;",
                "}"
            ),
            isCleanCode = false,
            buggyLineIndex = 3,
            postMortem = "Hidden O(n^2) trap! `out.includes(id)` scans the array linearly on every iteration (~5 billion comparisons for 100k items). Track membership with a `Set` for O(n)."
        ),
        AuditPrCase(
            id = "audit_go_map_race",
            prNumber = "PR #404",
            language = "GO",
            title = "Track active sessions across goroutines",
            spec = "Safely increment session counts from concurrent HTTP handlers.",
            pillar = PrinciplePillar.CONCURRENCY,
            codeLines = listOf(
                "var counts = map[string]int{}",
                "func recordHit(route string) {",
                "    go func() {",
                "        counts[route]++",
                "    }()",
                "}"
            ),
            isCleanCode = false,
            buggyLineIndex = 3,
            postMortem = "Fatal concurrent map write! Go's built-in `map` is NOT goroutine-safe; simultaneous writes crash the entire process. Guard with `sync.Mutex` or use `sync.Map`."
        ),
        AuditPrCase(
            id = "audit_sys_idempotency_clean",
            prNumber = "PR #405",
            language = "SYSTEMS",
            title = "Idempotent wallet debit with client key",
            spec = "Ignore duplicate retries using the caller-supplied idempotency key.",
            pillar = PrinciplePillar.TYPE_SOUNDNESS,
            codeLines = listOf(
                "fun debit(reqKey: String, userId: String, cents: Long): Receipt {",
                "    require(reqKey.isNotBlank() && cents > 0)",
                "    ledger.findByKey(reqKey)?.let { return it }",
                "    return ledger.insertUnique(reqKey, userId, cents)",
                "}"
            ),
            isCleanCode = true,
            buggyLineIndex = -1,
            postMortem = "Clean PR! Validates inputs, checks existing receipt by caller-owned `reqKey`, and enforces a unique DB constraint on `reqKey` to stop race duplicates."
        ),
        AuditPrCase(
            id = "audit_cpp_dangling_ref",
            prNumber = "PR #406",
            language = "C++",
            title = "Return greeting string reference",
            spec = "Build and return a formatted greeting without extra copies.",
            pillar = PrinciplePillar.CALL_STACK,
            codeLines = listOf(
                "const std::string& greet(const std::string& name) {",
                "    std::string msg = \"Hi \" + name;",
                "    return msg;",
                "}"
            ),
            isCleanCode = false,
            buggyLineIndex = 2,
            postMortem = "Dangling stack reference! `msg` lives in `greet`'s stack frame and is destroyed the instant `greet` returns. Return `std::string` by value (RVO/move avoids copies)."
        ),
        AuditPrCase(
            id = "audit_js_stale_closure",
            prNumber = "PR #407",
            language = "JAVASCRIPT",
            title = "Schedule delayed index logs 0, 1, 2",
            spec = "Print 0, then 1, then 2 after 100ms.",
            pillar = PrinciplePillar.CONCURRENCY,
            codeLines = listOf(
                "for (var i = 0; i < 3; i++) {",
                "  setTimeout(() => console.log(i), 100);",
                "}"
            ),
            isCleanCode = false,
            buggyLineIndex = 0,
            postMortem = "`var` is function-scoped, so all 3 timer callbacks close over the SAME variable `i`, logging `3, 3, 3` after the loop finishes! Use block-scoped `let i = 0`."
        ),
        AuditPrCase(
            id = "audit_sql_bounds",
            prNumber = "PR #408",
            language = "KOTLIN",
            title = "Calculate average score safely",
            spec = "Return 0.0 when scores list is empty, else exact double mean.",
            pillar = PrinciplePillar.AI_CODE_AUDIT,
            codeLines = listOf(
                "fun avgScore(scores: List<Int>): Double {",
                "    if (scores.isEmpty()) return 0.0",
                "    return (scores.sum() / scores.size).toDouble()",
                "}"
            ),
            isCleanCode = false,
            buggyLineIndex = 2,
            postMortem = "Silent integer division truncation! `scores.sum() / scores.size` performs Int division BEFORE `.toDouble()`, turning `5 / 2` into `2.0` instead of `2.5`. Cast numerator first."
        )
    )
}

@Composable
fun AiCodeAuditArenaScreen(
    bestAuditStreak: Int,
    onExit: () -> Unit,
    onComplete: (reviewedCount: Int, bestStreakInRun: Int, earnedXp: Long) -> Unit
) {
    BackHandler { onExit() }

    val cases = remember { AuditArenaCatalog.allCases.shuffled().take(5) }
    var index by remember { mutableIntStateOf(0) }
    var selectedLine by remember(index) { mutableIntStateOf(-1) }
    var streak by remember { mutableIntStateOf(0) }
    var bestRunStreak by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var verdictCorrect by remember(index) { mutableStateOf<Boolean?>(null) }
    var verdictHeadline by remember(index) { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }

    if (finished || index >= cases.size) {
        val accuracy = (correctCount * 100) / cases.size.coerceAtLeast(1)
        val earnedXp = (25L + correctCount * 15L + bestRunStreak * 5L)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = "Audit complete",
                    tint = SuccessMint,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Audit Shift Complete!",
                    style = MaterialTheme.typography.displayLarge,
                    color = CobaltPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "$correctCount/${cases.size} PRs accurately judged ($accuracy%) · Peak Streak: $bestRunStreak",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "You caught subtle hallucinations AND approved clean invariants — true AI-era engineering judgment.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Tactile3DButton(
                    text = "CLAIM +$earnedXp XP",
                    containerColor = SuccessMint,
                    shadowColor = SuccessMintShadow,
                    onClick = {
                        ArcadeSoundEngine.play(SoundCue.BOSS_VICTORY)
                        onComplete(cases.size, bestRunStreak, earnedXp)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "audit_claim_xp_btn"
                )
            }
        }
        return
    }

    val pr = cases[index]
    val locked = verdictCorrect != null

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
            // Top Bar
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onExit,
                                modifier = Modifier.testTag("audit_close_btn")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close Audit Arena")
                            }
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "AI-Code Audit Arena",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "PR ${index + 1}/${cases.size} · Best Streak: ${maxOf(bestAuditStreak, bestRunStreak)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AmberGold.copy(alpha = 0.16f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Audit streak",
                                    tint = AmberGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "$streak",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AmberGold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (index + 1).toFloat() / cases.size.toFloat() },
                        color = CobaltPrimary,
                        trackColor = MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }

            // PR Review Canvas
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CobaltPrimary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${pr.prNumber} · ${pr.language}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CobaltPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    PrinciplePillarChip(pillar = pr.pillar)
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = pr.title,
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Spec: ${pr.spec}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(14.dp))

                // Interactive Diff-Style Code Inspector
                Surface(
                    shape = RoundedCornerShape(18.dp),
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
                                imageVector = Icons.Default.GppBad,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "TAP A BUGGY LINE TO REJECT, OR APPROVE IF SOUND",
                                style = MaterialTheme.typography.labelSmall,
                                color = CloudMuted
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        pr.codeLines.forEachIndexed { lineIdx, line ->
                            val isSelected = selectedLine == lineIdx
                            val rowBg = when {
                                locked && !pr.isCleanCode && lineIdx == pr.buggyLineIndex -> SuccessMint.copy(alpha = 0.28f)
                                locked && isSelected && (pr.isCleanCode || lineIdx != pr.buggyLineIndex) -> CodeBugHighlight
                                isSelected -> CodeSelectedHighlight
                                else -> Color.Transparent
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(rowBg)
                                    .testTag("audit_line_$lineIdx")
                                    .clickable(enabled = !locked) {
                                        selectedLine = if (selectedLine == lineIdx) -1 else lineIdx
                                    }
                                    .heightIn(min = 44.dp)
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${lineIdx + 1}",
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
                Spacer(Modifier.height(16.dp))
            }

            // Bottom Action / Post-Mortem Drawer
            if (!locked) {
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Tactile3DButton(
                            text = if (selectedLine >= 0) "REJECT PR · FLAG LINE ${selectedLine + 1}" else "TAP A LINE TO REJECT BUG",
                            enabled = selectedLine >= 0,
                            containerColor = CobaltPrimary,
                            shadowColor = CobaltShadow,
                            height = 50.dp,
                            onClick = {
                                val right = !pr.isCleanCode && selectedLine == pr.buggyLineIndex
                                if (right) {
                                    correctCount += 1
                                    streak += 1
                                    bestRunStreak = maxOf(bestRunStreak, streak)
                                    verdictHeadline = "Bug Caught on Line ${pr.buggyLineIndex + 1}!"
                                    ArcadeSoundEngine.play(if (streak >= 2) SoundCue.COMBO_UP else SoundCue.CORRECT, streak)
                                } else {
                                    streak = 0
                                    verdictHeadline = if (pr.isCleanCode) {
                                        "False Alarm — This PR Was Clean!"
                                    } else {
                                        "Missed — Bug Was on Line ${pr.buggyLineIndex + 1}"
                                    }
                                    ArcadeSoundEngine.play(SoundCue.WRONG)
                                }
                                verdictCorrect = right
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "audit_reject_btn"
                        )

                        Tactile3DButton(
                            text = "APPROVE PR (SOUND CODE)",
                            containerColor = SuccessMint,
                            shadowColor = SuccessMintShadow,
                            height = 48.dp,
                            onClick = {
                                val right = pr.isCleanCode
                                if (right) {
                                    correctCount += 1
                                    streak += 1
                                    bestRunStreak = maxOf(bestRunStreak, streak)
                                    verdictHeadline = "Clean PR Approved!"
                                    ArcadeSoundEngine.play(if (streak >= 2) SoundCue.COMBO_UP else SoundCue.CORRECT, streak)
                                } else {
                                    streak = 0
                                    verdictHeadline = "Bug Slipped to Prod (Line ${pr.buggyLineIndex + 1})!"
                                    ArcadeSoundEngine.play(SoundCue.WRONG)
                                }
                                verdictCorrect = right
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "audit_approve_btn"
                        )
                    }
                }
            } else {
                val ok = verdictCorrect == true
                AnimatedVisibility(visible = true, enter = slideInVertically { it / 2 }) {
                    Surface(
                        color = if (ok) SuccessMintSoft else CoralSoft,
                        border = BorderStroke(2.dp, if (ok) SuccessMint else CoralError),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.Error,
                                    contentDescription = null,
                                    tint = if (ok) SuccessMintDark else CoralShadow,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = verdictHeadline,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (ok) SuccessMintDark else CoralShadow
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = pr.postMortem,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (ok) SuccessMintDark else CoralShadow
                            )
                            Spacer(Modifier.height(14.dp))
                            Tactile3DButton(
                                text = if (index + 1 >= cases.size) "FINISH AUDIT SHIFT" else "NEXT PR",
                                containerColor = if (ok) SuccessMint else CoralError,
                                shadowColor = if (ok) SuccessMintShadow else CoralShadow,
                                onClick = {
                                    if (index + 1 >= cases.size) {
                                        finished = true
                                    } else {
                                        index += 1
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "audit_next_btn"
                            )
                        }
                    }
                }
            }
        }
    }
}
