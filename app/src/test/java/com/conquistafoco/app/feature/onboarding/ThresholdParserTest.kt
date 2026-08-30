package com.conquistafoco.app.feature.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ThresholdParserTest {
    @Test fun normalizesGlobalThresholds() {
        assertEquals(listOf(10, 20, 45), parseThresholds("45, 10, 20, 10"))
    }

    @Test fun rejectsInvalidOrEmptyValues() {
        assertNull(parseThresholds("10, texto"))
        assertNull(parseThresholds(""))
        assertNull(parseThresholds("0, 10"))
    }
}

