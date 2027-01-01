package com.example.data

import android.content.Context
import java.util.Locale

data class HeartsState(
    val currentHearts: Int,
    val maxHearts: Int = HeartsManager.MAX_HEARTS,
    val refillRemainingMs: Long = 0L,
    val gemRefillCost: Int = HeartsManager.HEART_REFILL_GEM_COST
) {
    val isFull: Boolean get() = currentHearts >= maxHearts
    val isEmpty: Boolean get() = currentHearts <= 0

    fun formattedCountdown(): String {
        if (isFull || refillRemainingMs <= 0L) return "00:00:00"
        val totalSeconds = (refillRemainingMs + 999L) / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
}

/**
 * Manages Duolingo-style hearts (max 5):
 * - Wrong answer subtracts 1 heart and starts the 3-hour auto-refill timer if not running.
 * - Hearts automatically refill to 5 every 3 hours.
 * - Completing a successful lesson grants +1 heart.
 * - Users can refill all hearts immediately using gems.
 */
object HeartsManager {
    const val MAX_HEARTS = 5
    const val REFILL_INTERVAL_MS = 3L * 60L * 60L * 1000L // 3 hours
    const val HEART_REFILL_GEM_COST = 35

    private const val PREFS_NAME = "morse_hearts_prefs"
    private const val KEY_HEARTS = "hearts_count"
    private const val KEY_REFILL_START = "heart_refill_start_millis"
    private const val KEY_INITIALIZED = "hearts_initialized"

    /**
     * Evaluates current heart state, applying automatic 3-hour refill if due.
     */
    fun applyAutoRefill(
        profile: UserProfile,
        nowMillis: Long = System.currentTimeMillis()
    ): UserProfile {
        val clamped = profile.hearts.coerceIn(0, MAX_HEARTS)
        if (clamped >= MAX_HEARTS) {
            return if (profile.hearts != MAX_HEARTS || profile.heartRefillStartMillis != 0L) {
                profile.copy(hearts = MAX_HEARTS, heartRefillStartMillis = 0L)
            } else {
                profile
            }
        }
        val start = profile.heartRefillStartMillis
        if (start <= 0L) {
            return profile.copy(hearts = clamped, heartRefillStartMillis = nowMillis)
        }
        val elapsed = nowMillis - start
        return if (elapsed >= REFILL_INTERVAL_MS) {
            profile.copy(hearts = MAX_HEARTS, heartRefillStartMillis = 0L)
        } else if (profile.hearts != clamped) {
            profile.copy(hearts = clamped)
        } else {
            profile
        }
    }

    fun evaluateState(
        profile: UserProfile,
        nowMillis: Long = System.currentTimeMillis()
    ): HeartsState {
        val normalized = applyAutoRefill(profile, nowMillis)
        val remaining = if (normalized.hearts >= MAX_HEARTS || normalized.heartRefillStartMillis <= 0L) {
            0L
        } else {
            (REFILL_INTERVAL_MS - (nowMillis - normalized.heartRefillStartMillis)).coerceAtLeast(0L)
        }
        return HeartsState(
            currentHearts = normalized.hearts,
            maxHearts = MAX_HEARTS,
            refillRemainingMs = remaining,
            gemRefillCost = HEART_REFILL_GEM_COST
        )
    }

    fun loseHeart(
        profile: UserProfile,
        nowMillis: Long = System.currentTimeMillis()
    ): UserProfile {
        val normalized = applyAutoRefill(profile, nowMillis)
        val newHearts = (normalized.hearts - 1).coerceAtLeast(0)
        val refillStart = when {
            newHearts >= MAX_HEARTS -> 0L
            normalized.heartRefillStartMillis > 0L -> normalized.heartRefillStartMillis
            else -> nowMillis
        }
        return normalized.copy(
            hearts = newHearts,
            heartRefillStartMillis = refillStart
        )
    }

    fun gainHeart(
        profile: UserProfile,
        amount: Int = 1,
        nowMillis: Long = System.currentTimeMillis()
    ): UserProfile {
        val normalized = applyAutoRefill(profile, nowMillis)
        val newHearts = (normalized.hearts + amount).coerceIn(0, MAX_HEARTS)
        val refillStart = if (newHearts >= MAX_HEARTS) 0L else normalized.heartRefillStartMillis
        return normalized.copy(
            hearts = newHearts,
            heartRefillStartMillis = refillStart
        )
    }

    fun refillWithGems(
        profile: UserProfile,
        cost: Int = HEART_REFILL_GEM_COST,
        nowMillis: Long = System.currentTimeMillis()
    ): UserProfile? {
        val normalized = applyAutoRefill(profile, nowMillis)
        if (normalized.hearts >= MAX_HEARTS || normalized.gems < cost) return null
        return normalized.copy(
            gems = normalized.gems - cost,
            hearts = MAX_HEARTS,
            heartRefillStartMillis = 0L
        )
    }

    fun saveToLocalPrefs(context: Context, profile: UserProfile) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_INITIALIZED, true)
            .putInt(KEY_HEARTS, profile.hearts.coerceIn(0, MAX_HEARTS))
            .putLong(KEY_REFILL_START, profile.heartRefillStartMillis)
            .apply()
    }

    fun mergeFromLocalPrefs(
        context: Context,
        profile: UserProfile,
        nowMillis: Long = System.currentTimeMillis()
    ): UserProfile {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_INITIALIZED, false)) {
            return applyAutoRefill(profile, nowMillis)
        }
        val localHearts = prefs.getInt(KEY_HEARTS, MAX_HEARTS).coerceIn(0, MAX_HEARTS)
        val localStart = prefs.getLong(KEY_REFILL_START, 0L)
        return applyAutoRefill(
            profile.copy(
                hearts = localHearts,
                heartRefillStartMillis = localStart
            ),
            nowMillis
        )
    }
}
