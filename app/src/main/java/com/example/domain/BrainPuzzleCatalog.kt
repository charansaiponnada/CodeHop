package com.example.domain

data class CsWordleEntry(
    val word: String,
    val category: String,
    val clue: String,
    val firstPrincipleTakeaway: String
)

data class StoryChoice(
    val label: String,
    val detail: String,
    val stabilityDelta: Int,
    val isOptimal: Boolean,
    val outcomeNarrative: String,
    val engineeringLaw: String
)

data class StoryScene(
    val sceneTitle: String,
    val telemetryLine: String,
    val narrative: String,
    val choices: List<StoryChoice>
)

data class IncidentStoryChapter(
    val id: String,
    val codeName: String,
    val title: String,
    val difficultyTag: String,
    val briefing: String,
    val scenes: List<StoryScene>
)

data class BitLogicChallenge(
    val id: String,
    val title: String,
    val prompt: String,
    val initialMask: Int, // 0..15 (4-bit)
    val targetMask: Int,  // 0..15 (4-bit)
    val hint: String,
    val law: String
)

object BrainPuzzleCatalog {

    val wordleEntries: List<CsWordleEntry> = listOf(
        CsWordleEntry(
            word = "STACK",
            category = "Memory & Calls",
            clue = "LIFO structure powering function call frames and undo history.",
            firstPrincipleTakeaway = "Every recursive call allocates a Stack Frame in contiguous memory—without a base case, the fixed-size call stack overflows."
        ),
        CsWordleEntry(
            word = "QUEUE",
            category = "Scheduling & BFS",
            clue = "FIFO structure powering Breadth-First Search and message brokers.",
            firstPrincipleTakeaway = "Queues decouple producers from consumers and guarantee shortest-path discovery in unweighted graphs via level-order traversal."
        ),
        CsWordleEntry(
            word = "CACHE",
            category = "Systems Latency",
            clue = "Fast locality buffer that exploits temporal and spatial reuse.",
            firstPrincipleTakeaway = "L1 cache reads take ~1 ns while RAM takes ~100 ns—keeping hot data contiguous and bounded drives 10x-100x real-world speedups."
        ),
        CsWordleEntry(
            word = "MUTEX",
            category = "Concurrency",
            clue = "Mutual exclusion lock protecting a critical section from races.",
            firstPrincipleTakeaway = "A mutex serializes concurrent writes to shared state; always acquire multiple locks in a strict global order to prevent deadlocks."
        ),
        CsWordleEntry(
            word = "GRAPH",
            category = "Algorithms",
            clue = "Vertices connected by edges—models networks, dependencies, and maps.",
            firstPrincipleTakeaway = "Choosing an adjacency list O(V+E) vs matrix O(V^2) determines whether sparse real-world networks fit in memory."
        ),
        CsWordleEntry(
            word = "ARRAY",
            category = "Memory Layout",
            clue = "Contiguous fixed-stride block enabling O(1) indexed access.",
            firstPrincipleTakeaway = "Index lookup addr = base + i * size is pure pointer arithmetic—zero indirection and maximum CPU cache prefetcher friendliness."
        ),
        CsWordleEntry(
            word = "SHARD",
            category = "Distributed Systems",
            clue = "Horizontal partition splitting a huge dataset across machines.",
            firstPrincipleTakeaway = "Pick a high-cardinality partition key so writes spread evenly—skewed keys create hot shards that defeat horizontal scaling."
        ),
        CsWordleEntry(
            word = "INDEX",
            category = "Databases",
            clue = "B-Tree or hash lookup structure avoiding full O(N) table scans.",
            firstPrincipleTakeaway = "Every index speeds reads from O(N) to O(log N) while adding write amplification—index your query filter & join columns intentionally."
        ),
        CsWordleEntry(
            word = "ASYNC",
            category = "I/O & Runtime",
            clue = "Non-blocking execution that yields while waiting on slow I/O.",
            firstPrincipleTakeaway = "Async suspends I/O waits without parking OS threads, letting a few cores handle tens of thousands of concurrent sockets."
        ),
        CsWordleEntry(
            word = "PROXY",
            category = "Networking",
            clue = "Intermediary server routing, terminating TLS, or load-balancing traffic.",
            firstPrincipleTakeaway = "Reverse proxies absorb connection spikes, enforce rate limits, and hide internal service topology from external clients."
        ),
        CsWordleEntry(
            word = "SCOPE",
            category = "Compilers",
            clue = "Lexical region controlling variable visibility and lifetime.",
            firstPrincipleTakeaway = "Tight lexical scoping limits accidental mutation and lets compilers prove when values can stay in registers instead of escaping to heap."
        ),
        CsWordleEntry(
            word = "FRAME",
            category = "Call Stack",
            clue = "Per-invocation activation record holding locals and return address.",
            firstPrincipleTakeaway = "Stack frames are reclaimed in O(1) by moving one stack pointer—no garbage collector pause required."
        ),
        CsWordleEntry(
            word = "PARSE",
            category = "Compilers",
            clue = "Transforming flat tokens into a structured syntax tree.",
            firstPrincipleTakeaway = "Parse untrusted external inputs at system boundaries into strict domain types so inner invariants stay unbreakable."
        ),
        CsWordleEntry(
            word = "RETRY",
            category = "Reliability",
            clue = "Re-attempting a transient failed RPC—dangerous without jitter.",
            firstPrincipleTakeaway = "Unbounded synchronized retries amplify outages into retry storms; combine exponential backoff, jitter, and idempotency keys."
        ),
        CsWordleEntry(
            word = "TOKEN",
            category = "Auth & Rate Limits",
            clue = "Compact credential or rate-limiter bucket unit.",
            firstPrincipleTakeaway = "Token Bucket rate limiters permit short bursts while smoothly enforcing a steady average throughput rate."
        ),
        CsWordleEntry(
            word = "BYTES",
            category = "Hardware",
            clue = "8-bit addressable memory units forming every file and packet.",
            firstPrincipleTakeaway = "At the metal, strings, JSON, images, and structs are all byte sequences—endianness and UTF-8 encoding define how we interpret them."
        )
    )

    val storyChapters: List<IncidentStoryChapter> = listOf(
        IncidentStoryChapter(
            id = "story_checkout_freeze",
            codeName = "INC-042",
            title = "The 2 AM Checkout Freeze",
            difficultyTag = "SYSTEMS · 3 DECISIONS",
            briefing = "Flash sale traffic just spiked 5x. Primary Postgres CPU pegged at 100%, p99 checkout latency hit 9.2s, and pages are firing.",
            scenes = listOf(
                StoryScene(
                    sceneTitle = "1/3 · Triage the Bottleneck",
                    telemetryLine = "DB CPU: 100% | p99: 9,200ms | Active Conns: 500/500",
                    narrative = "A junior engineer suggests immediately rebooting the primary database. Meanwhile, slow-query telemetry shows 4,000 identical SELECT queries/sec hitting an expired 'promo_catalog' cache key.",
                    choices = listOf(
                        StoryChoice(
                            label = "Inspect slow-query locks & enable single-flight cache coalescing",
                            detail = "Let only 1 worker rebuild the expired key while others wait.",
                            stabilityDelta = +15,
                            isOptimal = true,
                            outcomeNarrative = "Sharp systems thinking! It was a textbook Cache Stampede (Thundering Herd). Request coalescing collapsed 4,000 duplicate DB hits down to 1.",
                            engineeringLaw = "Cache Stampede Law: When a hot key expires, use single-flight locking or probabilistic early refresh so N threads don't crush origin."
                        ),
                        StoryChoice(
                            label = "Restart primary DB immediately to clear connections",
                            detail = "Force-drop all 500 active connections right now.",
                            stabilityDelta = -25,
                            isOptimal = false,
                            outcomeNarrative = "Ouch! Cold buffer pool after restart made disk I/O 8x slower, and all waiting clients immediately stampeded back in.",
                            engineeringLaw = "Never reboot a saturated stateful DB blindly—cold caches + synchronized reconnect storms make outages worse."
                        ),
                        StoryChoice(
                            label = "Increase DB connection pool limit from 500 to 5,000",
                            detail = "Give every app worker more simultaneous DB connections.",
                            stabilityDelta = -15,
                            isOptimal = false,
                            outcomeNarrative = "More connections increased context-switching and lock contention on the already maxed CPU—throughput dropped further.",
                            engineeringLaw = "Little's Law & Queuing: Beyond optimal concurrency, adding more DB connections degrades throughput via lock & CPU thrashing."
                        )
                    )
                ),
                StoryScene(
                    sceneTitle = "2/3 · Stop the Cascade",
                    telemetryLine = "DB CPU: 62% | p99: 1,400ms | Payment Gateway: 40% Timeouts",
                    narrative = "Catalog reads recovered, but the downstream 3rd-party Fraud Check API is stalling for 20s per call, blocking your checkout worker threads.",
                    choices = listOf(
                        StoryChoice(
                            label = "Set tight 1.5s timeout + Circuit Breaker + fallback risk queue",
                            detail = "Fail fast when error rate spikes so checkout threads stay free.",
                            stabilityDelta = +20,
                            isOptimal = true,
                            outcomeNarrative = "Textbook resilience! The Circuit Breaker tripped cleanly, freeing threads and letting low-risk orders complete without hanging.",
                            engineeringLaw = "Bulkhead & Circuit Breaker Law: Slow dependencies are deadlier than fast errors because they silently exhaust thread pools."
                        ),
                        StoryChoice(
                            label = "Add 5 immediate retries on every Fraud API timeout",
                            detail = "Retry back-to-back until Fraud API answers.",
                            stabilityDelta = -25,
                            isOptimal = false,
                            outcomeNarrative = "Retry storm! Multiplying traffic by 6x knocked the struggling Fraud API completely offline and froze all checkout pods.",
                            engineeringLaw = "Retry Amplification Law: Immediate retries during overload turn partial brownouts into total cascading collapses."
                        ),
                        StoryChoice(
                            label = "Raise HTTP client timeout from 20s to 60s",
                            detail = "Wait patiently for the slow third-party server.",
                            stabilityDelta = -15,
                            isOptimal = false,
                            outcomeNarrative = "Longer timeouts pinned every worker thread for a full minute—health checks failed and Kubernetes started killing healthy pods.",
                            engineeringLaw = "Bounded Latency Law: Always bound downstream waits tighter than upstream SLAs."
                        )
                    )
                ),
                StoryScene(
                    sceneTitle = "3/3 · Prevent Recurrence",
                    telemetryLine = "DB CPU: 34% | p99: 190ms | Checkout Success: 99.8%",
                    narrative = "The incident is stabilized! Before closing the postmortem, you get to ship ONE permanent architectural guardrail.",
                    choices = listOf(
                        StoryChoice(
                            label = "Add jittered cache TTLs + p99 latency & pool saturation alerts",
                            detail = "Desynchronize expirations and alert on saturation early.",
                            stabilityDelta = +15,
                            isOptimal = true,
                            outcomeNarrative = "Staff-level closeout! Jittered TTLs eliminate synchronized expiry cliffs, and saturation alerts catch future spikes before users notice.",
                            engineeringLaw = "Synchronization Hazard: Identical TTLs align failures into spikes—always add random jitter to expiration and retry timers."
                        ),
                        StoryChoice(
                            label = "Remove caching entirely so data is always fresh",
                            detail = "Query primary Postgres directly on every storefront view.",
                            stabilityDelta = -15,
                            isOptimal = false,
                            outcomeNarrative = "Without a read cache, normal peak traffic saturates Postgres again—costing 10x more DB hardware.",
                            engineeringLaw = "Read-Heavy Scaling: Serve high-fanout read data from bounded, jittered caches with single-flight miss protection."
                        ),
                        StoryChoice(
                            label = "Double the number of app servers permanently",
                            detail = "Throw more stateless pods at the problem.",
                            stabilityDelta = -10,
                            isOptimal = false,
                            outcomeNarrative = "More stateless pods just double the stampede pressure against the single stateful database next time a key expires.",
                            engineeringLaw = "Amdahl's Bottleneck: Scaling stateless tiers cannot fix a shared stateful bottleneck."
                        )
                    )
                )
            )
        ),
        IncidentStoryChapter(
            id = "story_phantom_oom",
            codeName = "INC-109",
            title = "The Phantom Memory Leak",
            difficultyTag = "MEMORY · 3 DECISIONS",
            briefing = "Two hours after an AI-assisted PR shipped a 'smart response memoizer', worker pods are OOM-killing every 90 minutes in a sawtooth crash loop.",
            scenes = listOf(
                StoryScene(
                    sceneTitle = "1/3 · Audit the Heap Growth",
                    telemetryLine = "RSS Heap: 3.8GB / 4.0GB | GC Pause: 620ms | Restarts: 14",
                    narrative = "You inspect the merged PR. It stores `cache[userId + requestPayload] = fullResponseBytes` inside a global `HashMap` with no size cap or TTL.",
                    choices = listOf(
                        StoryChoice(
                            label = "Replace unbounded HashMap with a fixed-capacity LRU cache",
                            detail = "Bound memory to O(K) entries and evict coldest keys first.",
                            stabilityDelta = +20,
                            isOptimal = true,
                            outcomeNarrative = "Direct hit! Memory plateaued cleanly at 680MB and GC pauses vanished because heap usage is now strictly O(K) bounded.",
                            engineeringLaw = "Unbounded State Law: Any in-memory Map keyed by user input or request ID without an eviction policy is a guaranteed memory leak."
                        ),
                        StoryChoice(
                            label = "Double container RAM from 4GB to 8GB",
                            detail = "Give the HashMap twice as much room.",
                            stabilityDelta = -15,
                            isOptimal = false,
                            outcomeNarrative = "It only delayed the OOM crash from 90 minutes to 3 hours—the linear leak kept climbing relentlessly.",
                            engineeringLaw = "Scaling RAM buys time, never fixes O(N) unbounded memory growth."
                        ),
                        StoryChoice(
                            label = "Force manual garbage collection every 30 seconds",
                            detail = "Call System.gc() on a background timer.",
                            stabilityDelta = -20,
                            isOptimal = false,
                            outcomeNarrative = "GC cannot free objects that are still strongly referenced by the global Map—you only added stop-the-world pauses!",
                            engineeringLaw = "Reachability Law: Garbage collectors only reclaim unreachable memory; strong references in global maps stay alive forever."
                        )
                    )
                ),
                StoryScene(
                    sceneTitle = "2/3 · Fix the Cache Key Cardinality",
                    telemetryLine = "RSS Heap: 690MB | Cache Hit Rate: 2% | CPU: 78%",
                    narrative = "Pods stopped crashing, but your LRU cache hit rate is a dismal 2%! Why? The key includes `requestTimestampMs`, making every request unique.",
                    choices = listOf(
                        StoryChoice(
                            label = "Canonicalize key to `(tenantId, normalizedQuery)` without timestamp",
                            detail = "Hash only deterministic inputs that actually affect output.",
                            stabilityDelta = +20,
                            isOptimal = true,
                            outcomeNarrative = "Boom! Cache hit rate jumped from 2% to 87% and CPU dropped in half because identical queries now actually share cached entries.",
                            engineeringLaw = "Cache Key Soundness: Include every output-determining input (like tenantId for isolation) and strip volatile fields like timestamps."
                        ),
                        StoryChoice(
                            label = "Key solely by `normalizedQuery` across all tenants",
                            detail = "Drop tenantId to maximize sharing.",
                            stabilityDelta = -30,
                            isOptimal = false,
                            outcomeNarrative = "CRITICAL SECURITY BUG! Tenant A just received Tenant B's private data from the shared cache!",
                            engineeringLaw = "Multi-Tenant Isolation Invariant: Never omit authorization/tenant scope from a shared cache key."
                        ),
                        StoryChoice(
                            label = "Increase LRU capacity 10x to hold timestamps",
                            detail = "Keep unique timestamps in a bigger cache.",
                            stabilityDelta = -10,
                            isOptimal = false,
                            outcomeNarrative = "Unique timestamps are never queried twice—a 10x larger cache still has ~2% hit rate.",
                            engineeringLaw = "Temporal Locality: Caching non-repeating keys wastes memory and evicts genuinely hot data."
                        )
                    )
                ),
                StoryScene(
                    sceneTitle = "3/3 · Harden AI-Generated PR Reviews",
                    telemetryLine = "RSS Heap: 640MB | Cache Hit Rate: 87% | Restarts: 0",
                    narrative = "Everything is humming. What invariant check do you add to your team's PR review checklist for future AI-generated code?",
                    choices = listOf(
                        StoryChoice(
                            label = "Require explicit memory bounds, eviction policy, & tenant-scoped keys",
                            detail = "Audit every stateful collection's worst-case growth.",
                            stabilityDelta = +15,
                            isOptimal = true,
                            outcomeNarrative = "Rock-solid engineering culture! AI writes syntax fast, while your first-principles invariants guard production memory and security.",
                            engineeringLaw = "AI-Era Audit Rule: Always verify upper bounds on memory, latency, and authorization scope before merging generated code."
                        ),
                        StoryChoice(
                            label = "Check only that unit tests pass with 3 sample inputs",
                            detail = "If small tests pass, ship it.",
                            stabilityDelta = -15,
                            isOptimal = false,
                            outcomeNarrative = "Tiny 3-item unit tests never trigger unbounded HashMap OOMs or multi-tenant cache collisions.",
                            engineeringLaw = "Scale Blindness: Small happy-path tests hide O(N^2) blowups, memory leaks, and concurrency races."
                        ),
                        StoryChoice(
                            label = "Ban all in-memory caching across every microservice",
                            detail = "Forbid caching everywhere.",
                            stabilityDelta = -10,
                            isOptimal = false,
                            outcomeNarrative = "Over-correcting hurts performance on valid read-heavy paths—bounded, tested caches are a core systems tool.",
                            engineeringLaw = "Engineering Trade-offs: Manage state with clear invariants rather than blanket bans."
                        )
                    )
                )
            )
        ),
        IncidentStoryChapter(
            id = "story_double_charge",
            codeName = "INC-217",
            title = "The Split-Brain Double Charge",
            difficultyTag = "DISTRIBUTED · 3 DECISIONS",
            briefing = "Mobile users on flaky subway Wi-Fi are getting charged TWICE when tapping Pay and retrying after a client timeout.",
            scenes = listOf(
                StoryScene(
                    sceneTitle = "1/3 · Make Retries Safe",
                    telemetryLine = "Duplicate Charges: 48/hr | Mobile Retries: 22%",
                    narrative = "The payment succeeded on the server, but the HTTP response dropped before reaching the phone. The app retried `POST /charge`, charging the card a second time.",
                    choices = listOf(
                        StoryChoice(
                            label = "Require a client-generated Idempotency-Key stored with a DB unique constraint",
                            detail = "Return the original receipt if the same key arrives again.",
                            stabilityDelta = +20,
                            isOptimal = true,
                            outcomeNarrative = "Spot on! Duplicate retries hit the unique key atomically and return the exact cached receipt—zero double charges.",
                            engineeringLaw = "Idempotency Invariant: Over unreliable networks, at-least-once delivery is unavoidable—side effects MUST be idempotent."
                        ),
                        StoryChoice(
                            label = "Disable the Pay button on the phone for 3 seconds",
                            detail = "Rely purely on client UI debouncing.",
                            stabilityDelta = -15,
                            isOptimal = false,
                            outcomeNarrative = "UI debouncing helps double-taps, but network retries after timeouts or app restarts still send duplicate charges!",
                            engineeringLaw = "Never Trust Client Timing: Distributed correctness must be enforced atomically at the server boundary."
                        ),
                        StoryChoice(
                            label = "Check `if (!hasRecentCharge)` in app code before inserting",
                            detail = "Run a SELECT first, then INSERT if empty.",
                            stabilityDelta = -20,
                            isOptimal = false,
                            outcomeNarrative = "TOCTOU race condition! Two concurrent retries both read 'empty' and both executed the charge.",
                            engineeringLaw = "Check-Then-Act Race: Unsynchronized SELECT-then-INSERT fails under concurrency—use atomic DB UNIQUE constraints."
                        )
                    )
                ),
                StoryScene(
                    sceneTitle = "2/3 · Guarantee Receipt Email Delivery",
                    telemetryLine = "Duplicate Charges: 0/hr | Missing Receipts: 3.1%",
                    narrative = "Charges are idempotent now, but when the Kafka broker blips right after DB commit, the order saves while the 'Send Receipt' event is lost forever.",
                    choices = listOf(
                        StoryChoice(
                            label = "Use the Transactional Outbox Pattern in the same DB transaction",
                            detail = "Write order + outbox event atomically, relay asynchronously.",
                            stabilityDelta = +20,
                            isOptimal = true,
                            outcomeNarrative = "Clean distributed systems! The DB transaction guarantees order + event either both commit or both roll back.",
                            engineeringLaw = "Dual-Write Hazard: Writing to DB and Kafka separately cannot be atomic; use Transactional Outbox to bridge them reliably."
                        ),
                        StoryChoice(
                            label = "Publish to Kafka BEFORE committing Postgres",
                            detail = "Reverse the order of operations.",
                            stabilityDelta = -15,
                            isOptimal = false,
                            outcomeNarrative = "Now if Postgres rolls back, customers get a 'Payment Confirmed' email for an order that doesn't exist!",
                            engineeringLaw = "Reversing a dual-write just flips the failure mode—it does not eliminate inconsistency."
                        ),
                        StoryChoice(
                            label = "Ignore Kafka errors silently so checkout feels fast",
                            detail = "Swallow exceptions on publish.",
                            stabilityDelta = -20,
                            isOptimal = false,
                            outcomeNarrative = "Silent data loss! Paid orders never triggered fulfillment and support tickets exploded.",
                            engineeringLaw = "Fail Loudly or Persist Durably: Never silently drop state transitions."
                        )
                    )
                ),
                StoryScene(
                    sceneTitle = "3/3 · Smooth Out Mobile Reconnect Bursts",
                    telemetryLine = "Duplicate Charges: 0/hr | Missing Receipts: 0% | Burst Load: High",
                    narrative = "When a subway train exits a tunnel, 10,000 phones reconnect simultaneously and hammer your idempotent `/charge` endpoint at the exact same second.",
                    choices = listOf(
                        StoryChoice(
                            label = "Add Exponential Backoff with Full Jitter on mobile retries",
                            detail = "Spread retries across randomized widening windows.",
                            stabilityDelta = +15,
                            isOptimal = true,
                            outcomeNarrative = "Mission complete! Traffic smoothed into a clean curve and your payment service stayed under 40% CPU.",
                            engineeringLaw = "Jitter Law: Exponential backoff slows retries, while random jitter breaks herd synchronization."
                        ),
                        StoryChoice(
                            label = "Retry every 100ms on a fixed loop",
                            detail = "Keep polling rapidly until 200 OK.",
                            stabilityDelta = -20,
                            isOptimal = false,
                            outcomeNarrative = "Fixed 100ms polling created a DDoS from your own mobile apps!",
                            engineeringLaw = "Fixed-interval retries create self-inflicted DDoS storms during reconnect events."
                        ),
                        StoryChoice(
                            label = "Never retry failed mobile requests at all",
                            detail = "Make users re-enter card details manually.",
                            stabilityDelta = -10,
                            isOptimal = false,
                            outcomeNarrative = "Checkout conversion tanked on flaky cellular networks—safe idempotent retries with backoff give both UX and safety.",
                            engineeringLaw = "Resilient UX combines idempotent servers with polite, jittered client retries."
                        )
                    )
                )
            )
        )
    )

    val bitLogicChallenges: List<BitLogicChallenge> = listOf(
        BitLogicChallenge(
            id = "bit_rwx",
            title = "Unix Permission Mask",
            prompt = "Toggle bits [8, 4, 2, 1] to build chmod 7 (READ=4 | WRITE=2 | EXEC=1).",
            initialMask = 0b0000,
            targetMask = 0b0111,
            hint = "4 + 2 + 1 = 7 -> turn on the bottom three bits (0111).",
            law = "Bitflags pack multiple booleans into a single integer register using bitwise OR (|) to combine and AND (&) to test."
        ),
        BitLogicChallenge(
            id = "bit_power2",
            title = "Power-of-Two Alignment",
            prompt = "Set the exact single-bit value for decimal 8 (2^3) — notice only ONE bit is 1!",
            initialMask = 0b0101,
            targetMask = 0b1000,
            hint = "Powers of two always have exactly one 1-bit: 8 = 1000 in binary.",
            law = "Because powers of two have a single 1-bit, `n > 0 && (n & (n - 1)) == 0` checks if n is a power of two in O(1) CPU cycle!"
        ),
        BitLogicChallenge(
            id = "bit_xor_flip",
            title = "XOR Mask Inversion",
            prompt = "Start register is 1010 (10). Compute `1010 XOR 0101` to flip alternating bits.",
            initialMask = 0b1010,
            targetMask = 0b1111,
            hint = "XOR outputs 1 wherever bits differ: 1010 ^ 0101 = 1111 (15 / 0xF).",
            law = "XOR is self-inverting: `(a ^ k) ^ k == a`, powering fast parity checks, RAID-5 recovery, and finding the single unique element in O(1) space."
        ),
        BitLogicChallenge(
            id = "bit_clear_lsb",
            title = "Kernighan's Bit Trick",
            prompt = "Register holds 1100 (12). Compute `n & (n - 1)` to clear the lowest set 1-bit!",
            initialMask = 0b1100,
            targetMask = 0b1000,
            hint = "12 is 1100, 11 is 1011. ANDing them clears the rightmost 1 -> 1000 (8).",
            law = "`n & (n - 1)` drops the lowest set bit in 1 instruction—counting set bits (popcount) only loops K times where K = number of 1s!"
        ),
        BitLogicChallenge(
            id = "bit_shift_left",
            title = "Bit-Shift Multiply",
            prompt = "Register holds 0011 (3). Compute `3 << 2` (shift left by 2 positions = multiply by 4).",
            initialMask = 0b0011,
            targetMask = 0b1100,
            hint = "Shifting 0011 left twice moves the 1s to the 8 and 4 slots -> 1100 (12).",
            law = "Shifting left by k multiplies by 2^k in a single ALU cycle; compilers replace constant power-of-two multiplies with bit shifts automatically."
        ),
        BitLogicChallenge(
            id = "bit_isolate_mask",
            title = "Extract Bit-2 Flag",
            prompt = "Packet header is 1101 (13). Compute `1101 & 0100` to isolate ONLY the 4s-place flag.",
            initialMask = 0b1101,
            targetMask = 0b0100,
            hint = "AND with 0100 zeroes every bit except the 4s bit -> 0100 (4).",
            law = "Network headers, GPU shaders, and UTF-8 bytes pack fields tightly; bitmasking (`val & MASK`) extracts flags with zero branching."
        )
    )
}
