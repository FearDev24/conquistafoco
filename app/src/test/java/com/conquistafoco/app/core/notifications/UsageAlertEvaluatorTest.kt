package com.conquistafoco.app.core.notifications

import com.conquistafoco.app.core.data.UsageAlertRuntimeState
import com.conquistafoco.app.core.usage.CurrentUsageSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UsageAlertEvaluatorTest {
    private val thresholds = listOf(10, 20, 30, 45, 60)

    @Test fun emitsThresholdOnlyOncePerSession() {
        val session = CurrentUsageSession("social.app", 1_000L, 20 * 60_000L)
        val first = evaluateUsageAlert(session, UsageAlertRuntimeState(), thresholds, 2_000L)
        assertEquals(20, first.decision?.thresholdMinutes)
        assertEquals(setOf(10, 20), first.state.triggeredThresholdsMinutes)

        val repeated = evaluateUsageAlert(session, first.state, thresholds, 3_000L)
        assertNull(repeated.decision)
    }

    @Test fun resetsDeduplicationForANewSession() {
        val previous = UsageAlertRuntimeState("social.app", 1_000L, setOf(10), 0L)
        val newSession = CurrentUsageSession("social.app", 9_000L, 10 * 60_000L)
        val evaluation = evaluateUsageAlert(newSession, previous, thresholds, 10_000L)
        assertEquals(10, evaluation.decision?.thresholdMinutes)
    }

    @Test fun snoozePostponesNextIntervention() {
        val session = CurrentUsageSession("social.app", 1_000L, 30 * 60_000L)
        val previous = UsageAlertRuntimeState("social.app", 1_000L, setOf(10, 20), 100_000L)
        assertNull(evaluateUsageAlert(session, previous, thresholds, 99_999L).decision)
        assertEquals(30, evaluateUsageAlert(session, previous, thresholds, 100_000L).decision?.thresholdMinutes)
    }
}

