package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FunFirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun safeDisplayName(): String =
        (auth.currentUser?.displayName?.trim()?.takeIf { it.isNotEmpty() } ?: "Danish Player").take(60)

    fun observeProfile(): Flow<FunStats> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    val profile = snapshot.toObject(
                        UserArcadeProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                    profile?.toFunStats() ?: FunStats()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    fun observeRecentSessions(): Flow<List<GameSession>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/gameSessions"
        emitAll(
            db.collection("users").document(uid)
                .collection("gameSessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GameSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    suspend fun ensureUserProfile(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeDisplayName(),
                    "totalXp" to 0L,
                    "gamesPlayed" to 0L,
                    "bestTapBlitz" to 0L,
                    "bestMemoryMoves" to 0L,
                    "bestQuizScore" to 0L,
                    "bestColorClash" to 0L,
                    "totalSpins" to 0L,
                    "currentStreak" to 1L,
                    "lastActiveDayEpoch" to (System.currentTimeMillis() / MILLIS_PER_DAY),
                    "favoriteLaughIds" to emptyList<String>(),
                    "customWheelItems" to FunStats().customWheelItems.take(12),
                    "hapticsEnabled" to true,
                    "darkModeOverride" to "system",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordGameResult(
        current: FunStats,
        game: MiniGameId,
        rawScore: Int,
        rawXp: Int,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            ensureUserProfile().getOrThrow()
            val score = rawScore.coerceIn(0, 100_000)
            val xpEarned = rawXp.coerceIn(0, 5_000)
            val today = System.currentTimeMillis() / MILLIS_PER_DAY
            val nextStreak = computeNextStreak(current.currentStreak, current.lastActiveDayEpoch, today)

            val updates = mutableMapOf<String, Any>(
                "displayName" to safeDisplayName(),
                "totalXp" to (current.totalXp + xpEarned).coerceIn(0, 10_000_000).toLong(),
                "gamesPlayed" to (current.gamesPlayed + 1).coerceIn(0, 1_000_000).toLong(),
                "currentStreak" to nextStreak.toLong(),
                "lastActiveDayEpoch" to today,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            when (game) {
                MiniGameId.TAP_BLITZ -> {
                    val best = maxOf(current.bestTapBlitz, score).coerceIn(0, 10_000)
                    updates["bestTapBlitz"] = best.toLong()
                }
                MiniGameId.MEMORY_FLIP -> {
                    val prev = current.bestMemoryMoves
                    val best = if (score > 0 && (prev == 0 || score < prev)) score else prev
                    updates["bestMemoryMoves"] = best.coerceIn(0, 1_000).toLong()
                }
                MiniGameId.QUICK_QUIZ -> {
                    val best = maxOf(current.bestQuizScore, score).coerceIn(0, 10)
                    updates["bestQuizScore"] = best.toLong()
                }
                MiniGameId.COLOR_CLASH -> {
                    val best = maxOf(current.bestColorClash, score).coerceIn(0, 10_000)
                    updates["bestColorClash"] = best.toLong()
                }
            }

            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val sessionRef = userRef.collection("gameSessions").document()
            val sessionPayload = mapOf(
                "gameId" to game.name,
                "score" to score.toLong(),
                "xpEarned" to xpEarned.toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
            )

            val batch = db.batch()
            batch.update(userRef, updates)
            batch.set(sessionRef, sessionPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordSpin(current: FunStats): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            ensureUserProfile().getOrThrow()
            val today = System.currentTimeMillis() / MILLIS_PER_DAY
            val nextStreak = computeNextStreak(current.currentStreak, current.lastActiveDayEpoch, today)
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "totalSpins" to (current.totalSpins + 1).coerceIn(0, 1_000_000).toLong(),
                    "totalXp" to (current.totalXp + 10).coerceIn(0, 10_000_000).toLong(),
                    "currentStreak" to nextStreak.toLong(),
                    "lastActiveDayEpoch" to today,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateFavoriteLaughs(favoriteIds: Set<String>): Result<Unit> =
        updatePrefsField("favoriteLaughIds", favoriteIds.toList().take(100))

    suspend fun updateCustomWheelItems(items: List<String>): Result<Unit> =
        updatePrefsField("customWheelItems", items.map { it.trim().take(28) }.filter { it.isNotEmpty() }.take(12))

    suspend fun updateHaptics(enabled: Boolean): Result<Unit> =
        updatePrefsField("hapticsEnabled", enabled)

    suspend fun updateDarkModeOverride(mode: String): Result<Unit> {
        val safeMode = if (mode in setOf("system", "light", "dark")) mode else "system"
        return updatePrefsField("darkModeOverride", safeMode)
    }

    private suspend fun updatePrefsField(field: String, value: Any): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            ensureUserProfile().getOrThrow()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    field to value,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resetAllStats(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            ensureUserProfile().getOrThrow()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "totalXp" to 0L,
                    "gamesPlayed" to 0L,
                    "bestTapBlitz" to 0L,
                    "bestMemoryMoves" to 0L,
                    "bestQuizScore" to 0L,
                    "bestColorClash" to 0L,
                    "totalSpins" to 0L,
                    "currentStreak" to 1L,
                    "lastActiveDayEpoch" to (System.currentTimeMillis() / MILLIS_PER_DAY),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private fun computeNextStreak(current: Int, lastDay: Long, today: Long): Int = when {
        lastDay == 0L -> 1
        today == lastDay -> current.coerceAtLeast(1)
        today == lastDay + 1L -> (current + 1).coerceIn(1, 10_000)
        else -> 1
    }

    companion object {
        private const val MILLIS_PER_DAY = 86_400_000L
    }
}
