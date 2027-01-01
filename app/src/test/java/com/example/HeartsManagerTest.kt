package com.example

import com.example.data.HeartsManager
import com.example.data.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HeartsManagerTest {

    @Test
    fun loseHeart_decrementsAndStartsThreeHourTimer() {
        val base = UserProfile(hearts = 5, heartRefillStartMillis = 0L)
        val t0 = 1_000_000L

        val afterOne = HeartsManager.loseHeart(base, nowMillis = t0)
        assertEquals(4, afterOne.hearts)
        assertEquals(t0, afterOne.heartRefillStartMillis)

        val afterTwo = HeartsManager.loseHeart(afterOne, nowMillis = t0 + 10_000L)
        assertEquals(3, afterTwo.hearts)
        // Timer anchor stays fixed so refill completes 3 hours after first heart lost
        assertEquals(t0, afterTwo.heartRefillStartMillis)
    }

    @Test
    fun autoRefill_restoresAllHeartsAfterThreeHours() {
        val t0 = 1_000_000L
        val depleted = UserProfile(hearts = 2, heartRefillStartMillis = t0)

        val beforeThreeHours = HeartsManager.evaluateState(
            depleted,
            nowMillis = t0 + HeartsManager.REFILL_INTERVAL_MS - 60_000L
        )
        assertEquals(2, beforeThreeHours.currentHearts)
        assertFalse(beforeThreeHours.isFull)
        assertEquals("00:01:00", beforeThreeHours.formattedCountdown())

        val afterThreeHours = HeartsManager.evaluateState(
            depleted,
            nowMillis = t0 + HeartsManager.REFILL_INTERVAL_MS
        )
        assertEquals(HeartsManager.MAX_HEARTS, afterThreeHours.currentHearts)
        assertTrue(afterThreeHours.isFull)
        assertEquals(0L, afterThreeHours.refillRemainingMs)
    }

    @Test
    fun refillWithGems_spendsGemsAndRestoresFullHearts() {
        val now = 10_000L
        val low = UserProfile(hearts = 1, gems = 100, heartRefillStartMillis = 5000L)
        val refilled = HeartsManager.refillWithGems(low, cost = 35, nowMillis = now)
        assertNotNull(refilled)
        assertEquals(5, refilled!!.hearts)
        assertEquals(65, refilled.gems)
        assertEquals(0L, refilled.heartRefillStartMillis)

        val tooPoor = UserProfile(hearts = 1, gems = 10, heartRefillStartMillis = 5000L)
        assertNull(HeartsManager.refillWithGems(tooPoor, cost = 35, nowMillis = now))
    }

    @Test
    fun gainHeart_incrementsAndClearsTimerWhenFull() {
        val now = 10_000L
        val four = UserProfile(hearts = 4, heartRefillStartMillis = 5000L)
        val full = HeartsManager.gainHeart(four, amount = 1, nowMillis = now)
        assertEquals(5, full.hearts)
        assertEquals(0L, full.heartRefillStartMillis)
    }
}
