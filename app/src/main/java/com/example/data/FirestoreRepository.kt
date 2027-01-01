package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository(context: Context) {

    private val firestore: FirebaseFirestore? = runCatching {
        val hasFirebase = FirebaseApp.getApps(context).isNotEmpty() ||
            FirebaseApp.initializeApp(context) != null
        if (!hasFirebase) return@runCatching null

        val resId = context.resources.getIdentifier(
            "firestore_database_id",
            "string",
            context.packageName
        )
        val dbId = if (resId != 0) context.getString(resId) else ""
        if (dbId.isNotBlank()) {
            FirebaseFirestore.getInstance(dbId)
        } else {
            FirebaseFirestore.getInstance()
        }
    }.onFailure { e ->
        Log.w("FirestoreRepo", "Firestore unavailable at startup: ${e.message}")
    }.getOrNull()

    /**
     * Observes real-time user profile data.
     */
    fun observeUserProfile(userId: String): Flow<UserProfile?> = callbackFlow {
        val db = firestore
        if (userId.isBlank() || db == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val docRef = db.collection("users").document(userId)
        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w("FirestoreRepo", "Error observing user profile", error)
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                val profile = snapshot.toObject(UserProfile::class.java)
                trySend(profile)
            } else {
                trySend(null)
            }
        }

        awaitClose { listener.remove() }
    }

    /**
     * Creates or updates user profile in Firestore.
     */
    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        return try {
            val db = firestore ?: return Result.failure(IllegalStateException("Firestore unavailable"))
            if (profile.userId.isBlank()) {
                return Result.failure(IllegalArgumentException("User ID cannot be blank"))
            }

            val data = hashMapOf<String, Any>(
                "userId" to profile.userId,
                "displayName" to profile.displayName,
                "email" to profile.email,
                "level" to profile.level,
                "totalXp" to profile.totalXp,
                "gems" to profile.gems,
                "equippedCostumeId" to profile.equippedCostumeId,
                "unlockedCostumeIds" to profile.unlockedCostumeIds,
                "completedLessonIds" to profile.completedLessonIds,
                "completedMissionIds" to profile.completedMissionIds,
                "quizHighScore" to profile.quizHighScore,
                "quizzesTaken" to profile.quizzesTaken,
                "wpmSetting" to profile.wpmSetting,
                "toneHzSetting" to profile.toneHzSetting,
                "autoPlayAudio" to profile.autoPlayAudio,
                "hapticsEnabled" to profile.hapticsEnabled,
                "currentStreak" to profile.currentStreak,
                "longestStreak" to profile.longestStreak,
                "lastStreakDate" to profile.lastStreakDate,
                "streakHistoryDates" to profile.streakHistoryDates,
                "hearts" to profile.hearts,
                "heartRefillStartMillis" to profile.heartRefillStartMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            db.collection("users")
                .document(profile.userId)
                .set(data, SetOptions.merge())
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e("FirestoreRepo", "Failed to save user profile", e)
            Result.failure(e)
        }
    }

    /**
     * Records a completed quiz result.
     */
    suspend fun recordQuizResult(quizResult: QuizResult): Result<Unit> {
        return try {
            val db = firestore ?: return Result.failure(IllegalStateException("Firestore unavailable"))
            if (quizResult.userId.isBlank()) {
                return Result.failure(IllegalArgumentException("User ID cannot be blank"))
            }

            val docRef = db.collection("quiz_results").document()
            val data = hashMapOf<String, Any>(
                "id" to docRef.id,
                "userId" to quizResult.userId,
                "mode" to quizResult.mode,
                "score" to quizResult.score,
                "totalQuestions" to quizResult.totalQuestions,
                "accuracyPercentage" to quizResult.accuracyPercentage,
                "createdAt" to FieldValue.serverTimestamp()
            )

            docRef.set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e("FirestoreRepo", "Failed to record quiz result", e)
            Result.failure(e)
        }
    }
}
