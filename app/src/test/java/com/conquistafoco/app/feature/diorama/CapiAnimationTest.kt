package com.conquistafoco.app.feature.diorama

import com.conquistafoco.app.core.assets.MascotState
import org.junit.Assert.assertEquals
import org.junit.Test

class CapiAnimationTest {
    @Test fun `idle alternates video rest and mirrored roaming`() {
        val timeline = CapiAnimation.timeline(MascotState.IDLE, null)
        assertEquals(listOf(MascotState.IDLE, MascotState.WALK, MascotState.IDLE, MascotState.WALK), timeline.map { it.state })
        assertEquals(listOf(false, false, false, true), timeline.map { it.facingLeft })
        assertEquals(timeline.first().xOffset, timeline.last().xOffset)
    }

    @Test fun `pond focus approaches enters and then keeps floating`() {
        val timeline = CapiAnimation.timeline(MascotState.SWIM_LOOP, "pond")
        val states = timeline.map { it.state }
        assertEquals(listOf(MascotState.WALK, MascotState.WALK, MascotState.ENTER_POND, MascotState.SWIM_LOOP), states)
        assertEquals(CapiAnimation.POND_WALK_START_OFFSET, timeline.first().xOffset)
        assertEquals(2_000L, timeline.first().durationMillis)
        assertEquals(CapiAnimation.POND_EDGE_OFFSET, timeline[1].xOffset)
        assertEquals(0f, timeline[2].xOffset)
        assertEquals(true, timeline.first().snapPosition)
        assertEquals(true, timeline[2].snapPosition)
        assertEquals(true, timeline[3].snapPosition)
    }

    @Test fun `idle roaming never crosses the pond`() {
        val rightmostIdlePosition = .10f + CapiAnimation.timeline(MascotState.IDLE, null).maxOf { it.xOffset }
        val pondLeftEdge = InitialDioramaScene.pondApproach.x - DioramaLayout.POND_COLLISION_HALF_WIDTH

        assertEquals(true, rightmostIdlePosition < pondLeftEdge)
    }

    @Test fun `bed focus approaches lies down and then sleeps`() {
        val states = CapiAnimation.timeline(MascotState.SLEEP_LOOP, "bed").map { it.state }
        assertEquals(listOf(MascotState.WALK, MascotState.LIE_DOWN, MascotState.SLEEP_LOOP), states)
    }

    @Test fun `pond removes leaves exactly while Capi enters or occupies it`() {
        assertEquals("leaves", CapiAnimation.pondVariant(MascotState.WALK))
        assertEquals("leaves", CapiAnimation.pondVariant(MascotState.ENTER_POND, 0))
        assertEquals("leaves", CapiAnimation.pondVariant(MascotState.ENTER_POND, 3))
        assertEquals("clear", CapiAnimation.pondVariant(MascotState.ENTER_POND, 4))
        assertEquals("clear", CapiAnimation.pondVariant(MascotState.SWIM_LOOP))
        assertEquals("clear", CapiAnimation.pondVariant(MascotState.EXIT_POND))
        assertEquals("leaves", CapiAnimation.pondVariant(MascotState.IDLE))
    }

    @Test fun `pond entry anchor moves from edge to center with sprite frames`() {
        assertEquals(CapiAnimation.POND_ENTRY_ANCHOR_OFFSET, CapiAnimation.entryAnchorOffset(MascotState.ENTER_POND, 0), .0001f)
        assertEquals(0f, CapiAnimation.entryAnchorOffset(MascotState.ENTER_POND, 10), .0001f)
        assertEquals(0f, CapiAnimation.entryAnchorOffset(MascotState.WALK, 0), .0001f)
    }
}
