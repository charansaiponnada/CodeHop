package com.example.domain

import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.FocusTealShadow
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletShadow

object SystemDesignCurriculum {

    fun buildTrack(): LearningTrack = LearningTrack(
        id = "sysdesign",
        name = "System Design",
        shortBadge = "SYS",
        category = TrackCategory.DSA,
        tagline = "Latency physics, caching invariants, sharding, idempotency, and backpressure.",
        accentColor = FocusTeal,
        shadowColor = FocusTealShadow,
        units = listOf(
            buildUnit1CachingAndLatency(),
            buildUnit2ScalingAndSharding(),
            buildUnit3QueuesAndResilience()
        )
    )

    private fun buildUnit1CachingAndLatency(): CurriculumUnit {
        val l1 = LessonNode(
            id = "sys_u1_l1",
            trackId = "sysdesign",
            unitIndex = 0,
            lessonIndex = 0,
            title = "Latency & Cache-Aside",
            subtitle = "Why RAM beats disk by 100,000x",
            topicId = "sys_cache_aside",
            topicName = "Cache-Aside & Latency Physics",
            pillar = PrinciplePillar.MEMORY_LAYOUT,
            exercises = listOf(
                Exercise.MatchPairs(
                    id = "ex_sys_101",
                    trackId = "sysdesign",
                    lessonId = "sys_u1_l1",
                    topicId = "sys_cache_aside",
                    topicName = "Cache-Aside & Latency Physics",
                    pillar = PrinciplePillar.MEMORY_LAYOUT,
                    difficulty = ExerciseDifficulty.FOUNDATION,
                    prompt = "Match each storage tier to its real-world latency order of magnitude.",
                    pairs = listOf(
                        "L1 CPU Cache" to "~1 nanosecond",
                        "Main RAM" to "~100 nanoseconds",
                        "NVMe SSD Read" to "~100 microseconds",
                        "Cross-Region Network" to "~100 milliseconds"
                    ),
                    firstPrincipleLaw = "First-Principle Law: Every tier down the storage hierarchy costs ~100x–1000x more latency. Architecture is mostly about moving hot reads closer to CPU/RAM."
                ),
                Exercise.BugHunter(
                    id = "ex_sys_102",
                    trackId = "sysdesign",
                    lessonId = "sys_u1_l1",
                    topicId = "sys_cache_aside",
                    topicName = "Cache-Aside & Latency Physics",
                    pillar = PrinciplePillar.AI_CODE_AUDIT,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "AI-Code Audit: Tap the line that causes permanent stale cache data after a profile update.",
                    codeLines = listOf(
                        "fun updateUser(id: String, name: String) {",
                        "  val cached = cache.get(id)",
                        "  db.execute(\"UPDATE users SET name=? WHERE id=?\", name, id)",
                        "  if (cached != null) return // forgot invalidation!",
                        "}"
                    ),
                    buggyLineIndex = 3,
                    fixSummary = "Delete or update cache.delete(id) after writing to the DB",
                    firstPrincipleLaw = "First-Principle Law: Cache-aside requires explicit invalidation on writes. Returning early without evicting the key leaves stale reads until TTL expires."
                ),
                Exercise.OutputPredictor(
                    id = "ex_sys_103",
                    trackId = "sysdesign",
                    lessonId = "sys_u1_l1",
                    topicId = "sys_cache_aside",
                    topicName = "Cache-Aside & Latency Physics",
                    pillar = PrinciplePillar.TIME_SPACE,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Cache hit rate is 99%. RAM lookup = 1ms, DB lookup = 100ms. What is the average read latency?",
                    codeSnippet = "avg = 0.99 * 1ms + 0.01 * 100ms",
                    options = listOf("~1.0 ms", "~1.99 ms", "~10.0 ms", "~50.5 ms"),
                    correctIndex = 1,
                    firstPrincipleLaw = "First-Principle Law: Even a 1% cache miss rate doubles average latency when the DB is 100x slower. Tail latency (p99) is dominated by misses!"
                )
            )
        )

        val l2 = LessonNode(
            id = "sys_u1_l2",
            trackId = "sysdesign",
            unitIndex = 0,
            lessonIndex = 1,
            title = "Thundering Herd & Jitter",
            subtitle = "Stop synchronized cache expiries from melting DBs",
            topicId = "sys_thundering_herd",
            topicName = "Thundering Herd & TTL Jitter",
            pillar = PrinciplePillar.CONCURRENCY,
            exercises = listOf(
                Exercise.FillBlank(
                    id = "ex_sys_104",
                    trackId = "sysdesign",
                    lessonId = "sys_u1_l2",
                    topicId = "sys_thundering_herd",
                    topicName = "Thundering Herd & TTL Jitter",
                    pillar = PrinciplePillar.CONCURRENCY,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Prevent 10,000 cached items seeded at boot from expiring at the exact same second.",
                    codeBeforeBlank = "val ttlSeconds = 3600 + ",
                    codeAfterBlank = "\ncache.set(key, value, ttlSeconds)",
                    options = listOf("Random.nextInt(0, 300)", "0", "3600", "-3600"),
                    correctIndex = 0,
                    firstPrincipleLaw = "First-Principle Law: Adding random TTL jitter spreads cache expirations smoothly over time instead of unleashing a synchronized DB stampede."
                ),
                Exercise.OutputPredictor(
                    id = "ex_sys_105",
                    trackId = "sysdesign",
                    lessonId = "sys_u1_l2",
                    topicId = "sys_thundering_herd",
                    topicName = "Thundering Herd & TTL Jitter",
                    pillar = PrinciplePillar.CONCURRENCY,
                    difficulty = ExerciseDifficulty.DEEP,
                    prompt = "1 hot celebrity profile key expires while 5,000 requests arrive simultaneously. What protects the database best?",
                    codeSnippet = "// 5,000 concurrent cache MISSes for key='user:1'\n// Singleflight / mutex coalescing",
                    options = listOf(
                        "Coalesce into 1 DB query; share result with all 5,000",
                        "Retry all 5,000 queries immediately",
                        "Disable the cache completely",
                        "Double the TTL without coalescing"
                    ),
                    correctIndex = 0,
                    firstPrincipleLaw = "First-Principle Law: Request coalescing (singleflight) ensures only ONE worker fetches the missing hot key from the DB while concurrent callers await that single in-flight promise."
                )
            )
        )

        return CurriculumUnit(
            id = "sys_u1",
            unitIndex = 0,
            title = "Unit 1: Caching & Latency",
            principleFocus = "Memory Hierarchy & Stampedes",
            accentColor = FocusTeal,
            shadowColor = FocusTealShadow,
            lessons = listOf(l1, l2)
        )
    }

    private fun buildUnit2ScalingAndSharding(): CurriculumUnit {
        val l1 = LessonNode(
            id = "sys_u2_l1",
            trackId = "sysdesign",
            unitIndex = 1,
            lessonIndex = 0,
            title = "Consistent Hashing",
            subtitle = "Why hash(k) % N breaks when servers scale",
            topicId = "sys_consistent_hashing",
            topicName = "Consistent Hashing & Sharding",
            pillar = PrinciplePillar.TIME_SPACE,
            exercises = listOf(
                Exercise.OutputPredictor(
                    id = "ex_sys_201",
                    trackId = "sysdesign",
                    lessonId = "sys_u2_l1",
                    topicId = "sys_consistent_hashing",
                    topicName = "Consistent Hashing & Sharding",
                    pillar = PrinciplePillar.TIME_SPACE,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "You route cache keys via `hash(key) % N`. When you scale from N=4 to N=5 servers, roughly how many keys remap?",
                    codeSnippet = "oldServer = hash(k) % 4\nnewServer = hash(k) % 5",
                    options = listOf("~20% of keys", "~80% of keys (cache storm!)", "0% of keys", "Only 1 key"),
                    correctIndex = 1,
                    firstPrincipleLaw = "First-Principle Law: Modulo hashing changes the divisor N, remapping nearly (N-1)/N (~80%) of all keys! Consistent hashing rings remap only ~1/N keys when adding a node."
                ),
                Exercise.CodeBuilder(
                    id = "ex_sys_202",
                    trackId = "sysdesign",
                    lessonId = "sys_u2_l1",
                    topicId = "sys_consistent_hashing",
                    topicName = "Consistent Hashing & Sharding",
                    pillar = PrinciplePillar.LOOP_INVARIANT,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Assemble the consistent hash ring clockwise lookup (wrap to first node if past the end).",
                    starterContext = "// ring: TreeMap<Int, NodeId>",
                    correctTokens = listOf("val", "entry =", "ring.ceilingEntry(h)", "?: ring.firstEntry()"),
                    distractorTokens = listOf("ring.get(h % n)", "throw Error()"),
                    firstPrincipleLaw = "First-Principle Law: A hash ring is circular! When no node sits at >= hash(k), wrapping around to `ring.firstEntry()` maintains total key coverage in O(log V) time."
                )
            )
        )

        val l2 = LessonNode(
            id = "sys_u2_l2",
            trackId = "sysdesign",
            unitIndex = 1,
            lessonIndex = 1,
            title = "Replication Lag & Hot Keys",
            subtitle = "Why users don't see their own post immediately",
            topicId = "sys_replication",
            topicName = "Replication Lag & Shard Keys",
            pillar = PrinciplePillar.CONCURRENCY,
            exercises = listOf(
                Exercise.OutputPredictor(
                    id = "ex_sys_203",
                    trackId = "sysdesign",
                    lessonId = "sys_u2_l2",
                    topicId = "sys_replication",
                    topicName = "Replication Lag & Shard Keys",
                    pillar = PrinciplePillar.CONCURRENCY,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "A user edits their bio (writes to Primary DB) and refreshes 20ms later (reads from an async Read Replica). Why might the old bio appear?",
                    codeSnippet = "POST /bio -> Primary DB (committed)\nGET  /bio -> Read Replica (lag: 120ms)",
                    options = listOf(
                        "Async replication lag hasn't applied the write yet",
                        "HTTP GET cannot read strings",
                        "Primary DB dropped the commit",
                        "JSON parsing reversed the string"
                    ),
                    correctIndex = 0,
                    firstPrincipleLaw = "First-Principle Law: Async replicas trade immediate consistency for read throughput. To guarantee Read-Your-Writes, route the author's immediate reads to Primary or track a write watermark."
                ),
                Exercise.BugHunter(
                    id = "ex_sys_204",
                    trackId = "sysdesign",
                    lessonId = "sys_u2_l2",
                    topicId = "sys_replication",
                    topicName = "Replication Lag & Shard Keys",
                    pillar = PrinciplePillar.AI_CODE_AUDIT,
                    difficulty = ExerciseDifficulty.DEEP,
                    prompt = "AI-Code Audit: Tap the shard key choice that creates a severe hot-partition bottleneck.",
                    codeLines = listOf(
                        "data class EventLog(",
                        "  val eventId: String,",
                        "  val tenantId: String,",
                        "  val shardKey: String = LocalDate.now().toString() // all writes hit 1 shard today!",
                        ")"
                    ),
                    buggyLineIndex = 3,
                    fixSummary = "Shard by high-cardinality hash(tenantId + eventId) instead of today's date",
                    firstPrincipleLaw = "First-Principle Law: Sharding by current timestamp funnels 100% of live writes onto ONE hot server while all other shards sit idle. Good shard keys maximize write entropy."
                )
            )
        )

        return CurriculumUnit(
            id = "sys_u2",
            unitIndex = 1,
            title = "Unit 2: Sharding & Replication",
            principleFocus = "Rings, Lag & Partition Entropy",
            accentColor = CobaltPrimary,
            shadowColor = CobaltShadow,
            lessons = listOf(l1, l2)
        )
    }

    private fun buildUnit3QueuesAndResilience(): CurriculumUnit {
        val l1 = LessonNode(
            id = "sys_u3_l1",
            trackId = "sysdesign",
            unitIndex = 2,
            lessonIndex = 0,
            title = "Idempotency & Retries",
            subtitle = "Never double-charge a user when networks drop",
            topicId = "sys_idempotency",
            topicName = "Idempotency Keys & Safe Retries",
            pillar = PrinciplePillar.TYPE_SOUNDNESS,
            exercises = listOf(
                Exercise.BugHunter(
                    id = "ex_sys_301",
                    trackId = "sysdesign",
                    lessonId = "sys_u3_l1",
                    topicId = "sys_idempotency",
                    topicName = "Idempotency Keys & Safe Retries",
                    pillar = PrinciplePillar.AI_CODE_AUDIT,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "AI-Code Audit: Tap the line that causes double-charging when a mobile client retries after a timeout.",
                    codeLines = listOf(
                        "fun chargeCard(userId: String, cents: Long, reqKey: String) {",
                        "  val key = UUID.randomUUID().toString() // new key on every retry!",
                        "  if (ledger.exists(key)) return",
                        "  ledger.charge(key, userId, cents)",
                        "}"
                    ),
                    buggyLineIndex = 1,
                    fixSummary = "Use the client-generated reqKey instead of generating a fresh UUID on the server",
                    firstPrincipleLaw = "First-Principle Law: Idempotency keys MUST be generated by the caller once per user intent and reused across retries—otherwise the server treats every retry as a brand-new payment!"
                ),
                Exercise.FillBlank(
                    id = "ex_sys_302",
                    trackId = "sysdesign",
                    lessonId = "sys_u3_l1",
                    topicId = "sys_idempotency",
                    topicName = "Idempotency Keys & Safe Retries",
                    pillar = PrinciplePillar.CONCURRENCY,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "Choose the retry delay strategy that prevents a recovering service from being crushed by synchronized retries.",
                    codeBeforeBlank = "val waitMs = ",
                    codeAfterBlank = "\ndelay(waitMs)",
                    options = listOf(
                        "(baseMs * (1L shl attempt)) + Random.nextLong(0, 250)",
                        "0L",
                        "10L",
                        "baseMs / (attempt + 1)"
                    ),
                    correctIndex = 0,
                    firstPrincipleLaw = "First-Principle Law: Exponential backoff + random jitter gives overloaded downstream servers breathing room while preventing synchronized retry waves."
                )
            )
        )

        val l2 = LessonNode(
            id = "sys_u3_l2",
            trackId = "sysdesign",
            unitIndex = 2,
            lessonIndex = 1,
            title = "Rate Limits & Backpressure",
            subtitle = "Shed excess load gracefully before queues OOM",
            topicId = "sys_backpressure",
            topicName = "Token Buckets & Backpressure",
            pillar = PrinciplePillar.TIME_SPACE,
            exercises = listOf(
                Exercise.OutputPredictor(
                    id = "ex_sys_303",
                    trackId = "sysdesign",
                    lessonId = "sys_u3_l2",
                    topicId = "sys_backpressure",
                    topicName = "Token Buckets & Backpressure",
                    pillar = PrinciplePillar.TIME_SPACE,
                    difficulty = ExerciseDifficulty.CORE,
                    prompt = "A Token Bucket has capacity = 10 and refills 2 tokens/sec. Starting full, a burst of 12 requests arrives instantly. How many succeed?",
                    codeSnippet = "capacity = 10, tokens = 10\nburst = 12 requests at t = 0.0s",
                    options = listOf("2 succeed, 10 rejected", "10 succeed, 2 get HTTP 429", "All 12 succeed", "0 succeed"),
                    correctIndex = 1,
                    firstPrincipleLaw = "First-Principle Law: Token buckets allow controlled short bursts up to `capacity`, then enforce the steady refill rate while returning fast HTTP 429 rejections."
                ),
                Exercise.MatchPairs(
                    id = "ex_sys_304",
                    trackId = "sysdesign",
                    lessonId = "sys_u3_l2",
                    topicId = "sys_backpressure",
                    topicName = "Token Buckets & Backpressure",
                    pillar = PrinciplePillar.CONCURRENCY,
                    difficulty = ExerciseDifficulty.DEEP,
                    prompt = "Pair each resilience mechanism with the failure mode it stops.",
                    pairs = listOf(
                        "Bounded Queue" to "Prevents OOM crashes",
                        "Circuit Breaker" to "Stops cascading timeouts",
                        "Idempotency Key" to "Prevents duplicate writes",
                        "Dead-Letter Queue" to "Isolates poison messages"
                    ),
                    firstPrincipleLaw = "First-Principle Law: Unbounded queues turn slow downstream dependencies into Out-Of-Memory crashes. Every production queue needs an explicit cap and shedding policy."
                )
            )
        )

        return CurriculumUnit(
            id = "sys_u3",
            unitIndex = 2,
            title = "Unit 3: Queues & Resilience",
            principleFocus = "Idempotency & Backpressure",
            accentColor = AmberGold,
            shadowColor = AmberShadow,
            lessons = listOf(l1, l2)
        )
    }
}
