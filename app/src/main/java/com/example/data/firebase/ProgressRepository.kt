package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.CodeHopRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ProgressRepository(private val db: FirebaseFirestore) : CodeHopRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userDocRef(uid: String) = db.collection("users").document(uid)

    override fun currentUtcDayKey(nowMs: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(nowMs))
    }

    override suspend fun ensureUserProfile(): Result<UserProfile> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = userDocRef(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserProfile(id = uid, userId = uid)
                Result.success(existing)
            } else {
                val rawName = auth.currentUser?.displayName?.trim().orEmpty()
                val safeName = (if (rawName.isNotBlank()) rawName else "First-Principles Coder")
                    .take(60)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "activeTrackId" to "dsa",
                    "goalType" to GoalType.FIRST_PRINCIPLES.name,
                    "dailyMinutes" to 5L,
                    "preferredMode" to PreferredMode.RECOMMENDED.name,
                    "onboardingDone" to false,
                    "xp" to 0L,
                    "gems" to 50L,
                    "hearts" to 5L,
                    "streakDays" to 0L,
                    "streakFreezes" to 1L,
                    "lastActiveDayKey" to "",
                    "focusMinutesTotal" to 0L,
                    "blitzBestScore" to 0L,
                    "lessonsCompletedTotal" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(
                    UserProfile(
                        id = uid,
                        userId = uid,
                        displayName = safeName
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDocRef(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    override fun observeLessonProgress(): Flow<List<LessonProgressDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/lessonProgress"
        emitAll(
            userDocRef(uid).collection("lessonProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        LessonProgressDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeTopicMastery(): Flow<List<TopicMasteryDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/topicMastery"
        emitAll(
            userDocRef(uid).collection("topicMastery")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        TopicMasteryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeMistakeVault(): Flow<List<MistakeEntryDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/mistakeVault"
        emitAll(
            userDocRef(uid).collection("mistakeVault")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        MistakeEntryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override suspend fun savePersonalization(
        displayName: String,
        activeTrackId: String,
        goalType: GoalType,
        dailyMinutes: Long,
        preferredMode: PreferredMode,
        onboardingDone: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val safeName = displayName.trim().ifBlank { "First-Principles Coder" }.take(60)
            val safeMinutes = dailyMinutes.coerceIn(3L, 60L)
            userDocRef(uid).update(
                mapOf(
                    "displayName" to safeName,
                    "activeTrackId" to activeTrackId,
                    "goalType" to goalType.name,
                    "dailyMinutes" to safeMinutes,
                    "preferredMode" to preferredMode.name,
                    "onboardingDone" to onboardingDone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun switchActiveTrack(trackId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            userDocRef(uid).update(
                mapOf(
                    "activeTrackId" to trackId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateProfileStats(
        xp: Long,
        gems: Long,
        hearts: Long,
        streakDays: Long,
        streakFreezes: Long,
        lastActiveDayKey: String,
        focusMinutesTotal: Long,
        blitzBestScore: Long,
        lessonsCompletedTotal: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            userDocRef(uid).update(
                mapOf(
                    "xp" to xp.coerceIn(0L, 10_000_000L),
                    "gems" to gems.coerceIn(0L, 1_000_000L),
                    "hearts" to hearts.coerceIn(0L, 5L),
                    "streakDays" to streakDays.coerceIn(0L, 10_000L),
                    "streakFreezes" to streakFreezes.coerceIn(0L, 20L),
                    "lastActiveDayKey" to lastActiveDayKey.take(16),
                    "focusMinutesTotal" to focusMinutesTotal.coerceIn(0L, 1_000_000L),
                    "blitzBestScore" to blitzBestScore.coerceIn(0L, 1_000_000L),
                    "lessonsCompletedTotal" to lessonsCompletedTotal.coerceIn(0L, 100_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun upsertLessonProgress(
        lessonId: String,
        trackId: String,
        unitIndex: Int,
        lessonIndex: Int,
        accuracy: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/lessonProgress/$lessonId"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid).collection("lessonProgress").document(lessonId)
            docPath = ref.path
            val snap = ref.get().await()
            val clampedAcc = accuracy.coerceIn(0, 100).toLong()
            if (snap.exists()) {
                val prevCount = (snap.getLong("completedCount") ?: 0L).coerceAtLeast(0L)
                val prevBest = (snap.getLong("bestAccuracy") ?: 0L).coerceIn(0L, 100L)
                val newCount = (prevCount + 1L).coerceAtMost(10_000L)
                val newBest = maxOf(prevBest, clampedAcc)
                val newCrown = when {
                    newCount >= 3L && newBest >= 90L -> 3L
                    newCount >= 2L && newBest >= 80L -> 2L
                    else -> 1L
                }
                ref.update(
                    mapOf(
                        "completedCount" to newCount,
                        "bestAccuracy" to newBest,
                        "crownLevel" to newCrown,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val crown = if (clampedAcc >= 90L) 2L else 1L
                ref.set(
                    mapOf(
                        "trackId" to trackId,
                        "unitIndex" to unitIndex.toLong().coerceIn(0L, 50L),
                        "lessonIndex" to lessonIndex.toLong().coerceIn(0L, 50L),
                        "completedCount" to 1L,
                        "bestAccuracy" to clampedAcc,
                        "crownLevel" to crown,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun upsertTopicMastery(
        topicId: String,
        trackId: String,
        topicName: String,
        principlePillar: String,
        easeFactor: Double,
        intervalDays: Long,
        repetitions: Long,
        masteryScore: Long,
        mistakeCount: Long,
        nextReviewEpochMs: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/topicMastery/$topicId"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid).collection("topicMastery").document(topicId)
            docPath = ref.path
            val snap = ref.get().await()
            val safeEase = easeFactor.coerceIn(1.3, 3.5)
            val safeInterval = intervalDays.coerceIn(0L, 3650L)
            val safeReps = repetitions.coerceIn(0L, 10_000L)
            val safeMastery = masteryScore.coerceIn(0L, 100L)
            val safeMistakes = mistakeCount.coerceIn(0L, 10_000L)
            val safeNext = nextReviewEpochMs.coerceIn(0L, 9_999_999_999_999L)
            val safeTopicName = topicName.trim().ifBlank { "Core Concept" }.take(80)
            val safePillar = principlePillar.trim().ifBlank { "First Principles" }.take(40)

            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "topicName" to safeTopicName,
                        "principlePillar" to safePillar,
                        "easeFactor" to safeEase,
                        "intervalDays" to safeInterval,
                        "repetitions" to safeReps,
                        "masteryScore" to safeMastery,
                        "mistakeCount" to safeMistakes,
                        "nextReviewEpochMs" to safeNext,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "trackId" to trackId,
                        "topicName" to safeTopicName,
                        "principlePillar" to safePillar,
                        "easeFactor" to safeEase,
                        "intervalDays" to safeInterval,
                        "repetitions" to safeReps,
                        "masteryScore" to safeMastery,
                        "mistakeCount" to safeMistakes,
                        "nextReviewEpochMs" to safeNext,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun recordMistake(
        exerciseId: String,
        trackId: String,
        lessonId: String,
        topicId: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/mistakeVault/$exerciseId"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid).collection("mistakeVault").document(exerciseId)
            docPath = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                val prev = (snap.getLong("missCount") ?: 1L).coerceIn(1L, 999L)
                ref.update(
                    mapOf(
                        "missCount" to (prev + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "trackId" to trackId,
                        "lessonId" to lessonId.take(64),
                        "topicId" to topicId.take(64),
                        "missCount" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun clearMistake(exerciseId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/mistakeVault/$exerciseId"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid).collection("mistakeVault").document(exerciseId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
