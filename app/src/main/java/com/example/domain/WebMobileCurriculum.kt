package com.example.domain

import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow

object WebMobileCurriculum {

    fun buildTracks(): List<LearningTrack> = listOf(
        buildKotlinTrack(),
        buildSwiftTrack(),
        buildJavaScriptTrack(),
        buildTypeScriptTrack()
    )

    private fun buildKotlinTrack(): LearningTrack = LearningTrack(
        id = "kotlin",
        name = "Kotlin",
        shortBadge = "KT",
        category = TrackCategory.WEB_MOBILE,
        tagline = "Nullability proofs, sealed state machines, and structured concurrency.",
        accentColor = CobaltPrimary,
        shadowColor = CobaltShadow,
        units = listOf(
            CurriculumUnit(
                id = "kt_u1",
                unitIndex = 0,
                title = "Unit 1 · Type Soundness & Coroutines",
                principleFocus = "Illegal States Unrepresentable & Cancellation",
                accentColor = CobaltPrimary,
                shadowColor = CobaltShadow,
                lessons = listOf(
                    LessonNode(
                        id = "kt_u1_l1",
                        trackId = "kotlin",
                        unitIndex = 0,
                        lessonIndex = 0,
                        title = "Null Safety & Sealed States",
                        subtitle = "Eliminating runtime crashes at compile time",
                        topicId = "kt_type_safety",
                        topicName = "Kotlin Null Safety & Sealed ADTs",
                        pillar = PrinciplePillar.TYPE_SOUNDNESS,
                        exercises = listOf(
                            Exercise.BugHunter(
                                id = "ex_kt_101",
                                trackId = "kotlin",
                                lessonId = "kt_u1_l1",
                                topicId = "kt_type_safety",
                                topicName = "Kotlin Null Safety & Sealed ADTs",
                                pillar = PrinciplePillar.AI_CODE_AUDIT,
                                difficulty = ExerciseDifficulty.FOUNDATION,
                                prompt = "AI-Code Audit: Tap the line that throws NullPointerException when `user` is null.",
                                codeLines = listOf(
                                    "fun displayName(user: User?): String {",
                                    "  val raw = user!!.name",
                                    "  return raw.ifBlank { \"Guest\" }",
                                    "}"
                                ),
                                buggyLineIndex = 1,
                                fixSummary = "Replace `user!!.name` with `user?.name.orEmpty()`.",
                                firstPrincipleLaw = "First-Principle Law: The `!!` operator disables Kotlin's compile-time nullability proof. Always use safe calls `?.` and Elvis `?:` so null cases are handled explicitly."
                            ),
                            Exercise.CodeBuilder(
                                id = "ex_kt_102",
                                trackId = "kotlin",
                                lessonId = "kt_u1_l1",
                                topicId = "kt_type_safety",
                                topicName = "Kotlin Null Safety & Sealed ADTs",
                                pillar = PrinciplePillar.TYPE_SOUNDNESS,
                                difficulty = ExerciseDifficulty.FOUNDATION,
                                prompt = "Build a safe Elvis fallback returning \"Guest\" when name is null.",
                                starterContext = "fun greet(name: String?): String {",
                                correctTokens = listOf("return", "name", "?:", "\"Guest\""),
                                distractorTokens = listOf("!!", "==", "null"),
                                firstPrincipleLaw = "First-Principle Law: Encoding absence in the type system (`String?`) forces every caller to resolve the null branch before using the value."
                            ),
                            Exercise.BugHunter(
                                id = "ex_kt_103",
                                trackId = "kotlin",
                                lessonId = "kt_u1_l1",
                                topicId = "kt_type_safety",
                                topicName = "Kotlin Null Safety & Sealed ADTs",
                                pillar = PrinciplePillar.CONCURRENCY,
                                difficulty = ExerciseDifficulty.DEEP,
                                prompt = "AI-Code Audit: Tap the line that swallows Coroutine CancellationException and breaks structured concurrency.",
                                codeLines = listOf(
                                    "suspend fun syncProfile() {",
                                    "  try {",
                                    "    remoteSync()",
                                    "  } catch (e: Exception) {",
                                    "    log(e) // never rethrows CancellationException!",
                                    "  }",
                                    "}"
                                ),
                                buggyLineIndex = 3,
                                fixSummary = "Catch `CancellationException` first and rethrow it before catching `Exception`.",
                                firstPrincipleLaw = "First-Principle Law: Kotlin coroutines use `CancellationException` to cooperatively stop child scopes. Swallowing `Exception` without rethrowing cancellation creates zombie background tasks."
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildSwiftTrack(): LearningTrack = LearningTrack(
        id = "swift",
        name = "Swift",
        shortBadge = "SW",
        category = TrackCategory.WEB_MOBILE,
        tagline = "Value semantics (struct), ARC retain cycles, and actor isolation.",
        accentColor = AmberGold,
        shadowColor = AmberShadow,
        units = listOf(
            CurriculumUnit(
                id = "sw_u1",
                unitIndex = 0,
                title = "Unit 1 · Value Types & ARC",
                principleFocus = "Copy-on-Write vs Reference Cycles",
                accentColor = AmberGold,
                shadowColor = AmberShadow,
                lessons = listOf(
                    LessonNode(
                        id = "sw_u1_l1",
                        trackId = "swift",
                        unitIndex = 0,
                        lessonIndex = 0,
                        title = "Struct Values & Weak Self",
                        subtitle = "Preventing shared-state bugs and ARC memory leaks",
                        topicId = "sw_value_arc",
                        topicName = "Swift Value Semantics & ARC",
                        pillar = PrinciplePillar.MEMORY_LAYOUT,
                        exercises = listOf(
                            Exercise.OutputPredictor(
                                id = "ex_sw_101",
                                trackId = "swift",
                                lessonId = "sw_u1_l1",
                                topicId = "sw_value_arc",
                                topicName = "Swift Value Semantics & ARC",
                                pillar = PrinciplePillar.MEMORY_LAYOUT,
                                difficulty = ExerciseDifficulty.FOUNDATION,
                                prompt = "Since `Point` is a Swift `struct`, what does `print(a.x)` output?",
                                codeSnippet = "struct Point { var x: Int }\nvar a = Point(x: 5)\nvar b = a\nb.x = 99\nprint(a.x)",
                                options = listOf("5", "99", "0", "Compile Error"),
                                correctIndex = 0,
                                firstPrincipleLaw = "First-Principle Law: Swift `struct` types have value semantics — assigning `b = a` gives `b` an independent logical copy, preventing spooky action-at-a-distance mutations."
                            ),
                            Exercise.FillBlank(
                                id = "ex_sw_102",
                                trackId = "swift",
                                lessonId = "sw_u1_l1",
                                topicId = "sw_value_arc",
                                topicName = "Swift Value Semantics & ARC",
                                pillar = PrinciplePillar.MEMORY_LAYOUT,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "Break the ARC strong retain cycle inside an escaping closure stored on `self`.",
                                codeBeforeBlank = "onComplete = { [",
                                codeAfterBlank = " self] in\n  self?.refresh()\n}",
                                options = listOf("weak", "strong", "mutating", "lazy"),
                                correctIndex = 0,
                                firstPrincipleLaw = "First-Principle Law: ARC frees memory only when strong reference count hits zero. Two objects strongly referencing each other form an immortal leak unless one edge is `weak`."
                            ),
                            Exercise.CodeBuilder(
                                id = "ex_sw_103",
                                trackId = "swift",
                                lessonId = "sw_u1_l1",
                                topicId = "sw_value_arc",
                                topicName = "Swift Value Semantics & ARC",
                                pillar = PrinciplePillar.TYPE_SOUNDNESS,
                                difficulty = ExerciseDifficulty.FOUNDATION,
                                prompt = "Unwrap an optional token cleanly with early exit.",
                                starterContext = "func send(token: String?) {",
                                correctTokens = listOf("guard let", "t = token", "else {", "return }"),
                                distractorTokens = listOf("token!", "unwrap(", "try!"),
                                firstPrincipleLaw = "First-Principle Law: `guard let` validates preconditions at the top of a scope and keeps the happy path flat and readable without force-unwrapping crashes."
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildJavaScriptTrack(): LearningTrack = LearningTrack(
        id = "javascript",
        name = "JavaScript",
        shortBadge = "JS",
        category = TrackCategory.WEB_MOBILE,
        tagline = "Event loop microtasks, closures, strict equality, and async pitfalls.",
        accentColor = AmberGold,
        shadowColor = AmberShadow,
        units = listOf(
            CurriculumUnit(
                id = "js_u1",
                unitIndex = 0,
                title = "Unit 1 · Event Loop & Async",
                principleFocus = "Microtasks, Closures & Parallelism",
                accentColor = AmberGold,
                shadowColor = AmberShadow,
                lessons = listOf(
                    LessonNode(
                        id = "js_u1_l1",
                        trackId = "javascript",
                        unitIndex = 0,
                        lessonIndex = 0,
                        title = "Event Loop & Microtask Order",
                        subtitle = "Why Promise.then always beats setTimeout(0)",
                        topicId = "js_event_loop",
                        topicName = "JS Event Loop & Microtasks",
                        pillar = PrinciplePillar.CONCURRENCY,
                        exercises = listOf(
                            Exercise.OutputPredictor(
                                id = "ex_js_101",
                                trackId = "javascript",
                                lessonId = "js_u1_l1",
                                topicId = "js_event_loop",
                                topicName = "JS Event Loop & Microtasks",
                                pillar = PrinciplePillar.CONCURRENCY,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "What exact order is logged to the console?",
                                codeSnippet = "setTimeout(() => log('A'), 0);\nPromise.resolve().then(() => log('B'));\nlog('C');",
                                options = listOf("C, B, A", "A, B, C", "C, A, B", "B, C, A"),
                                correctIndex = 0,
                                firstPrincipleLaw = "First-Principle Law: JS drains the synchronous call stack (`C`), then empties the ENTIRE Promise microtask queue (`B`), and ONLY then picks the next macrotask timer (`A`)."
                            ),
                            Exercise.BugHunter(
                                id = "ex_js_102",
                                trackId = "javascript",
                                lessonId = "js_u1_l1",
                                topicId = "js_event_loop",
                                topicName = "JS Event Loop & Microtasks",
                                pillar = PrinciplePillar.AI_CODE_AUDIT,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "AI-Code Audit: Tap the line that makes two independent API calls wait serially instead of running in parallel.",
                                codeLines = listOf(
                                    "async function loadDashboard() {",
                                    "  const user = await fetchUser();",
                                    "  const stats = await fetchStats();",
                                    "  return { user, stats };",
                                    "}"
                                ),
                                buggyLineIndex = 2,
                                fixSummary = "Launch both together with `await Promise.all([fetchUser(), fetchStats()])`.",
                                firstPrincipleLaw = "First-Principle Law: Sequential `await` statements on independent I/O sum latencies (`T1 + T2`). Running concurrently via `Promise.all` cuts wait time to `max(T1, T2)`."
                            ),
                            Exercise.FillBlank(
                                id = "ex_js_103",
                                trackId = "javascript",
                                lessonId = "js_u1_l1",
                                topicId = "js_event_loop",
                                topicName = "JS Event Loop & Microtasks",
                                pillar = PrinciplePillar.TYPE_SOUNDNESS,
                                difficulty = ExerciseDifficulty.FOUNDATION,
                                prompt = "Use strict equality so `0` and `\"\"` are never coerced as equal.",
                                codeBeforeBlank = "if (count ",
                                codeAfterBlank = " 0) return 'empty';",
                                options = listOf("===", "==", "=", "!="),
                                correctIndex = 0,
                                firstPrincipleLaw = "First-Principle Law: Abstract `==` runs hidden type coercion rules (`'' == 0` is `true`!). Always use `===` so both type and value match."
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildTypeScriptTrack(): LearningTrack = LearningTrack(
        id = "typescript",
        name = "TypeScript",
        shortBadge = "TS",
        category = TrackCategory.WEB_MOBILE,
        tagline = "Discriminated unions, unknown vs any, and compile-time narrowing.",
        accentColor = CobaltPrimary,
        shadowColor = CobaltShadow,
        units = listOf(
            CurriculumUnit(
                id = "ts_u1",
                unitIndex = 0,
                title = "Unit 1 · Sound Narrowing",
                principleFocus = "Type Proofs Over `any` Escapes",
                accentColor = CobaltPrimary,
                shadowColor = CobaltShadow,
                lessons = listOf(
                    LessonNode(
                        id = "ts_u1_l1",
                        trackId = "typescript",
                        unitIndex = 0,
                        lessonIndex = 0,
                        title = "Unknown vs Any & Unions",
                        subtitle = "Making impossible states fail at compile time",
                        topicId = "ts_narrowing",
                        topicName = "TypeScript Narrowing & Unions",
                        pillar = PrinciplePillar.TYPE_SOUNDNESS,
                        exercises = listOf(
                            Exercise.FillBlank(
                                id = "ex_ts_101",
                                trackId = "typescript",
                                lessonId = "ts_u1_l1",
                                topicId = "ts_narrowing",
                                topicName = "TypeScript Narrowing & Unions",
                                pillar = PrinciplePillar.TYPE_SOUNDNESS,
                                difficulty = ExerciseDifficulty.FOUNDATION,
                                prompt = "Choose the top type that FORCES callers to narrow before accessing properties.",
                                codeBeforeBlank = "function parsePayload(raw: ",
                                codeAfterBlank = ") {\n  if (typeof raw === 'string') return raw.trim();\n}",
                                options = listOf("unknown", "any", "object", "never"),
                                correctIndex = 0,
                                firstPrincipleLaw = "First-Principle Law: `any` turns off the type checker completely; `unknown` models untrusted external data safely by requiring runtime proof before use."
                            ),
                            Exercise.CodeBuilder(
                                id = "ex_ts_102",
                                trackId = "typescript",
                                lessonId = "ts_u1_l1",
                                topicId = "ts_narrowing",
                                topicName = "TypeScript Narrowing & Unions",
                                pillar = PrinciplePillar.TYPE_SOUNDNESS,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "Declare a discriminated union for async UI state.",
                                starterContext = "// Tag field `kind` lets TypeScript narrow cleanly",
                                correctTokens = listOf("type LoadState =", "{ kind: 'loading' }", "|", "{ kind: 'ok'; data: string }"),
                                distractorTokens = listOf("&", "any", "data?: any"),
                                firstPrincipleLaw = "First-Principle Law: Replacing boolean flags (`isLoading`, `isError`) with a discriminated union makes contradictory states mathematically impossible."
                            ),
                            Exercise.BugHunter(
                                id = "ex_ts_103",
                                trackId = "typescript",
                                lessonId = "ts_u1_l1",
                                topicId = "ts_narrowing",
                                topicName = "TypeScript Narrowing & Unions",
                                pillar = PrinciplePillar.AI_CODE_AUDIT,
                                difficulty = ExerciseDifficulty.CORE,
                                prompt = "AI-Code Audit: Tap the line that hides a runtime crash by lying to the compiler.",
                                codeLines = listOf(
                                    "function readPort(cfg: unknown): number {",
                                    "  const port = (cfg as { port: number }).port;",
                                    "  return port + 1;",
                                    "}"
                                ),
                                buggyLineIndex = 1,
                                fixSummary = "Validate `cfg` at runtime with a type guard instead of casting with `as`.",
                                firstPrincipleLaw = "First-Principle Law: TypeScript types vanish at runtime! A type assertion (`as`) adds ZERO runtime validation — always narrow untrusted inputs with real checks."
                            )
                        )
                    )
                )
            )
        )
    )
}
