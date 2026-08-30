package com.conquistafoco.app.feature.statistics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecoveredTimeCalculatorTest {
    @Test fun `requires at least three usable baseline days`() {
        assertNull(RecoveredTimeCalculator.estimate(30, listOf(60, 0, 60)))
    }

    @Test fun `estimates positive difference from recent average`() {
        val result = RecoveredTimeCalculator.estimate(30, listOf(60, 90, 30))
        assertEquals(30L, result?.millis)
        assertEquals(60L, result?.baselineAverageMillis)
        assertEquals(3, result?.comparedDays)
    }

    @Test fun `never reports negative recovered time`() {
        assertEquals(0L, RecoveredTimeCalculator.estimate(100, listOf(60, 60, 60))?.millis)
    }
}
