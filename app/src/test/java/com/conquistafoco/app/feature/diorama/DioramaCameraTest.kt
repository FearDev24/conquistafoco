package com.conquistafoco.app.feature.diorama

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DioramaCameraTest {
    @Test fun cameraNeverLeavesWorldBounds() {
        assertEquals(0f, DioramaCamera.clampX(-20f, 200f, 100f))
        assertEquals(100f, DioramaCamera.clampX(150f, 200f, 100f))
    }

    @Test fun findCapiCentersOnlyHorizontalCamera() {
        assertEquals(70f, DioramaCamera.centeredOn(120f, 200f, 100f))
    }

    @Test fun `world stays two viewports wide on tall phones`() {
        assertEquals(800f, DioramaLayout.worldWidth(400f, 1000f, 1915, 821), .1f)
    }

    @Test fun `all mascot poses share one pixel scale`() {
        val scale = DioramaLayout.spriteScale(1000f)
        assertEquals(130f, 251f * scale, .01f)
        assertEquals(125.8f, 243f * scale, .1f)
    }

    @Test fun `props align by their bottom edge`() {
        assertEquals(700f, DioramaLayout.topFromBaseline(830f, 130f), .01f)
    }

    @Test fun initialSceneHasFrozenSlotRange() {
        assertTrue(InitialDioramaScene.slots.size in 10..15)
        assertEquals(2f, InitialDioramaScene.worldWidthInViewports)
    }
}
