package com.conquistafoco.app.feature.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeFormattingTest {
    @Test fun formatsFocusClock() {
        assertEquals("00:00", formatClock(0))
        assertEquals("01:05", formatClock(65))
        assertEquals("60:00", formatClock(3_600))
    }

    @Test fun formatsCompletedMinutesInSingularAndPlural() {
        assertEquals("1 minuto conquistado.", formatCompletedMinutes(1))
        assertEquals("25 minutos conquistados.", formatCompletedMinutes(25))
    }
}
