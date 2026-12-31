package com.example.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Evolving fire tiers unlocked as the user's daily streak grows.
 */
enum class StreakFireTier(
    val title: String,
    val subtitle: String,
    val minDays: Int,
    val outerColorHex: Long,
    val midColorHex: Long,
    val coreColorHex: Long,
    val sparkColorHex: Long
) {
    DORMANT(
        title = "Unlit Ember",
        subtitle = "Complete 1 lesson or story",
        minDays = 0,
        outerColorHex = 0xFF64748B,
        midColorHex = 0xFF94A3B8,
        coreColorHex = 0xFFE2E8F0,
        sparkColorHex = 0xFFCBD5E1
    ),
    AMBER_SPARK(
        title = "Amber Spark",
        subtitle = "Days 1–2",
        minDays = 1,
        outerColorHex = 0xFFFF5722,
        midColorHex = 0xFFFF9600,
        coreColorHex = 0xFFFFF176,
        sparkColorHex = 0xFFFFD54F
    ),
    SOLAR_BLAZE(
        title = "Solar Blaze",
        subtitle = "Days 3–6",
        minDays = 3,
        outerColorHex = 0xFFD50000,
        midColorHex = 0xFFFF6D00,
        coreColorHex = 0xFFFFEA00,
        sparkColorHex = 0xFFFFAB40
    ),
    COBALT_PLASMA(
        title = "Cobalt Plasma",
        subtitle = "Days 7–13",
        minDays = 7,
        outerColorHex = 0xFF2962FF,
        midColorHex = 0xFF00B0FF,
        coreColorHex = 0xFFE0F7FA,
        sparkColorHex = 0xFF80D8FF
    ),
    AMETHYST_NOVA(
        title = "Amethyst Nova",
        subtitle = "Days 14–29",
        minDays = 14,
        outerColorHex = 0xFF6200EA,
        midColorHex = 0xFFE040FB,
        coreColorHex = 0xFFFCE4EC,
        sparkColorHex = 0xFFEA80FC
    ),
    MYTHIC_PHOENIX(
        title = "Mythic Phoenix",
        subtitle = "30+ Days",
        minDays = 30,
        outerColorHex = 0xFF00C853,
        midColorHex = 0xFF00E5FF,
        coreColorHex = 0xFFFFF59D,
        sparkColorHex = 0xFFFFD740
    );

    companion object {
        val UNLOCKABLE_TIERS: List<StreakFireTier> = listOf(
            AMBER_SPARK,
            SOLAR_BLAZE,
            COBALT_PLASMA,
            AMETHYST_NOVA,
            MYTHIC_PHOENIX
        )

        fun forStreak(days: Int, isLit: Boolean): StreakFireTier {
            if (!isLit && days <= 0) return DORMANT
            return when {
                days >= 30 -> MYTHIC_PHOENIX
                days >= 14 -> AMETHYST_NOVA
                days >= 7 -> COBALT_PLASMA
                days >= 3 -> SOLAR_BLAZE
                days >= 1 -> AMBER_SPARK
                else -> DORMANT
            }
        }
    }
}

data class StreakDayStatus(
    val dateKey: String,
    val dayLabel: String,
    val isCompleted: Boolean,
    val isToday: Boolean
)

data class StreakDisplayState(
    val activeCount: Int,
    val longestStreak: Int,
    val isLitToday: Boolean,
    val isAtRisk: Boolean,
    val fireTier: StreakFireTier,
    val recentDays: List<StreakDayStatus>
)

data class StreakRenewalEvent(
    val previousStreak: Int,
    val newStreak: Int,
    val newTier: StreakFireTier,
    val tierUnlocked: Boolean,
    val isFirstSpark: Boolean,
    val sourceLabel: String // "Lesson" or "Story Mission"
)

data class StreakUpdateResult(
    val updatedProfile: UserProfile,
    val renewalEvent: StreakRenewalEvent?
)

object StreakManager {

    private const val PREFS_NAME = "morse_daily_streak_prefs"
    private const val KEY_CURRENT = "current_streak"
    private const val KEY_LONGEST = "longest_streak"
    private const val KEY_LAST_DATE = "last_streak_date"
    private const val KEY_HISTORY = "streak_history_dates"

    private fun dateFormat(): SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun dayLabelFormat(): SimpleDateFormat = SimpleDateFormat("EEE", Locale.US)

    fun todayKey(): String = dateFormat().format(Calendar.getInstance().time)

    fun parseDateMillis(dateKey: String): Long? {
        if (dateKey.isBlank()) return null
        return try {
            val parsed = dateFormat().parse(dateKey) ?: return null
            val cal = Calendar.getInstance().apply {
                time = parsed
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            cal.timeInMillis
        } catch (_: Exception) {
            null
        }
    }

    fun daysBetween(fromDate: String, toDate: String): Int? {
        val fromMs = parseDateMillis(fromDate) ?: return null
        val toMs = parseDateMillis(toDate) ?: return null
        val diffMs = toMs - fromMs
        return TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
    }

    fun evaluateDisplayState(
        profile: UserProfile,
        today: String = todayKey()
    ): StreakDisplayState {
        val gap = daysBetween(profile.lastStreakDate, today)
        val isLitToday = profile.lastStreakDate == today && profile.currentStreak > 0
        val isAtRisk = gap == 1 && profile.currentStreak > 0
        val effectiveStreak = when {
            isLitToday -> profile.currentStreak
            isAtRisk -> profile.currentStreak
            else -> 0
        }
        val historySet = profile.streakHistoryDates.toSet()

        val recentDays = (6 downTo 0).map { daysAgo ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = parseDateMillis(today) ?: System.currentTimeMillis()
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }
            val key = dateFormat().format(cal.time)
            val label = dayLabelFormat().format(cal.time).take(1).uppercase(Locale.US)
            StreakDayStatus(
                dateKey = key,
                dayLabel = label,
                isCompleted = historySet.contains(key) || (key == today && isLitToday),
                isToday = key == today
            )
        }

        val tier = StreakFireTier.forStreak(effectiveStreak, isLit = isLitToday || isAtRisk)

        return StreakDisplayState(
            activeCount = effectiveStreak,
            longestStreak = maxOf(profile.longestStreak, effectiveStreak),
            isLitToday = isLitToday,
            isAtRisk = isAtRisk,
            fireTier = tier,
            recentDays = recentDays
        )
    }

    /**
     * Renews or ignites the daily streak when the user finishes a Lesson or Story Mission.
     */
    fun recordActivityCompletion(
        profile: UserProfile,
        sourceLabel: String,
        today: String = todayKey()
    ): StreakUpdateResult {
        val gap = daysBetween(profile.lastStreakDate, today)

        // Already lit today — ensure today's date is recorded in history, no duplicate popup
        if (profile.lastStreakDate == today && profile.currentStreak > 0) {
            val history = (profile.streakHistoryDates + today).distinct().takeLast(30)
            return StreakUpdateResult(
                updatedProfile = profile.copy(streakHistoryDates = history),
                renewalEvent = null
            )
        }

        val previousStreak = if (gap == 1) profile.currentStreak else 0
        val newStreak = if (gap == 1 && profile.currentStreak > 0) {
            profile.currentStreak + 1
        } else {
            1
        }
        val newLongest = maxOf(profile.longestStreak, newStreak)
        val newHistory = (profile.streakHistoryDates + today).distinct().takeLast(30)

        val previousTier = StreakFireTier.forStreak(previousStreak, isLit = previousStreak > 0)
        val newTier = StreakFireTier.forStreak(newStreak, isLit = true)
        val tierUnlocked = newStreak > 1 && newTier != previousTier

        val updated = profile.copy(
            currentStreak = newStreak,
            longestStreak = newLongest,
            lastStreakDate = today,
            streakHistoryDates = newHistory
        )

        val event = StreakRenewalEvent(
            previousStreak = previousStreak,
            newStreak = newStreak,
            newTier = newTier,
            tierUnlocked = tierUnlocked,
            isFirstSpark = newStreak == 1,
            sourceLabel = sourceLabel
        )

        return StreakUpdateResult(updatedProfile = updated, renewalEvent = event)
    }

    fun saveToLocalPrefs(context: Context, profile: UserProfile) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_CURRENT, profile.currentStreak)
            .putInt(KEY_LONGEST, profile.longestStreak)
            .putString(KEY_LAST_DATE, profile.lastStreakDate)
            .putString(KEY_HISTORY, profile.streakHistoryDates.joinToString(","))
            .apply()
    }

    fun mergeFromLocalPrefs(context: Context, profile: UserProfile): UserProfile {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val localCurrent = prefs.getInt(KEY_CURRENT, 0)
        val localLongest = prefs.getInt(KEY_LONGEST, 0)
        val localLastDate = prefs.getString(KEY_LAST_DATE, "") ?: ""
        val localHistory = (prefs.getString(KEY_HISTORY, "") ?: "")
            .split(",")
            .filter { it.isNotBlank() }

        val mergedHistory = (profile.streakHistoryDates + localHistory).distinct().sorted().takeLast(30)
        val mergedLongest = maxOf(profile.longestStreak, localLongest)

        // Prefer whichever record has the more recent streak date (or higher streak on same date)
        val localIsNewer = localLastDate > profile.lastStreakDate
        val sameDateHigher = localLastDate == profile.lastStreakDate && localCurrent > profile.currentStreak

        return if (localIsNewer || sameDateHigher) {
            profile.copy(
                currentStreak = localCurrent,
                longestStreak = mergedLongest,
                lastStreakDate = localLastDate,
                streakHistoryDates = mergedHistory
            )
        } else {
            profile.copy(
                longestStreak = mergedLongest,
                streakHistoryDates = mergedHistory
            )
        }
    }
}
