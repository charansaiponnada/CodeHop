package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.Tactile3DButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CloudMuted
import com.example.ui.theme.CloudText
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeBgElevated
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

data class TraceCell(
    val label: String,
    val value: String,
    val subTag: String = "",
    val state: CellState = CellState.NORMAL
)

enum class CellState {
    NORMAL,
    ACTIVE,
    ELIMINATED,
    TARGET,
    SHIFTED
}

data class MachineStep(
    val headline: String,
    val invariantNote: String,
    val expression: String,
    val cells: List<TraceCell>,
    val registers: List<Pair<String, String>>
)

data class MachineSimulation(
    val id: String,
    val title: String,
    val shortTab: String,
    val pillar: String,
    val accent: Color,
    val aiEraLesson: String,
    val steps: List<MachineStep>
)

private object MachineSimulations {
    val all: List<MachineSimulation> = listOf(
        MachineSimulation(
            id = "sim_ram",
            title = "Contiguous RAM & Array Cost",
            shortTab = "RAM Layout",
            pillar = "MEMORY LAYOUT",
            accent = EmeraldPrimary,
            aiEraLesson = "Arrays are O(1) to index because RAM is a flat byte tape — but inserting at index 0 forces n physical shifts.",
            steps = listOf(
                MachineStep(
                    headline = "Step 1 · Contiguous Allocation",
                    invariantNote = "4-byte int32 elements sit back-to-back starting at 0x1000.",
                    expression = "int32 arr[4] = [10, 20, 30, 40]",
                    cells = listOf(
                        TraceCell("0x1000", "10", "i=0"),
                        TraceCell("0x1004", "20", "i=1"),
                        TraceCell("0x1008", "30", "i=2"),
                        TraceCell("0x100C", "40", "i=3")
                    ),
                    registers = listOf("base" to "0x1000", "stride" to "4 bytes", "cost" to "O(1)")
                ),
                MachineStep(
                    headline = "Step 2 · Direct O(1) Jump to arr[3]",
                    invariantNote = "CPU computes 0x1000 + 3 * 4 = 0x100C in ONE clock cycle. Zero loop!",
                    expression = "addr(arr[3]) = 0x1000 + 3 * 4 = 0x100C",
                    cells = listOf(
                        TraceCell("0x1000", "10", "i=0"),
                        TraceCell("0x1004", "20", "i=1"),
                        TraceCell("0x1008", "30", "i=2"),
                        TraceCell("0x100C", "40", "HIT!", CellState.TARGET)
                    ),
                    registers = listOf("addr" to "0x100C", "hops" to "1", "cost" to "O(1)")
                ),
                MachineStep(
                    headline = "Step 3 · Why insert(0, 99) Costs O(n)",
                    invariantNote = "To open slot 0x1000, every existing item must physically shift right by +4 bytes.",
                    expression = "shift(3->4), shift(2->3), shift(1->2), shift(0->1)",
                    cells = listOf(
                        TraceCell("0x1000", "99", "NEW", CellState.ACTIVE),
                        TraceCell("0x1004", "10", "→", CellState.SHIFTED),
                        TraceCell("0x1008", "20", "→", CellState.SHIFTED),
                        TraceCell("0x100C", "30", "→", CellState.SHIFTED)
                    ),
                    registers = listOf("writes" to "n+1", "cache" to "hot", "cost" to "O(n)")
                )
            )
        ),
        MachineSimulation(
            id = "sim_bsearch",
            title = "Binary Search Invariant Halving",
            shortTab = "Binary Search",
            pillar = "LOOP INVARIANT",
            accent = CobaltPrimary,
            aiEraLesson = "Every iteration shrinks [lo, hi] by half. Using lo + (hi - lo)/2 prevents 32-bit overflow bugs that AI snippets often ignore.",
            steps = listOf(
                MachineStep(
                    headline = "Step 1 · Initialize Search Space [0..6]",
                    invariantNote = "Invariant: if target 23 exists, it MUST live inside [lo, hi].",
                    expression = "target = 23  |  mid = 0 + (6 - 0) / 2 = 3",
                    cells = listOf(
                        TraceCell("0", "4", "lo", CellState.NORMAL),
                        TraceCell("1", "8", "", CellState.NORMAL),
                        TraceCell("2", "15", "", CellState.NORMAL),
                        TraceCell("3", "16", "mid", CellState.ACTIVE),
                        TraceCell("4", "23", "", CellState.NORMAL),
                        TraceCell("5", "42", "hi", CellState.NORMAL)
                    ),
                    registers = listOf("lo" to "0", "mid" to "3 (16)", "hi" to "5")
                ),
                MachineStep(
                    headline = "Step 2 · Eliminate Left Half Forever",
                    invariantNote = "16 < 23 and array is monotonic -> indices 0..3 can NEVER hold 23. Set lo = mid + 1.",
                    expression = "lo = 3 + 1 = 4  |  mid = 4 + (5 - 4) / 2 = 4",
                    cells = listOf(
                        TraceCell("0", "4", "✗", CellState.ELIMINATED),
                        TraceCell("1", "8", "✗", CellState.ELIMINATED),
                        TraceCell("2", "15", "✗", CellState.ELIMINATED),
                        TraceCell("3", "16", "✗", CellState.ELIMINATED),
                        TraceCell("4", "23", "lo/mid", CellState.TARGET),
                        TraceCell("5", "42", "hi", CellState.NORMAL)
                    ),
                    registers = listOf("lo" to "4", "mid" to "4 (23)", "steps" to "2")
                ),
                MachineStep(
                    headline = "Step 3 · Proof of Termination",
                    invariantNote = "a[4] == 23 found in 2 probes! Even for 1,000,000 items, halving guarantees <= 20 steps.",
                    expression = "return 4  // O(log n) verified",
                    cells = listOf(
                        TraceCell("0", "4", "✗", CellState.ELIMINATED),
                        TraceCell("1", "8", "✗", CellState.ELIMINATED),
                        TraceCell("2", "15", "✗", CellState.ELIMINATED),
                        TraceCell("3", "16", "✗", CellState.ELIMINATED),
                        TraceCell("4", "23", "FOUND", CellState.TARGET),
                        TraceCell("5", "42", "✗", CellState.ELIMINATED)
                    ),
                    registers = listOf("result" to "idx 4", "probes" to "2", "bound" to "O(log n)")
                )
            )
        ),
        MachineSimulation(
            id = "sim_stack",
            title = "Call Stack & Recursion Frames",
            shortTab = "Call Stack",
            pillar = "CALL STACK",
            accent = VioletPrimary,
            aiEraLesson = "Recursion isn't magic — each call allocates a real stack frame in RAM. Missing a base case or skewed trees trigger StackOverflowError.",
            steps = listOf(
                MachineStep(
                    headline = "Step 1 · Push Root Frame",
                    invariantNote = "Calling fact(3) pushes a stack frame holding n=3 and waits for fact(2).",
                    expression = "push frame: fact(3) -> needs 3 * fact(2)",
                    cells = listOf(
                        TraceCell("FRAME 1", "fact(3)", "waiting", CellState.ACTIVE)
                    ),
                    registers = listOf("depth" to "1", "n" to "3", "space" to "O(n)")
                ),
                MachineStep(
                    headline = "Step 2 · Stack Grows Down to Base Case",
                    invariantNote = "fact(2) calls fact(1). Stack now holds 3 live activation records simultaneously.",
                    expression = "fact(1) hits base case -> returns 1",
                    cells = listOf(
                        TraceCell("FRAME 3", "fact(1)", "RET 1", CellState.TARGET),
                        TraceCell("FRAME 2", "fact(2)", "2 * ?", CellState.NORMAL),
                        TraceCell("FRAME 1", "fact(3)", "3 * ?", CellState.NORMAL)
                    ),
                    registers = listOf("depth" to "3", "base" to "hit!", "return" to "1")
                ),
                MachineStep(
                    headline = "Step 3 · LIFO Unwind Resolves Result",
                    invariantNote = "Frames pop top-down: fact(2)=2*1=2, then fact(3)=3*2=6. Memory is freed automatically!",
                    expression = "pop fact(1)=1 -> pop fact(2)=2 -> fact(3)=6",
                    cells = listOf(
                        TraceCell("RESULT", "6", "UNWOUND", CellState.TARGET)
                    ),
                    registers = listOf("depth" to "0", "result" to "6", "leaked" to "0 bytes")
                )
            )
        ),
        MachineSimulation(
            id = "sim_eventloop",
            title = "Event Loop: Microtasks vs Timers",
            shortTab = "Event Loop",
            pillar = "CONCURRENCY",
            accent = FocusTeal,
            aiEraLesson = "Async race bugs happen when developers guess execution order. The engine ALWAYS drains Call Stack -> ALL Microtasks -> 1 Macrotask.",
            steps = listOf(
                MachineStep(
                    headline = "Step 1 · Synchronous Stack Runs First",
                    invariantNote = "setTimeout schedules Macrotask 'A'; Promise schedules Microtask 'B'; log('C') executes immediately.",
                    expression = "Stack: log('C')  |  Micro: ['B']  |  Macro: ['A']",
                    cells = listOf(
                        TraceCell("STACK", "log('C')", "RUNS #1", CellState.TARGET),
                        TraceCell("MICRO", "then('B')", "queued", CellState.ACTIVE),
                        TraceCell("MACRO", "timer('A')", "waiting", CellState.NORMAL)
                    ),
                    registers = listOf("output" to "C", "micro" to "1", "macro" to "1")
                ),
                MachineStep(
                    headline = "Step 2 · Drain Microtask Queue Completely",
                    invariantNote = "Before ANY timer fires, the engine drains every resolved Promise microtask.",
                    expression = "Dequeue Microtask -> log('B')",
                    cells = listOf(
                        TraceCell("STACK", "empty", "ready", CellState.ELIMINATED),
                        TraceCell("MICRO", "then('B')", "RUNS #2", CellState.TARGET),
                        TraceCell("MACRO", "timer('A')", "still waiting", CellState.NORMAL)
                    ),
                    registers = listOf("output" to "C, B", "micro" to "0", "macro" to "1")
                ),
                MachineStep(
                    headline = "Step 3 · Pick Next Macrotask Timer",
                    invariantNote = "Only after Microtasks are empty does setTimeout(0) run! Final log: C, B, A.",
                    expression = "Dequeue Macrotask -> log('A')",
                    cells = listOf(
                        TraceCell("STACK", "empty", "done", CellState.ELIMINATED),
                        TraceCell("MICRO", "empty", "done", CellState.ELIMINATED),
                        TraceCell("MACRO", "timer('A')", "RUNS #3", CellState.TARGET)
                    ),
                    registers = listOf("output" to "C, B, A", "order" to "Proven", "races" to "0")
                )
            )
        ),
        MachineSimulation(
            id = "sim_window",
            title = "Sliding Window Monotonic Proof",
            shortTab = "Sliding Window",
            pillar = "TIME-SPACE",
            accent = AmberGold,
            aiEraLesson = "Why isn't a `while` inside a `for` loop O(n^2)? Because `left` ONLY moves forward — total pointer steps <= 2n = O(n)!",
            steps = listOf(
                MachineStep(
                    headline = "Step 1 · Expand Right Until Limit Exceeded",
                    invariantNote = "Goal: longest subarray with sum <= 7. Expand R across [2, 3, 4] -> sum = 9 > 7.",
                    expression = "L=0, R=2  |  window=[2, 3, 4]  |  sum=9 (> 7)",
                    cells = listOf(
                        TraceCell("0", "2", "L", CellState.ACTIVE),
                        TraceCell("1", "3", "in", CellState.ACTIVE),
                        TraceCell("2", "4", "R", CellState.SHIFTED),
                        TraceCell("3", "1", "", CellState.NORMAL)
                    ),
                    registers = listOf("sum" to "9 (>7)", "L..R" to "0..2", "best" to "2")
                ),
                MachineStep(
                    headline = "Step 2 · Shrink Left to Restore Invariant",
                    invariantNote = "Subtract nums[L] (2) and advance L -> 1. Window [3, 4] has sum = 7 <= 7! Valid again.",
                    expression = "sum -= 2 -> 7  |  L=1, R=2  |  valid!",
                    cells = listOf(
                        TraceCell("0", "2", "out", CellState.ELIMINATED),
                        TraceCell("1", "3", "L", CellState.TARGET),
                        TraceCell("2", "4", "R", CellState.TARGET),
                        TraceCell("3", "1", "", CellState.NORMAL)
                    ),
                    registers = listOf("sum" to "7", "L..R" to "1..2", "moves" to "3")
                ),
                MachineStep(
                    headline = "Step 3 · Amortized O(n) Guarantee",
                    invariantNote = "L never resets to 0! Each element is added once by R and removed at most once by L.",
                    expression = "Total ops <= 2 * n  =>  O(n) time, O(1) space",
                    cells = listOf(
                        TraceCell("0", "2", "✗", CellState.ELIMINATED),
                        TraceCell("1", "3", "✗", CellState.ELIMINATED),
                        TraceCell("2", "4", "L", CellState.TARGET),
                        TraceCell("3", "1", "R", CellState.TARGET)
                    ),
                    registers = listOf("sum" to "5", "best" to "2", "cost" to "O(n)")
                )
            )
        ),
        MachineSimulation(
            id = "sim_hashmap",
            title = "Hash Table Buckets & Load Factor",
            shortTab = "Hash Buckets",
            pillar = "TIME-SPACE",
            accent = SuccessMint,
            aiEraLesson = "Hash maps are O(1) ONLY when hash(key) spreads evenly across buckets — bad hashes or load > 0.75 degrade lookups toward O(n)!",
            steps = listOf(
                MachineStep(
                    headline = "Step 1 · O(1) Modulo Bucket Mapping",
                    invariantNote = "A HashMap is backed by a contiguous array of buckets. Compute idx = hash(key) % capacity.",
                    expression = "put(\"go\", 1) -> hash % 4 = 1  |  put(\"py\", 2) -> hash % 4 = 3",
                    cells = listOf(
                        TraceCell("b[0]", "empty", "", CellState.NORMAL),
                        TraceCell("b[1]", "go:1", "h%4=1", CellState.TARGET),
                        TraceCell("b[2]", "empty", "", CellState.NORMAL),
                        TraceCell("b[3]", "py:2", "h%4=3", CellState.TARGET)
                    ),
                    registers = listOf("size" to "2", "cap" to "4", "load" to "0.50")
                ),
                MachineStep(
                    headline = "Step 2 · Hash Collision Chaining",
                    invariantNote = "Different keys can land on the same bucket! \"js\" also hashes to bucket 1 -> linked chain forms.",
                    expression = "put(\"js\", 3) -> hash % 4 = 1  // COLLISION with \"go\"!",
                    cells = listOf(
                        TraceCell("b[0]", "empty", "", CellState.NORMAL),
                        TraceCell("b[1]", "go->js", "CHAIN=2", CellState.SHIFTED),
                        TraceCell("b[2]", "empty", "", CellState.NORMAL),
                        TraceCell("b[3]", "py:2", "h%4=3", CellState.ACTIVE)
                    ),
                    registers = listOf("size" to "3", "cap" to "4", "load" to "0.75")
                ),
                MachineStep(
                    headline = "Step 3 · Load > 0.75 Triggers O(n) Rehash",
                    invariantNote = "Adding a 4th key exceeds load factor 0.75 -> allocate 2x array (cap=8) and re-insert every key!",
                    expression = "resize(cap=8) -> re-hash all keys  |  Amortized O(1)!",
                    cells = listOf(
                        TraceCell("b[0..1]", "go:1", "spread", CellState.TARGET),
                        TraceCell("b[2..3]", "py:2", "spread", CellState.TARGET),
                        TraceCell("b[4..5]", "js:3", "no clash", CellState.TARGET),
                        TraceCell("b[6..7]", "rs:4", "load=0.5", CellState.ACTIVE)
                    ),
                    registers = listOf("size" to "4", "cap" to "8", "lookup" to "O(1)")
                )
            )
        ),
        MachineSimulation(
            id = "sim_cache_herd",
            title = "Cache-Aside & Thundering Herd",
            shortTab = "Cache Herd",
            pillar = "CONCURRENCY",
            accent = FocusTeal,
            aiEraLesson = "When a hot key expires without singleflight coalescing, 5,000 requests slam the DB at once. Coalesce into 1 query + add TTL jitter!",
            steps = listOf(
                MachineStep(
                    headline = "Step 1 · Hot Key Expires at t = 60.0s",
                    invariantNote = "Cache entry `user:1` hits TTL=0 while 3 concurrent callers ask for it simultaneously.",
                    expression = "GET user:1 -> MISS  (x3 concurrent callers)",
                    cells = listOf(
                        TraceCell("REQ #1", "user:1", "MISS", CellState.SHIFTED),
                        TraceCell("REQ #2", "user:1", "MISS", CellState.SHIFTED),
                        TraceCell("REQ #3", "user:1", "MISS", CellState.SHIFTED),
                        TraceCell("REDIS", "empty", "TTL=0", CellState.ELIMINATED)
                    ),
                    registers = listOf("db_qps" to "3x spike", "mode" to "naive", "risk" to "HERD!")
                ),
                MachineStep(
                    headline = "Step 2 · Singleflight Lock Coalesces Callers",
                    invariantNote = "REQ #1 acquires in-flight key lock and queries DB once. REQ #2 & #3 wait on the same future.",
                    expression = "singleflight.do(\"user:1\") -> 1 DB read, 2 waiters",
                    cells = listOf(
                        TraceCell("REQ #1", "LEADER", "DB query", CellState.TARGET),
                        TraceCell("REQ #2", "WAIT", "coalesced", CellState.ACTIVE),
                        TraceCell("REQ #3", "WAIT", "coalesced", CellState.ACTIVE),
                        TraceCell("DB", "1 read", "calm!", CellState.TARGET)
                    ),
                    registers = listOf("db_qps" to "1 query", "saved" to "67%+", "lock" to "per-key")
                ),
                MachineStep(
                    headline = "Step 3 · Repopulate Cache with TTL Jitter",
                    invariantNote = "Write `user:1` back with TTL = 60s + random(0..15s) jitter so keys never expire in lockstep.",
                    expression = "cache.set(\"user:1\", row, ttl = 60 + rand(15))",
                    cells = listOf(
                        TraceCell("REQ #1", "200 OK", "served", CellState.TARGET),
                        TraceCell("REQ #2", "200 OK", "shared", CellState.TARGET),
                        TraceCell("REQ #3", "200 OK", "shared", CellState.TARGET),
                        TraceCell("REDIS", "HOT", "TTL=68s", CellState.TARGET)
                    ),
                    registers = listOf("latency" to "1ms", "db_load" to "0", "status" to "SAFE")
                )
            )
        ),
        MachineSimulation(
            id = "sim_rate_limit",
            title = "Token Bucket Rate Limiter",
            shortTab = "Rate Limit",
            pillar = "TIME-SPACE",
            accent = CobaltPrimary,
            aiEraLesson = "Token buckets absorb healthy micro-bursts up to bucket capacity, then return fast HTTP 429 backpressure instead of OOM crashing!",
            steps = listOf(
                MachineStep(
                    headline = "Step 1 · Full Bucket Absorbs Initial Burst",
                    invariantNote = "Capacity = 3 tokens, refill = 1/sec. A sudden burst of 3 API requests consumes all 3 tokens -> all 200 OK.",
                    expression = "tokens = 3 - 3 = 0  |  3 requests ALLOWED",
                    cells = listOf(
                        TraceCell("SLOT 1", "USED", "200 OK", CellState.TARGET),
                        TraceCell("SLOT 2", "USED", "200 OK", CellState.TARGET),
                        TraceCell("SLOT 3", "USED", "200 OK", CellState.TARGET),
                        TraceCell("REQ #4", "incoming", "t=0.1s", CellState.ACTIVE)
                    ),
                    registers = listOf("tokens" to "0 / 3", "refill" to "1/sec", "queue" to "bounded")
                ),
                MachineStep(
                    headline = "Step 2 · Empty Bucket Sheds Load Fast (429)",
                    invariantNote = "REQ #4 arrives at t=0.1s with 0 tokens left -> rejected immediately with HTTP 429 in <1ms!",
                    expression = "if (tokens < 1) return HTTP 429 Too Many Requests",
                    cells = listOf(
                        TraceCell("SLOT 1", "empty", "", CellState.ELIMINATED),
                        TraceCell("SLOT 2", "empty", "", CellState.ELIMINATED),
                        TraceCell("SLOT 3", "empty", "", CellState.ELIMINATED),
                        TraceCell("REQ #4", "429", "SHED!", CellState.SHIFTED)
                    ),
                    registers = listOf("tokens" to "0 / 3", "cpu" to "protected", "oom" to "0%")
                ),
                MachineStep(
                    headline = "Step 3 · Steady Refill Restores Capacity",
                    invariantNote = "At t=1.0s, 1 token refills (clamped at capacity=3). REQ #5 passes cleanly while protecting downstream DB.",
                    expression = "tokens = min(cap, tokens + elapsed * rate) -> 1",
                    cells = listOf(
                        TraceCell("SLOT 1", "TOKEN", "refilled", CellState.TARGET),
                        TraceCell("SLOT 2", "empty", "", CellState.NORMAL),
                        TraceCell("SLOT 3", "empty", "", CellState.NORMAL),
                        TraceCell("REQ #5", "200 OK", "passed", CellState.TARGET)
                    ),
                    registers = listOf("tokens" to "0 -> 1", "rate" to "steady", "health" to "100%")
                )
            )
        )
    )
}

@Composable
fun GroundUpLabScreen(
    onExit: () -> Unit,
    onClaimTraceXp: (xp: Long, simTitle: String) -> Unit
) {
    BackHandler { onExit() }

    var selectedSimIndex by remember { mutableIntStateOf(0) }
    var stepIndex by remember(selectedSimIndex) { mutableIntStateOf(0) }

    val sim = MachineSimulations.all[selectedSimIndex]
    val step = sim.steps[stepIndex]
    val isLastStep = stepIndex == sim.steps.lastIndex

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
                                modifier = Modifier.testTag("lab_close_btn")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close Machine Lab")
                            }
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = null,
                                tint = sim.accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "Ground-Up Machine Lab",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Step through RAM, stacks & invariants",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { stepIndex = 0 },
                            modifier = Modifier.testTag("lab_reset_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Restart trace")
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        itemsIndexed(MachineSimulations.all) { idx, item ->
                            val selected = idx == selectedSimIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) item.accent else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .testTag("sim_tab_${item.id}")
                                    .clickable { selectedSimIndex = idx }
                            ) {
                                Text(
                                    text = item.shortTab,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = sim.accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${sim.pillar} · STEP ${stepIndex + 1} OF ${sim.steps.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = sim.accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = step.headline,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = step.invariantNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Dark Interactive Machine Visualizer Canvas
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CodeBg,
                    border = BorderStroke(1.5.dp, CodeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Active Expression Bar
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CodeBgElevated,
                            border = BorderStroke(1.dp, sim.accent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = step.expression,
                                style = CodeTextStyle.copy(fontSize = 13.sp),
                                color = CloudText,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        // Visual Memory / Queue / Stack Cells
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            step.cells.forEach { cell ->
                                val (bg, border, textColor) = when (cell.state) {
                                    CellState.TARGET -> Triple(
                                        SuccessMint.copy(alpha = 0.25f),
                                        SuccessMint,
                                        SuccessMint
                                    )
                                    CellState.ACTIVE -> Triple(
                                        sim.accent.copy(alpha = 0.28f),
                                        sim.accent,
                                        CloudText
                                    )
                                    CellState.SHIFTED -> Triple(
                                        CobaltPrimary.copy(alpha = 0.25f),
                                        CobaltPrimary,
                                        CobaltPrimary
                                    )
                                    CellState.ELIMINATED -> Triple(
                                        CodeBgElevated.copy(alpha = 0.4f),
                                        CodeBorder.copy(alpha = 0.5f),
                                        CloudMuted
                                    )
                                    CellState.NORMAL -> Triple(
                                        CodeBgElevated,
                                        CodeBorder,
                                        CloudText
                                    )
                                }

                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(1.5.dp, border)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = cell.label,
                                            style = CodeTextStyle.copy(fontSize = 10.sp),
                                            color = CloudMuted,
                                            maxLines = 1
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = cell.value,
                                            style = CodeTextStyle.copy(
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = textColor,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                        if (cell.subTag.isNotEmpty()) {
                                            Spacer(Modifier.height(3.dp))
                                            Text(
                                                text = cell.subTag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (cell.state == CellState.TARGET) SuccessMint else AmberGold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Live Register Strip
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            step.registers.forEach { (k, v) ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = CodeBgElevated
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                                    ) {
                                        Text(
                                            text = k.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CloudMuted
                                        )
                                        Text(
                                            text = v,
                                            style = CodeTextStyle.copy(fontSize = 12.sp),
                                            color = FocusTeal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // AI-Era First-Principles Takeaway Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = sim.accent.copy(alpha = 0.1f),
                    border = BorderStroke(1.5.dp, sim.accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "WHY THIS MATTERS IN THE AI ERA",
                            style = MaterialTheme.typography.labelSmall,
                            color = sim.accent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = sim.aiEraLesson,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Bottom Stepper Controls
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Tactile3DButton(
                        text = "PREV",
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        enabled = stepIndex > 0,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        shadowColor = MaterialTheme.colorScheme.outlineVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        onClick = { if (stepIndex > 0) stepIndex -= 1 },
                        modifier = Modifier.weight(0.42f),
                        testTag = "lab_prev_step"
                    )
                    Tactile3DButton(
                        text = if (isLastStep) "CLAIM +20 XP" else "NEXT STEP",
                        icon = if (isLastStep) null else Icons.AutoMirrored.Filled.ArrowForward,
                        containerColor = if (isLastStep) SuccessMint else EmeraldPrimary,
                        shadowColor = if (isLastStep) SuccessMintShadow else EmeraldShadow,
                        onClick = {
                            if (isLastStep) {
                                onClaimTraceXp(20L, sim.title)
                                if (selectedSimIndex < MachineSimulations.all.lastIndex) {
                                    selectedSimIndex += 1
                                } else {
                                    onExit()
                                }
                            } else {
                                stepIndex += 1
                            }
                        },
                        modifier = Modifier.weight(0.58f),
                        testTag = "lab_next_step"
                    )
                }
            }
        }
    }
}
