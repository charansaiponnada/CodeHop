package com.example.domain

import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralShadow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.FocusTealShadow
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletShadow

object CoreLanguagesCurriculum {

    fun buildTracks(): List<LearningTrack> = listOf(
        buildPythonTrack(),
        buildJavaTrack(),
        buildCppTrack(),
        buildGoTrack()
    )

    private fun buildPythonTrack(): LearningTrack = LearningTrack(
        id = "python",
        name = "Python",
        shortBadge = "PY",
        category = TrackCategory.CORE_LANGUAGES,
        tagline = "Object references, mutability traps, generators, and hidden O(n) pitfalls.",
        accentColor = EmeraldPrimary,
        shadowColor = EmeraldShadow,
        units = listOf(
            CurriculumUnit(
                id = "py_u1",
                unitIndex = 0,
                title = "Unit 1 · References & Mutability",
                principleFocus = "Name Binding & Heap Aliasing",
                accentColor = EmeraldPrimary,
                shadowColor = EmeraldShadow,
                lessons = listOf(
                    LessonNode(
                        id = "py_u1_l1",
                        trackId = "python",
                        unitIndex = 0,
                        lessonIndex = 0,
                        title = "Mutable Default Traps",
                        subtitle = "Why default args evaluate once at def-time",
                        topicId = "py_mutability",
                        topicName = "Python Reference & Default Mutability",
                        pillar = PrinciplePillar.MEMORY_LAYOUT,
                        exercises = listOf(
                            Exercise.OutputPredictor(
                                id = "ex_py_101",
                                trackId = "python",
                                lessonId = "py_u1_l1",
                                topicId = "py_mutability",
                                topicName = "Python Reference & Default Mutability",
                                pillar = PrinciplePillar.MEMORY_LAYOUT,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "What does the second call to `add_tag('b')` return?",
                                codeSnippet = "def add_tag(t, bag=[]):\n    bag.append(t)\n    return bag\n\nadd_tag('a')\nprint(add_tag('b'))",
                                options = listOf("['b']", "['a', 'b']", "['a']", "TypeError"),
                                correctIndex = 1,
                                firstPrincipleLaw = "First-Principle Law: In Python, default argument objects are created ONCE when `def` executes, not on each function call. Always default to `None` and allocate inside the body."
                            ),
                            Exercise.BugHunter(
                                id = "ex_py_102",
                                trackId = "python",
                                lessonId = "py_u1_l1",
                                topicId = "py_mutability",
                                topicName = "Python Reference & Default Mutability",
                                pillar = PrinciplePillar.AI_CODE_AUDIT,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "AI-Code Audit: Tap the line that makes all 3 grid rows share the exact same list in memory.",
                                codeLines = listOf(
                                    "def make_grid(rows, cols):",
                                    "    grid = [[0] * cols] * rows",
                                    "    grid[0][0] = 9",
                                    "    return grid"
                                ),
                                buggyLineIndex = 1,
                                fixSummary = "Use `[[0] * cols for _ in range(rows)]` so every row is a distinct list.",
                                firstPrincipleLaw = "First-Principle Law: Multiplying a list of mutable lists duplicates REFERENCES, not objects! Mutating `grid[0][0]` mutates every row simultaneously."
                            ),
                            Exercise.CodeBuilder(
                                id = "ex_py_103",
                                trackId = "python",
                                lessonId = "py_u1_l1",
                                topicId = "py_mutability",
                                topicName = "Python Reference & Default Mutability",
                                pillar = PrinciplePillar.MEMORY_LAYOUT,
                                difficulty = ExerciseDifficulty.FOUNDATION,
                                prompt = "Build a lazy generator expression that squares evens in O(1) extra memory.",
                                starterContext = "# Memory-safe stream instead of allocating a full list",
                                correctTokens = listOf("evens =", "(x * x", "for x in nums", "if x % 2 == 0)"),
                                distractorTokens = listOf("[x * x", "]", "where x % 2"),
                                firstPrincipleLaw = "First-Principle Law: Parentheses `(expr for x in seq)` yield one value on demand in O(1) RAM, whereas `[...]` materializes all n elements on the heap."
                            )
                        )
                    ),
                    LessonNode(
                        id = "py_u1_l2",
                        trackId = "python",
                        unitIndex = 0,
                        lessonIndex = 1,
                        title = "Closures & O(1) Lookups",
                        subtitle = "Late binding in lambdas and set vs list membership",
                        topicId = "py_closures_perf",
                        topicName = "Python Closures & Lookup Cost",
                        pillar = PrinciplePillar.TIME_SPACE,
                        exercises = listOf(
                            Exercise.OutputPredictor(
                                id = "ex_py_201",
                                trackId = "python",
                                lessonId = "py_u1_l2",
                                topicId = "py_closures_perf",
                                topicName = "Python Closures & Lookup Cost",
                                pillar = PrinciplePillar.CALL_STACK,
                                difficulty = ExerciseDifficulty.DEEP,
                                prompt = "What does calling all three lambdas print?",
                                codeSnippet = "fns = [lambda: i for i in range(3)]\nprint([f() for f in fns])",
                                options = listOf("[0, 1, 2]", "[2, 2, 2]", "[0, 0, 0]", "NameError"),
                                correctIndex = 1,
                                firstPrincipleLaw = "First-Principle Law: Python closures capture variable CELLS by reference, not values at creation time. When called later, `i` already holds `2`. Bind early with `lambda i=i: i`."
                            ),
                            Exercise.FillBlank(
                                id = "ex_py_202",
                                trackId = "python",
                                lessonId = "py_u1_l2",
                                topicId = "py_closures_perf",
                                topicName = "Python Closures & Lookup Cost",
                                pillar = PrinciplePillar.TIME_SPACE,
                                difficulty = ExerciseDifficulty.FOUNDATION,
                                prompt = "Convert `blocked` so `user in blocked` runs in O(1) instead of O(n).",
                                codeBeforeBlank = "blocked_fast = ",
                                codeAfterBlank = "(blocked)\nfor u in users:\n    if u in blocked_fast: skip()",
                                options = listOf("set", "list", "tuple", "sorted"),
                                correctIndex = 0,
                                firstPrincipleLaw = "First-Principle Law: `x in list` scans linearly O(n), turning a loop into O(n*m). Converting to a hash-backed `set` makes membership O(1) average."
                            ),
                            Exercise.MatchPairs(
                                id = "ex_py_203",
                                trackId = "python",
                                lessonId = "py_u1_l2",
                                topicId = "py_closures_perf",
                                topicName = "Python Closures & Lookup Cost",
                                pillar = PrinciplePillar.TIME_SPACE,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "Match each Python container to its first-principle runtime trait.",
                                pairs = listOf(
                                    "dict / set" to "Hash table O(1) lookup",
                                    "collections.deque" to "O(1) popleft & append",
                                    "list.pop(0)" to "O(n) shifts all items",
                                    "tuple" to "Immutable & hashable"
                                ),
                                firstPrincipleLaw = "First-Principle Law: Knowing the C-level backing structure (`PyListObject` array vs `deque` blocks vs hash table) lets you spot latency bugs instantly."
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildJavaTrack(): LearningTrack = LearningTrack(
        id = "java",
        name = "Java",
        shortBadge = "JAVA",
        category = TrackCategory.CORE_LANGUAGES,
        tagline = "JVM heap vs stack, equals/hashCode invariants, and thread visibility.",
        accentColor = CoralError,
        shadowColor = CoralShadow,
        units = listOf(
            CurriculumUnit(
                id = "java_u1",
                unitIndex = 0,
                title = "Unit 1 · JVM Memory & Contracts",
                principleFocus = "Reference Identity & Hash Contracts",
                accentColor = CoralError,
                shadowColor = CoralShadow,
                lessons = listOf(
                    LessonNode(
                        id = "java_u1_l1",
                        trackId = "java",
                        unitIndex = 0,
                        lessonIndex = 0,
                        title = "Identity vs Value Equality",
                        subtitle = "Why Integer(128) == Integer(128) surprises engineers",
                        topicId = "java_equality",
                        topicName = "JVM Reference vs Value Equality",
                        pillar = PrinciplePillar.MEMORY_LAYOUT,
                        exercises = listOf(
                            Exercise.OutputPredictor(
                                id = "ex_java_101",
                                trackId = "java",
                                lessonId = "java_u1_l1",
                                topicId = "java_equality",
                                topicName = "JVM Reference vs Value Equality",
                                pillar = PrinciplePillar.MEMORY_LAYOUT,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "What does this Java snippet print?",
                                codeSnippet = "Integer a = 128, b = 128;\nSystem.out.println(a == b);",
                                options = listOf("true", "false", "128", "Compile Error"),
                                correctIndex = 1,
                                firstPrincipleLaw = "First-Principle Law: `==` compares object reference addresses on the heap! The JVM caches boxed Integers only in [-128, 127], so 128 allocates two distinct heap objects. Always use `.equals()`."
                            ),
                            Exercise.BugHunter(
                                id = "ex_java_102",
                                trackId = "java",
                                lessonId = "java_u1_l1",
                                topicId = "java_equality",
                                topicName = "JVM Reference vs Value Equality",
                                pillar = PrinciplePillar.AI_CODE_AUDIT,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "AI-Code Audit: Tap the line that causes String comparison to fail for runtime inputs.",
                                codeLines = listOf(
                                    "boolean isAdminRole(String input) {",
                                    "  String role = input.trim();",
                                    "  if (role == \"ADMIN\") {",
                                    "    return true;",
                                    "  }",
                                    "  return false;"
                                ),
                                buggyLineIndex = 2,
                                fixSummary = "Use `\"ADMIN\".equals(role)` to compare characters and stay null-safe.",
                                firstPrincipleLaw = "First-Principle Law: String literals live in the String Pool, but runtime strings like `trim()` or JSON payloads allocate new heap objects — `==` checks pointers, not characters."
                            ),
                            Exercise.FillBlank(
                                id = "ex_java_103",
                                trackId = "java",
                                lessonId = "java_u1_l1",
                                topicId = "java_equality",
                                topicName = "JVM Reference vs Value Equality",
                                pillar = PrinciplePillar.CONCURRENCY,
                                difficulty = ExerciseDifficulty.DEEP,
                                prompt = "Add the keyword guaranteeing cross-thread visibility of the stop flag.",
                                codeBeforeBlank = "private ",
                                codeAfterBlank = " boolean running = true;",
                                options = listOf("volatile", "transient", "static", "final"),
                                correctIndex = 0,
                                firstPrincipleLaw = "First-Principle Law: CPU cores cache variables in local L1/L2 caches. Without `volatile` (happens-before memory barrier), another thread may spin forever reading a stale cached `true`."
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildCppTrack(): LearningTrack = LearningTrack(
        id = "cpp",
        name = "C++",
        shortBadge = "C++",
        category = TrackCategory.CORE_LANGUAGES,
        tagline = "Stack lifetimes, RAII ownership, and vector reallocation invalidation.",
        accentColor = VioletPrimary,
        shadowColor = VioletShadow,
        units = listOf(
            CurriculumUnit(
                id = "cpp_u1",
                unitIndex = 0,
                title = "Unit 1 · Lifetimes & RAII",
                principleFocus = "Stack Frames & Deterministic Ownership",
                accentColor = VioletPrimary,
                shadowColor = VioletShadow,
                lessons = listOf(
                    LessonNode(
                        id = "cpp_u1_l1",
                        trackId = "cpp",
                        unitIndex = 0,
                        lessonIndex = 0,
                        title = "Dangling Stack & Vector Refs",
                        subtitle = "Why memory lifetimes decide safety in C++",
                        topicId = "cpp_lifetimes",
                        topicName = "C++ Stack Lifetimes & RAII",
                        pillar = PrinciplePillar.MEMORY_LAYOUT,
                        exercises = listOf(
                            Exercise.BugHunter(
                                id = "ex_cpp_101",
                                trackId = "cpp",
                                lessonId = "cpp_u1_l1",
                                topicId = "cpp_lifetimes",
                                topicName = "C++ Stack Lifetimes & RAII",
                                pillar = PrinciplePillar.AI_CODE_AUDIT,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "AI-Code Audit: Tap the line that returns a dangling reference to destroyed stack memory.",
                                codeLines = listOf(
                                    "const int& makeValue() {",
                                    "  int local = 42;",
                                    "  return local;",
                                    "}"
                                ),
                                buggyLineIndex = 2,
                                fixSummary = "Return `int` by value — `local` dies the instant the stack frame pops.",
                                firstPrincipleLaw = "First-Principle Law: Local variables live on the function's stack frame. Once the function returns, that stack slot is reclaimed — any reference to it is Undefined Behavior."
                            ),
                            Exercise.OutputPredictor(
                                id = "ex_cpp_102",
                                trackId = "cpp",
                                lessonId = "cpp_u1_l1",
                                topicId = "cpp_lifetimes",
                                topicName = "C++ Stack Lifetimes & RAII",
                                pillar = PrinciplePillar.MEMORY_LAYOUT,
                                difficulty = ExerciseDifficulty.DEEP,
                                prompt = "What happens to `int& first = v[0]` after `v.push_back(99)` triggers capacity growth?",
                                codeSnippet = "std::vector<int> v = {1, 2};\nint& first = v[0];\nv.push_back(99); // reallocates buffer",
                                options = listOf(
                                    "`first` becomes a dangling reference",
                                    "`first` auto-updates to new address",
                                    "`v` refuses to grow",
                                    "Compile error"
                                ),
                                correctIndex = 0,
                                firstPrincipleLaw = "First-Principle Law: `std::vector` keeps elements contiguous. When capacity is exceeded, it allocates a bigger heap buffer, moves items, and FREES the old buffer — invalidating all prior pointers/references."
                            ),
                            Exercise.CodeBuilder(
                                id = "ex_cpp_103",
                                trackId = "cpp",
                                lessonId = "cpp_u1_l1",
                                topicId = "cpp_lifetimes",
                                topicName = "C++ Stack Lifetimes & RAII",
                                pillar = PrinciplePillar.MEMORY_LAYOUT,
                                difficulty = ExerciseDifficulty.FOUNDATION,
                                prompt = "Construct an exception-safe RAII smart pointer with sole ownership.",
                                starterContext = "// Zero manual `delete` needed when scope exits",
                                correctTokens = listOf("auto ptr", "=", "std::make_unique<Node>(", "42);"),
                                distractorTokens = listOf("new Node(", "malloc(", "free("),
                                firstPrincipleLaw = "First-Principle Law: RAII ties resource release to stack-frame destruction. Even if an exception unwinds the stack, `unique_ptr`'s destructor guarantees zero memory leaks."
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildGoTrack(): LearningTrack = LearningTrack(
        id = "go",
        name = "Go",
        shortBadge = "GO",
        category = TrackCategory.CORE_LANGUAGES,
        tagline = "Slice backing arrays, CSP channels, and concurrency deadlock proofs.",
        accentColor = FocusTeal,
        shadowColor = FocusTealShadow,
        units = listOf(
            CurriculumUnit(
                id = "go_u1",
                unitIndex = 0,
                title = "Unit 1 · Slices & Goroutines",
                principleFocus = "Backing Arrays & Channel Synchronization",
                accentColor = FocusTeal,
                shadowColor = FocusTealShadow,
                lessons = listOf(
                    LessonNode(
                        id = "go_u1_l1",
                        trackId = "go",
                        unitIndex = 0,
                        lessonIndex = 0,
                        title = "Slice Headers & Deadlocks",
                        subtitle = "Ptr/Len/Cap internals and unbuffered channel handshakes",
                        topicId = "go_slices_channels",
                        topicName = "Go Slice Headers & Channel Blocking",
                        pillar = PrinciplePillar.CONCURRENCY,
                        exercises = listOf(
                            Exercise.OutputPredictor(
                                id = "ex_go_101",
                                trackId = "go",
                                lessonId = "go_u1_l1",
                                topicId = "go_slices_channels",
                                topicName = "Go Slice Headers & Channel Blocking",
                                pillar = PrinciplePillar.MEMORY_LAYOUT,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "What does `fmt.Println(a[1])` output?",
                                codeSnippet = "a := []int{10, 20, 30}\nb := a[1:3]\nb[0] = 99\nfmt.Println(a[1])",
                                options = listOf("20", "99", "10", "panic"),
                                correctIndex = 1,
                                firstPrincipleLaw = "First-Principle Law: A Go slice is a 3-word header `(ptr, len, cap)`. Slicing `a[1:3]` shares the EXACT same backing array — mutating `b[0]` overwrites `a[1]`."
                            ),
                            Exercise.BugHunter(
                                id = "ex_go_102",
                                trackId = "go",
                                lessonId = "go_u1_l1",
                                topicId = "go_slices_channels",
                                topicName = "Go Slice Headers & Channel Blocking",
                                pillar = PrinciplePillar.CONCURRENCY,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "AI-Code Audit: Tap the line that permanently deadlocks the main goroutine.",
                                codeLines = listOf(
                                    "func main() {",
                                    "  ch := make(chan int)",
                                    "  ch <- 7",
                                    "  fmt.Println(<-ch)",
                                    "}"
                                ),
                                buggyLineIndex = 2,
                                fixSummary = "Send from another goroutine or buffer the channel `make(chan int, 1)`.",
                                firstPrincipleLaw = "First-Principle Law: An unbuffered Go channel requires a synchronous rendezvous — the sender blocks until another goroutine is actively receiving."
                            ),
                            Exercise.MatchPairs(
                                id = "ex_go_103",
                                trackId = "go",
                                lessonId = "go_u1_l1",
                                topicId = "go_slices_channels",
                                topicName = "Go Slice Headers & Channel Blocking",
                                pillar = PrinciplePillar.CONCURRENCY,
                                difficulty = ExerciseDifficulty.FOUNDATION,
                                prompt = "Match each Go primitive to its first-principle behavior.",
                                pairs = listOf(
                                    "Slice Header" to "Pointer + Len + Cap",
                                    "defer" to "Runs LIFO on return",
                                    "Unbuffered chan" to "Sync handoff between goroutines",
                                    "sync.WaitGroup" to "Waits for N workers to finish"
                                ),
                                firstPrincipleLaw = "First-Principle Law: Go's simplicity hides sharp invariants — understanding slice aliasing and goroutine synchronization prevents production outages."
                            )
                        )
                    )
                )
            )
        )
    )
}
