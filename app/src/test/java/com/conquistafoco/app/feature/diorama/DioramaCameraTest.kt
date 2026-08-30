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

    @Test fun initialSceneHasFrozenSlotRange() {
        assertTrue(InitialDioramaScene.slots.size in 10..15)
        assertEquals(2f, InitialDioramaScene.worldWidthInViewports)
    }
}

