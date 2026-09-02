package com.conquistafoco.app.feature.diorama

import com.conquistafoco.app.core.assets.MascotState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CapiAnimationTest {
    @Test fun `idle loop walks and rests`() {
        val states = CapiAnimation.timeline(MascotState.IDLE, null).map { it.state }
        assertTrue(MascotState.WALK in states)
        assertTrue(MascotState.SIT in states)
        assertEquals(MascotState.IDLE, states.first())
    }

    @Test fun `pond focus approaches enters and then keeps floating`() {
        val states = CapiAnimation.timeline(MascotState.SWIM_LOOP, "pond").map { it.state }
        assertEquals(listOf(MascotState.WALK, MascotState.ENTER_POND, MascotState.SWIM_LOOP), states)
    }

    @Test fun `bed focus approaches lies down and then sleeps`() {
        val states = CapiAnimation.timeline(MascotState.SLEEP_LOOP, "bed").map { it.state }
        assertEquals(listOf(MascotState.WALK, MascotState.LIE_DOWN, MascotState.SLEEP_LOOP), states)
    }
}
