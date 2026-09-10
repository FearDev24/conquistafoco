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
        assertEquals(CapiAnimation.IDLE_LEFT_OFFSET, timeline.first().xOffset)
        assertEquals(CapiAnimation.IDLE_RIGHT_OFFSET, timeline[1].xOffset)
    }

    @Test fun `pond focus approaches enters and then keeps floating`() {
        val timeline = CapiAnimation.timeline(MascotState.SWIM_LOOP, "pond")
        val states = timeline.map { it.state }
        assertEquals(listOf(MascotState.WALK, MascotState.WALK, MascotState.ENTER_POND, MascotState.SWIM_LOOP), states)
        assertEquals(CapiAnimation.POND_WALK_START_OFFSET, timeline.first().xOffset)
        assertEquals(CapiAnimation.APPROACH_LEAD_IN_MILLIS, timeline.first().durationMillis)
        assertEquals(CapiAnimation.POND_EDGE_OFFSET, timeline[1].xOffset)
        assertEquals(CapiAnimation.APPROACH_WALK_MILLIS, timeline[1].durationMillis)
        assertEquals(CapiAnimation.POND_EDGE_OFFSET, timeline[2].xOffset)
        assertEquals(false, timeline.first().snapPosition)
        assertEquals(false, timeline[2].snapPosition)
        assertEquals(null, timeline[2].movementDurationMillis)
        assertEquals(true, timeline[3].snapPosition)
        assertEquals(listOf(false, false, false, false), timeline.map { it.facingLeft })
    }

    @Test fun `pond horizontal movement follows takeoff through water impact`() {
        assertEquals(CapiAnimation.POND_EDGE_OFFSET, CapiAnimation.pondEntryOffset(0))
        assertEquals(CapiAnimation.POND_EDGE_OFFSET, CapiAnimation.pondEntryOffset(CapiAnimation.POND_JUMP_START_FRAME))
        assertEquals(true, CapiAnimation.pondEntryOffset(4) > CapiAnimation.POND_EDGE_OFFSET)
        assertEquals(true, CapiAnimation.pondEntryOffset(4) < 0f)
        assertEquals(0f, CapiAnimation.pondEntryOffset(CapiAnimation.POND_JUMP_IMPACT_FRAME))
        assertEquals(0f, CapiAnimation.pondEntryOffset(17))
    }

    @Test fun `pond settles vertically before float loop begins`() {
        assertEquals(0f, CapiAnimation.pondSettleProgress(CapiAnimation.POND_JUMP_IMPACT_FRAME))
        assertEquals(true, CapiAnimation.pondSettleProgress(12) in .49f..51f)
        assertEquals(1f, CapiAnimation.pondSettleProgress(CapiAnimation.POND_ENTRY_FINAL_FRAME))
        assertEquals(1f, CapiAnimation.pondSettleProgress(30))
    }

    @Test fun `front pond edge appears only from water impact onward`() {
        assertEquals(false, CapiAnimation.showsPondForeground(MascotState.WALK, 11))
        assertEquals(false, CapiAnimation.showsPondForeground(MascotState.ENTER_POND, 6))
        assertEquals(true, CapiAnimation.showsPondForeground(MascotState.ENTER_POND, 7))
        assertEquals(true, CapiAnimation.showsPondForeground(MascotState.SWIM_LOOP, 0))
    }

    @Test fun `front bed edge appears while Capi lies down or sleeps`() {
        assertEquals(false, CapiAnimation.showsBedForeground(MascotState.WALK))
        assertEquals(true, CapiAnimation.showsBedForeground(MascotState.LIE_DOWN))
        assertEquals(true, CapiAnimation.showsBedForeground(MascotState.SLEEP_LOOP))
    }

    @Test fun `idle roaming stays inside corridor between bed and pond`() {
        val timeline = CapiAnimation.timeline(MascotState.IDLE, null)
        val leftmostIdlePosition = InitialDioramaScene.idleAnchor.x + timeline.minOf { it.xOffset }
        val rightmostIdlePosition = InitialDioramaScene.idleAnchor.x + timeline.maxOf { it.xOffset }
        val bedRightEdge = InitialDioramaScene.bedAnchor.x + DioramaLayout.BED_COLLISION_HALF_WIDTH
        val pondLeftEdge = InitialDioramaScene.pondApproach.x - DioramaLayout.POND_COLLISION_HALF_WIDTH

        assertEquals(true, leftmostIdlePosition > bedRightEdge)
        assertEquals(true, rightmostIdlePosition < pondLeftEdge)
    }

    @Test fun `bed focus approaches lies down and then sleeps`() {
        val timeline = CapiAnimation.timeline(MascotState.SLEEP_LOOP, "bed")
        val states = timeline.map { it.state }
        assertEquals(listOf(MascotState.WALK, MascotState.WALK, MascotState.LIE_DOWN, MascotState.SLEEP_LOOP), states)
        assertEquals(CapiAnimation.BED_WALK_START_OFFSET, timeline[0].xOffset)
        assertEquals(InitialDioramaScene.idleAnchor.x, InitialDioramaScene.bedAnchor.x + timeline[0].xOffset)
        assertEquals(CapiAnimation.BED_CENTER_OFFSET, timeline[1].xOffset)
        assertEquals(true, timeline.all { it.facingLeft })
        assertEquals(CapiAnimation.APPROACH_WALK_MILLIS, timeline[1].durationMillis)
        assertEquals(listOf(0f, 0f, 0f), timeline.drop(1).map { it.xOffset })
        assertEquals(null, timeline[2].movementDurationMillis)
    }

    @Test fun `focus approaches begin at idle corridor center`() {
        val pond = CapiAnimation.timeline(MascotState.SWIM_LOOP, "pond")
        val bed = CapiAnimation.timeline(MascotState.SLEEP_LOOP, "bed")

        assertEquals(InitialDioramaScene.idleAnchor.x, InitialDioramaScene.pondApproach.x + pond.first().xOffset)
        assertEquals(InitialDioramaScene.idleAnchor.x, InitialDioramaScene.bedAnchor.x + bed.first().xOffset)
        assertEquals(false, pond.first().snapPosition)
        assertEquals(false, bed.first().snapPosition)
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

}
