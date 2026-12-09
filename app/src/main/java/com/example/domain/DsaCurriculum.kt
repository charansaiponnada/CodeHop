package com.example.domain

import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletShadow

object DsaCurriculum {

    fun buildTrack(): LearningTrack = LearningTrack(
        id = "dsa",
        name = "DSA First Principles",
        shortBadge = "DSA",
        category = TrackCategory.DSA,
        tagline = "Memory layout, loop invariants, recursion trees, and AI-era bug auditing.",
        accentColor = VioletPrimary,
        shadowColor = VioletShadow,
        units = listOf(
            buildUnit1MemoryAndHashing(),
            buildUnit2PointersAndStacks(),
            buildUnit3TreesGraphsDp()
        )
    )

    private fun buildUnit1MemoryAndHashing(): CurriculumUnit {
        val l1 = LessonNode(
            id = "dsa_u1_l1",
            trackId = "dsa",
            unitIndex = 0,
            lessonIndex = 0,
            title = "Contiguous RAM & Arrays",
            subtitle = "Why arr[i] is O(1) at the hardware level",
            topicId = "dsa_arrays_memory",
            topicName = "Contiguous Memory & O(1) Indexing",
            pillar = PrinciplePillar.MEMORY_LAYOUT,
            exercises = listOf(
                Exercise.OutputPredictor(
                    id = "ex_dsa_101",
                    trackId = "dsa",
                    lessonId = "dsa_u1_l1",
                    topicId = "dsa_arrays_memory",
                    topicName = "Contiguous Memory & O(1) Indexing",
                    pillar = PrinciplePillar.MEMORY_LAYOUT,
                    difficulty = ExerciseDifficulty.FOUNDATION,
                    prompt = "An int32 array starts at memory address 1000. What address holds arr[4]?",
                    codeSnippet = "int32 arr[6] // 4 bytes each\nbase_addr = 1000\naddr(arr[i]) = base + i * 4",
                    options = listOf("1004", "1016", "1020", "1012"),
                    correctIndex = 1,
                    firstPrincipleLaw = "First-Principle Law: Arrays achieve O(1) random access ONLY because elements sit contiguously in RAM (base + index * stride). One multiplication beats walking pointers."
                ),
                Exercise.MatchPairs(
                    id = "ex_dsa_102",
                    trackId = "dsa",
                    lessonId = "dsa_u1_l1",
                    topicId = "dsa_arrays_memory",
                    topicName = "Contiguous Memory & O(1) Indexing",
                    pillar = PrinciplePillar.TIME_SPACE,
                    difficulty = ExerciseDifficulty.FOUNDATION,
                    prompt = "Pair each array operation with its true worst-case cost.",
                    pairs = listOf(
                        "Read arr[k]" to "O(1)",
                        "Insert at index 0" to "O(n) shift",
                        "Dynamic push (amortized)" to "O(1) amortized",
                        "Linear scan" to "O(n)"
                    ),
                    firstPrincipleLaw = "First-Principle Law: Inserting at the front forces every trailing element to shift right by one slot. AI code that calls insert(0, x) inside a loop silently creates O(n^2) slowdowns."
                ),
                Exercise.BugHunter(
                    id = "ex_dsa_103",
                    trackId = "dsa",
                    lessonId = "dsa_u1_l1",
                    topicId = "dsa_arrays_memory",
                    topicName = "Contiguous Memory & O(1) Indexing",
                    pillar = PrinciplePillar.AI_CODE_AUDIT,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "AI-Code Audit: Tap the line that triggers an off-by-one out-of-bounds crash.",
                    codeLines = listOf(
                        "fun sumPairs(a: IntArray): Int {",
                        "  var total = 0",
                        "  for (i in 0 until a.size) {",
                        "    total += a[i] + a[i + 1]",
                        "  }",
                        "  return total"
                    ),
                    buggyLineIndex = 3,
                    fixSummary = "Loop must stop at `a.size - 1` before indexing `a[i + 1]`.",
                    firstPrincipleLaw = "First-Principle Law: Always check the loop invariant at the boundary `i = n - 1`. If the body accesses `i + 1`, the upper bound must be `n - 1`, never `n`."
                ),
                Exercise.CodeBuilder(
                    id = "ex_dsa_104",
                    trackId = "dsa",
                    lessonId = "dsa_u1_l1",
                    topicId = "dsa_arrays_memory",
                    topicName = "Contiguous Memory & O(1) Indexing",
                    pillar = PrinciplePillar.LOOP_INVARIANT,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Assemble the O(n) prefix-sum recurrence to answer range sums in O(1).",
                    starterContext = "// prefix[0] = 0, length = n + 1",
                    correctTokens = listOf("prefix[i + 1]", "=", "prefix[i]", "+", "nums[i]"),
                    distractorTokens = listOf("prefix[i - 1]", "*", "nums[i + 1]"),
                    firstPrincipleLaw = "First-Principle Law: Precomputing cumulative state trades O(n) space once to collapse every future range query [L, R] into `prefix[R+1] - prefix[L]` in O(1)."
                )
            )
        )

        val l2 = LessonNode(
            id = "dsa_u1_l2",
            trackId = "dsa",
            unitIndex = 0,
            lessonIndex = 1,
            title = "Hash Tables & Collisions",
            subtitle = "Turning O(n^2) nested loops into O(n) lookups",
            topicId = "dsa_hashing",
            topicName = "Hash Tables & Space-Time Tradeoffs",
            pillar = PrinciplePillar.TIME_SPACE,
            exercises = listOf(
                Exercise.FillBlank(
                    id = "ex_dsa_201",
                    trackId = "dsa",
                    lessonId = "dsa_u1_l2",
                    topicId = "dsa_hashing",
                    topicName = "Hash Tables & Space-Time Tradeoffs",
                    pillar = PrinciplePillar.TIME_SPACE,
                    difficulty = ExerciseDifficulty.FOUNDATION,
                    prompt = "Complete the Two-Sum complement check in O(1) average time.",
                    codeBeforeBlank = "val need = target - x\nif (need in ",
                    codeAfterBlank = ") return true\nseen[x] = i",
                    options = listOf("seen", "nums.sorted()", "range(target)", "0..i"),
                    correctIndex = 0,
                    firstPrincipleLaw = "First-Principle Law: Whenever you see nested loops searching for a partner value, ask: 'Can a hash map remember what I already walked past?' That trades O(n) RAM to cut O(n^2) to O(n)."
                ),
                Exercise.BugHunter(
                    id = "ex_dsa_202",
                    trackId = "dsa",
                    lessonId = "dsa_u1_l2",
                    topicId = "dsa_hashing",
                    topicName = "Hash Tables & Space-Time Tradeoffs",
                    pillar = PrinciplePillar.AI_CODE_AUDIT,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "AI-Code Audit: Tap the line that lets Two-Sum reuse the exact same element twice.",
                    codeLines = listOf(
                        "val seen = HashMap<Int, Int>()",
                        "for ((i, x) in nums.withIndex()) {",
                        "  seen[x] = i",
                        "  val need = target - x",
                        "  if (seen.containsKey(need)) return true",
                        "}"
                    ),
                    buggyLineIndex = 2,
                    fixSummary = "Insert `seen[x] = i` AFTER checking `seen.containsKey(need)`.",
                    firstPrincipleLaw = "First-Principle Law: Order of state mutation matters! Inserting before querying breaks the invariant that `seen` only contains strictly earlier indices `j < i`."
                ),
                Exercise.OutputPredictor(
                    id = "ex_dsa_203",
                    trackId = "dsa",
                    lessonId = "dsa_u1_l2",
                    topicId = "dsa_hashing",
                    topicName = "Hash Tables & Space-Time Tradeoffs",
                    pillar = PrinciplePillar.MEMORY_LAYOUT,
                    difficulty = ExerciseDifficulty.DEEP,
                    prompt = "If every key hashes to the exact same bucket (collision flood), what is lookup complexity?",
                    codeSnippet = "bucket = hash(key) % capacity\n// All n keys land in bucket 0",
                    options = listOf("O(1)", "O(log n)", "O(n)", "O(n log n)"),
                    correctIndex = 2,
                    firstPrincipleLaw = "First-Principle Law: Hash tables are O(1) ONLY in expected time when the hash function distributes keys uniformly and load factor stays bounded. Adversarial collisions degrade chains to O(n)."
                )
            )
        )

        return CurriculumUnit(
            id = "dsa_unit_1",
            unitIndex = 0,
            title = "Unit 1 · Memory & Hashing",
            principleFocus = "Contiguous RAM & Space-Time Laws",
            accentColor = VioletPrimary,
            shadowColor = VioletShadow,
            lessons = listOf(l1, l2)
        )
    }

    private fun buildUnit2PointersAndStacks(): CurriculumUnit {
        val l1 = LessonNode(
            id = "dsa_u2_l1",
            trackId = "dsa",
            unitIndex = 1,
            lessonIndex = 0,
            title = "Binary Search & Two Pointers",
            subtitle = "Eliminating half the search space with tight invariants",
            topicId = "dsa_binary_search",
            topicName = "Binary Search Invariants",
            pillar = PrinciplePillar.LOOP_INVARIANT,
            exercises = listOf(
                Exercise.BugHunter(
                    id = "ex_dsa_301",
                    trackId = "dsa",
                    lessonId = "dsa_u2_l1",
                    topicId = "dsa_binary_search",
                    topicName = "Binary Search Invariants",
                    pillar = PrinciplePillar.AI_CODE_AUDIT,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "AI-Code Audit: Tap the line that risks 32-bit signed integer overflow on large arrays.",
                    codeLines = listOf(
                        "int lo = 0, hi = n - 1;",
                        "while (lo <= hi) {",
                        "  int mid = (lo + hi) / 2;",
                        "  if (a[mid] == target) return mid;",
                        "  if (a[mid] < target) lo = mid + 1;",
                        "  else hi = mid - 1;"
                    ),
                    buggyLineIndex = 2,
                    fixSummary = "Use `lo + (hi - lo) / 2` so the sum never overflows INT_MAX.",
                    firstPrincipleLaw = "First-Principle Law: Fixed-width integers wrap around silently at 2^31 - 1. Computing `lo + (hi - lo) / 2` stays mathematically identical while guaranteeing zero overflow."
                ),
                Exercise.CodeBuilder(
                    id = "ex_dsa_302",
                    trackId = "dsa",
                    lessonId = "dsa_u2_l1",
                    topicId = "dsa_binary_search",
                    topicName = "Binary Search Invariants",
                    pillar = PrinciplePillar.LOOP_INVARIANT,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Build the overflow-safe midpoint formula.",
                    starterContext = "// Given lo <= hi",
                    correctTokens = listOf("val mid", "=", "lo", "+", "(hi - lo) / 2"),
                    distractorTokens = listOf("(lo + hi)", "*", "hi + lo"),
                    firstPrincipleLaw = "First-Principle Law: Every binary search step must strictly shrink the interval `[lo, hi]` so termination is mathematically guaranteed in <= log2(n) + 1 steps."
                ),
                Exercise.OutputPredictor(
                    id = "ex_dsa_303",
                    trackId = "dsa",
                    lessonId = "dsa_u2_l1",
                    topicId = "dsa_binary_search",
                    topicName = "Binary Search Invariants",
                    pillar = PrinciplePillar.TIME_SPACE,
                    difficulty = ExerciseDifficulty.FOUNDATION,
                    prompt = "At most how many comparisons does binary search need on 1,000,000 sorted items?",
                    codeSnippet = "n = 1_000_000\n// Each step halves n: 2^20 = 1,048,576",
                    options = listOf("20", "1,000", "500,000", "100"),
                    correctIndex = 0,
                    firstPrincipleLaw = "First-Principle Law: Halving a search space scales logarithmically. 2^20 > 1 million, so monotonic data turns a million checks into just 20."
                )
            )
        )

        val l2 = LessonNode(
            id = "dsa_u2_l2",
            trackId = "dsa",
            unitIndex = 1,
            lessonIndex = 1,
            title = "Sliding Window & Call Stack",
            subtitle = "Amortized O(n) movement and LIFO stack frames",
            topicId = "dsa_sliding_window",
            topicName = "Monotonic Sliding Window & Stacks",
            pillar = PrinciplePillar.CALL_STACK,
            exercises = listOf(
                Exercise.FillBlank(
                    id = "ex_dsa_401",
                    trackId = "dsa",
                    lessonId = "dsa_u2_l2",
                    topicId = "dsa_sliding_window",
                    topicName = "Monotonic Sliding Window & Stacks",
                    pillar = PrinciplePillar.LOOP_INVARIANT,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Shrink the sliding window whenever the constraint breaks.",
                    codeBeforeBlank = "while (windowSum > k) {\n  windowSum -= nums[left]\n  ",
                    codeAfterBlank = "\n}",
                    options = listOf("left++", "right--", "left = 0", "break"),
                    correctIndex = 0,
                    firstPrincipleLaw = "First-Principle Law: Even with a nested `while`, if `left` and `right` only move forward, each index enters and leaves the window at most once — proving O(2n) = O(n) total work!"
                ),
                Exercise.MatchPairs(
                    id = "ex_dsa_402",
                    trackId = "dsa",
                    lessonId = "dsa_u2_l2",
                    topicId = "dsa_sliding_window",
                    topicName = "Monotonic Sliding Window & Stacks",
                    pillar = PrinciplePillar.CALL_STACK,
                    difficulty = ExerciseDifficulty.FOUNDATION,
                    prompt = "Match each linear structure to its core invariant.",
                    pairs = listOf(
                        "Stack (LIFO)" to "Nested brackets & DFS",
                        "Queue (FIFO)" to "Level-order BFS",
                        "Monotonic Stack" to "Next greater element O(n)",
                        "Min-Heap" to "Top-K in O(n log k)"
                    ),
                    firstPrincipleLaw = "First-Principle Law: Choosing a data structure means choosing which operation must be O(1) or O(log n) — never default to sorting when a stack or heap preserves the invariant."
                ),
                Exercise.BugHunter(
                    id = "ex_dsa_403",
                    trackId = "dsa",
                    lessonId = "dsa_u2_l2",
                    topicId = "dsa_sliding_window",
                    topicName = "Monotonic Sliding Window & Stacks",
                    pillar = PrinciplePillar.AI_CODE_AUDIT,
                    difficulty = ExerciseDifficulty.DEEP,
                    prompt = "AI-Code Audit: Tap the line that crashes with EmptyStackException on input \")(\".",
                    codeLines = listOf(
                        "val st = ArrayDeque<Char>()",
                        "for (ch in s) {",
                        "  if (ch == '(') st.addLast(ch)",
                        "  else if (st.removeLast() != '(') return false",
                        "}",
                        "return st.isEmpty()"
                    ),
                    buggyLineIndex = 3,
                    fixSummary = "Check `if (st.isEmpty()) return false` before calling `removeLast()`.",
                    firstPrincipleLaw = "First-Principle Law: Always guard preconditions before popping. A closing delimiter with an empty stack is a base-case violation, not an exception."
                )
            )
        )

        return CurriculumUnit(
            id = "dsa_unit_2",
            unitIndex = 1,
            title = "Unit 2 · Invariants & Windows",
            principleFocus = "Monotonicity & LIFO/FIFO Proofs",
            accentColor = CobaltPrimary,
            shadowColor = CobaltShadow,
            lessons = listOf(l1, l2)
        )
    }

    private fun buildUnit3TreesGraphsDp(): CurriculumUnit {
        val l1 = LessonNode(
            id = "dsa_u3_l1",
            trackId = "dsa",
            unitIndex = 2,
            lessonIndex = 0,
            title = "Trees, BFS & Graph Cycles",
            subtitle = "Shortest paths, visited sets, and recursion stack depth",
            topicId = "dsa_graphs_trees",
            topicName = "BFS Shortest Path & Visited Invariants",
            pillar = PrinciplePillar.CALL_STACK,
            exercises = listOf(
                Exercise.BugHunter(
                    id = "ex_dsa_501",
                    trackId = "dsa",
                    lessonId = "dsa_u3_l1",
                    topicId = "dsa_graphs_trees",
                    topicName = "BFS Shortest Path & Visited Invariants",
                    pillar = PrinciplePillar.AI_CODE_AUDIT,
                    difficulty = ExerciseDifficulty.DEEP,
                    prompt = "AI-Code Audit: Tap the line where BFS causes duplicate queue explosions on dense graphs.",
                    codeLines = listOf(
                        "val q = ArrayDeque(listOf(start))",
                        "while (q.isNotEmpty()) {",
                        "  val u = q.removeFirst()",
                        "  visited.add(u)",
                        "  for (v in adj[u]) if (v !in visited) q.addLast(v)",
                        "}"
                    ),
                    buggyLineIndex = 3,
                    fixSummary = "Mark nodes visited WHEN ENQUEUEING, not when dequeuing!",
                    firstPrincipleLaw = "First-Principle Law: Marking visited on dequeue lets the same vertex be queued by multiple neighbors before it's popped — blowing up memory from O(V) to O(E)."
                ),
                Exercise.OutputPredictor(
                    id = "ex_dsa_502",
                    trackId = "dsa",
                    lessonId = "dsa_u3_l1",
                    topicId = "dsa_graphs_trees",
                    topicName = "BFS Shortest Path & Visited Invariants",
                    pillar = PrinciplePillar.TIME_SPACE,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Why does unweighted BFS guarantee the shortest path in edges?",
                    codeSnippet = "// Queue processes distance 0, then all dist 1,\n// then all dist 2...",
                    options = listOf(
                        "FIFO expands nodes in non-decreasing layer order",
                        "It sorts edges by weight first",
                        "It backtracks using the call stack",
                        "It visits every path twice"
                    ),
                    correctIndex = 0,
                    firstPrincipleLaw = "First-Principle Law: A FIFO queue preserves layer monotonicity — the very first time BFS discovers a node, no shorter edge-count path can exist."
                ),
                Exercise.CodeBuilder(
                    id = "ex_dsa_503",
                    trackId = "dsa",
                    lessonId = "dsa_u3_l1",
                    topicId = "dsa_graphs_trees",
                    topicName = "BFS Shortest Path & Visited Invariants",
                    pillar = PrinciplePillar.CALL_STACK,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Build the recursive binary tree height recurrence.",
                    starterContext = "fun height(node: Node?): Int {\n  if (node == null) return 0",
                    correctTokens = listOf("return 1 +", "maxOf(", "height(node.left),", "height(node.right))"),
                    distractorTokens = listOf("minOf(", "height(node)", "0 +"),
                    firstPrincipleLaw = "First-Principle Law: Every tree recursion has two contracts: a clean base case (`null -> 0`) and combining child sub-solutions strictly smaller than the parent."
                )
            )
        )

        val l2 = LessonNode(
            id = "dsa_u3_l2",
            trackId = "dsa",
            unitIndex = 2,
            lessonIndex = 1,
            title = "Dynamic Programming Laws",
            subtitle = "Overlapping subproblems & collapsing O(2^n) to O(n)",
            topicId = "dsa_dp",
            topicName = "State Transitions & Memoization",
            pillar = PrinciplePillar.TIME_SPACE,
            exercises = listOf(
                Exercise.OutputPredictor(
                    id = "ex_dsa_601",
                    trackId = "dsa",
                    lessonId = "dsa_u3_l2",
                    topicId = "dsa_dp",
                    topicName = "State Transitions & Memoization",
                    pillar = PrinciplePillar.TIME_SPACE,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Naive `fib(n) = fib(n-1) + fib(n-2)` runs in O(2^n). What drops it to O(n) time & O(1) space?",
                    codeSnippet = "var prev2 = 0; var prev1 = 1\n// Transition depends only on last 2 states",
                    options = listOf(
                        "Rolling two variables (prev1, prev2)",
                        "Sorting the recursion tree",
                        "Using a HashSet of inputs",
                        "Adding a binary search"
                    ),
                    correctIndex = 0,
                    firstPrincipleLaw = "First-Principle Law: DP is just DAG shortest/longest path over states. If state `i` only reads `i-1` and `i-2`, you can compress O(n) table space down to O(1) registers!"
                ),
                Exercise.FillBlank(
                    id = "ex_dsa_602",
                    trackId = "dsa",
                    lessonId = "dsa_u3_l2",
                    topicId = "dsa_dp",
                    topicName = "State Transitions & Memoization",
                    pillar = PrinciplePillar.LOOP_INVARIANT,
                    difficulty = ExerciseDifficulty.DEEP,
                    prompt = "Complete the House Robber DP transition (cannot rob adjacent houses).",
                    codeBeforeBlank = "dp[i] = maxOf(dp[i - 1], ",
                    codeAfterBlank = ")",
                    options = listOf(
                        "dp[i - 2] + nums[i]",
                        "dp[i - 1] + nums[i]",
                        "nums[i] + nums[i - 1]",
                        "dp[0] + nums[i]"
                    ),
                    correctIndex = 0,
                    firstPrincipleLaw = "First-Principle Law: Every DP equation is a choice at state `i`: skip `i` (`dp[i-1]`) or take `i` and jump back past the conflict (`dp[i-2] + nums[i]`)."
                ),
                Exercise.MatchPairs(
                    id = "ex_dsa_603",
                    trackId = "dsa",
                    lessonId = "dsa_u3_l2",
                    topicId = "dsa_dp",
                    topicName = "State Transitions & Memoization",
                    pillar = PrinciplePillar.TIME_SPACE,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Pair each algorithmic paradigm with its defining condition.",
                    pairs = listOf(
                        "Dynamic Programming" to "Overlapping subproblems",
                        "Greedy" to "Local choice is globally optimal",
                        "Divide & Conquer" to "Disjoint subproblems",
                        "Backtracking" to "Prune invalid state paths"
                    ),
                    firstPrincipleLaw = "First-Principle Law: Never guess an algorithm by problem title — inspect whether subproblems overlap (DP) or stay independent (Divide & Conquer)."
                )
            )
        )

        return CurriculumUnit(
            id = "dsa_unit_3",
            unitIndex = 2,
            title = "Unit 3 · Trees, Graphs & DP",
            principleFocus = "State Graphs & Exponential Collapse",
            accentColor = AmberGold,
            shadowColor = AmberShadow,
            lessons = listOf(l1, l2)
        )
    }
}
