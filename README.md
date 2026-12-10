# CodeHop

**Build unbreakable CS first principles in the AI era — in 3 minutes a day.**

CodeHop is a 100% AI-free, offline-friendly Android application built with Kotlin and Jetpack Compose. Designed with a Departure-Mono-inspired retro-hardware aesthetic (**Silkscreen**, **Space Mono**, **Space Grotesk**, **JetBrains Mono**, and **International Signal Orange**), CodeHop sharpens real software engineering fundamentals through active recall, visual machine tracing, and single-player gamification.

---

## Core Features

### 10 First-Principles Learning Tracks
- **CS & Systems**: Data Structures & Algorithms (DSA), System Design (Caching, Sharding, Rate Limiters, Queues, Consistency)
- **Core Languages**: Python, Java, C++, Go, Kotlin, Swift
- **Web & Mobile**: JavaScript, TypeScript
- **Unit Boss Exams**: Timed 90-second, 2-heart, no-hint Boss Challenges at the end of every unit for 2x XP and a Gold Crown.

### Single-Player Gamification & Meta-Loop
- **Invariant Tower (Endless Roguelite)**: Climb endless CS floors with Shields, Fever Combo multipliers (`x1`–`x4`), **Relic Draft Rooms** every 3rd floor, **Guardian Bosses** every 5th floor (3x loot), and a push-your-luck choice to extract with 100% of your vault or risk falling to 40% salvage.
- **Byte Companion Evolution & Gem Loadout**: Level up Byte (`Spark Tadpole` -> `Grandmaster Architect`) and spend earned Gems on **2x XP Boosters**, **Tower Armor (+1 Shield)**, and **Invariant Scanner** hints.
- **Daily Streak Heatmap & Solo Mastery Badges**: 28-day activity heatmap, Streak Freezes, and 8 unlockable solo badges.

### CS Brain Arcade (Critical Thinking Mini-Games)
- **ByteWordle**: 5-letter CS fundamentals Wordle (`STACK`, `QUEUE`, `CACHE`, `MUTEX`, `SHARD`, `INDEX`, etc.) with optional clues and first-principle breakdowns.
- **Incident War Room (Story Mode)**: 3 branching production outage missions (*The 2 AM Checkout Freeze*, *The Phantom Memory Leak*, *The Split-Brain Double Charge*) with live system stability telemetry.
- **Bit Logic**: Tactile 4-bit LED register challenges covering Unix permissions, XOR inversion, bit-shifts, and Kernighan's bit trick.

### Interactive Engineering Labs & Spaced Repetition
- **AI-Code Audit Arena**: Review realistic LLM-generated PR diffs to spot subtle off-by-one, aliasing, race condition, and security bugs—or approve clean code.
- **Big-O Complexity Playground**: Interactive `n`-slider growth chart comparing `O(1)`, `O(log n)`, `O(n)`, `O(n log n)`, and `O(n²)` with real latency estimates.
- **Ground-Up Machine Lab**: 8 frame-by-frame visual tracers (RAM layout, Binary Search, Call Stack, Event Loop, Sliding Window, Hash Buckets, Cache Stampede, Token Bucket).
- **Zen Focus Sprints & Ghost Blitz**: Distraction-free deep-work timer + 60-second Personal Best Ghost speed drills.
- **SM-2 Spaced Repetition & Mistake Vault**: Deterministic forgetting-curve scheduling that resurfaces weak topics automatically.
- **Synthesized Arcade Audio**: Zero-asset, zero-permission PCM audio chimes with a 1-tap mute toggle and automatic Strict Zen silence.

---

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material 3 (Adaptive Light & Dark Themes)
- **Architecture**: MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`)
- **Auth & Persistence**: Instant Local MVP Demo Mode + optional Firebase Auth (Google Sign-In via Jetpack Credential Manager) & Cloud Firestore sync
- **Build System**: Gradle 9.3 (Kotlin DSL), Android Gradle Plugin, `compileSdk 36`, `minSdk 24`

---

## Building Locally

1. Clone the repository and open it in Android Studio (or build from the command line with JDK 17/21).
2. Ensure `debug.keystore` exists at the project root (decode `debug.keystore.base64` if present, or generate one):
   ```bash
   if [ -f debug.keystore.base64 ]; then
     base64 -d debug.keystore.base64 > debug.keystore
   else
     keytool -genkeypair -noprompt -keystore debug.keystore -storepass android \
       -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
       -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
   fi
   ```
3. Build a debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   The APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Automated GitHub Releases (CI/CD)

Every push to `main` (or manual trigger via **Actions -> Build & Publish Production Android Release**) automatically:
1. Checks out the repository and sets up JDK 21 + Gradle caching.
2. Builds the **production Release APK** (`./gradlew assembleRelease` -> `app-release.apk`), signed with your configured upload keystore secrets (or an ephemeral CI upload key if secrets aren't set yet).
3. Creates a versioned **GitHub Release** (`v1.0.<run_number>-<commit_sha>`) with auto-generated release notes and attaches `CodeHop-<tag>-release.apk` directly to the release assets.

### Production Upload Keystore Secrets
To sign every production release with your own consistent upload key (required for in-place updates and Play Console uploads), add these three secrets in **Settings -> Secrets and variables -> Actions**:

| Secret Name | Description |
| :--- | :--- |
| `RELEASE_KEYSTORE_BASE64` | Base64-encoded contents of your upload `.jks` keystore (`base64 -w 0 my-upload-key.jks`) with alias `upload` |
| `STORE_PASSWORD` | Keystore password |
| `KEY_PASSWORD` | Key password for the `upload` alias |
