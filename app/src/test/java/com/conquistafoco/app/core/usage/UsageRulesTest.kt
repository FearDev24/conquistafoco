package com.conquistafoco.app.core.usage

import org.junit.Assert.assertEquals
import org.junit.Test

class UsageRulesTest {
    @Test fun classifiesDailyLimitProgress() {
        val limit = 100
        assertEquals(DailyLimitState.NO_LIMIT, dailyLimitState(5_000, null))
        assertEquals(DailyLimitState.BELOW, dailyLimitState(79 * 60_000L, limit))
        assertEquals(DailyLimitState.NEAR, dailyLimitState(80 * 60_000L, limit))
        assertEquals(DailyLimitState.REACHED, dailyLimitState(100 * 60_000L, limit))
        assertEquals(DailyLimitState.ABOVE, dailyLimitState(101 * 60_000L, limit))
    }

    @Test fun formatsUsageWithoutRoundingUp() {
        assertEquals("0min", formatUsageDuration(59_999))
        assertEquals("25min", formatUsageDuration(25 * 60_000L))
        assertEquals("1h 5min", formatUsageDuration(65 * 60_000L))
    }
}

