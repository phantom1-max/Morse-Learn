package com.example

import com.example.data.StreakFireTier
import com.example.data.StreakManager
import com.example.data.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StreakManagerTest {

    @Test
    fun firstActivityIgnitesDayOneStreak() {
        val profile = UserProfile()
        val result = StreakManager.recordActivityCompletion(profile, "Lesson", today = "2026-12-31")

        assertEquals(1, result.updatedProfile.currentStreak)
        assertEquals(1, result.updatedProfile.longestStreak)
        assertEquals("2026-12-31", result.updatedProfile.lastStreakDate)
        assertNotNull(result.renewalEvent)
        assertTrue(result.renewalEvent!!.isFirstSpark)
        assertEquals(StreakFireTier.AMBER_SPARK, result.renewalEvent!!.newTier)
    }

    @Test
    fun sameDayReplayDoesNotDoubleCount() {
        val initial = UserProfile(
            currentStreak = 3,
            longestStreak = 5,
            lastStreakDate = "2026-12-31",
            streakHistoryDates = listOf("2026-12-29", "2026-12-30", "2026-12-31")
        )
        val result = StreakManager.recordActivityCompletion(initial, "Story Mission", today = "2026-12-31")

        assertEquals(3, result.updatedProfile.currentStreak)
        assertEquals(5, result.updatedProfile.longestStreak)
        assertNull(result.renewalEvent)
    }

    @Test
    fun consecutiveDayRenewsStreakAndUnlocksSolarBlaze() {
        val initial = UserProfile(
            currentStreak = 2,
            longestStreak = 2,
            lastStreakDate = "2026-12-30",
            streakHistoryDates = listOf("2026-12-29", "2026-12-30")
        )
        val result = StreakManager.recordActivityCompletion(initial, "Story Mission", today = "2026-12-31")

        assertEquals(3, result.updatedProfile.currentStreak)
        assertEquals(3, result.updatedProfile.longestStreak)
        assertNotNull(result.renewalEvent)
        assertTrue(result.renewalEvent!!.tierUnlocked)
        assertEquals(StreakFireTier.SOLAR_BLAZE, result.renewalEvent!!.newTier)
    }

    @Test
    fun missedDayResetsStreakToOneOnRenewal() {
        val initial = UserProfile(
            currentStreak = 10,
            longestStreak = 10,
            lastStreakDate = "2026-12-28",
            streakHistoryDates = listOf("2026-12-28")
        )
        val display = StreakManager.evaluateDisplayState(initial, today = "2026-12-31")
        assertEquals(0, display.activeCount)
        assertFalse(display.isLitToday)
        assertFalse(display.isAtRisk)
        assertEquals(StreakFireTier.DORMANT, display.fireTier)

        val result = StreakManager.recordActivityCompletion(initial, "Lesson", today = "2026-12-31")
        assertEquals(1, result.updatedProfile.currentStreak)
        assertEquals(10, result.updatedProfile.longestStreak)
    }

    @Test
    fun yesterdayStreakShowsAtRiskUntilRenewed() {
        val initial = UserProfile(
            currentStreak = 7,
            longestStreak = 7,
            lastStreakDate = "2026-12-30",
            streakHistoryDates = listOf("2026-12-30")
        )
        val display = StreakManager.evaluateDisplayState(initial, today = "2026-12-31")
        assertEquals(7, display.activeCount)
        assertFalse(display.isLitToday)
        assertTrue(display.isAtRisk)
        assertEquals(StreakFireTier.COBALT_PLASMA, display.fireTier)
    }
}
