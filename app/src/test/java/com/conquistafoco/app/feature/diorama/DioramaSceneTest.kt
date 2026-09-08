package com.conquistafoco.app.feature.diorama

import com.conquistafoco.app.core.assets.DecorationCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DioramaSceneTest {
    @Test fun `wall exposes shelf anchors across two rows`() {
        val wallSlots = InitialDioramaScene.slots.filter { it.id.startsWith("WALL_SHELF_") }

        assertEquals(8, wallSlots.size)
        assertEquals(setOf(.25f, .39f), wallSlots.map { it.position.y }.toSet())
        assertTrue(wallSlots.all { it.position.x in 0f..1f })
        assertTrue(wallSlots.all { it.acceptedCategories == setOf(DecorationCategory.SHELF) })
    }

    @Test fun `interactive props use a center anchor`() {
        assertEquals(.855f, DioramaLayout.PROP_CENTER_Y)
        assertEquals(DioramaLayout.PROP_CENTER_Y, DioramaLayout.POND_ENTRY_BASELINE)
        assertTrue(DioramaLayout.POND_MASCOT_BASELINE > DioramaLayout.PROP_CENTER_Y)
        assertTrue(DioramaLayout.BED_MASCOT_BASELINE > DioramaLayout.PROP_CENTER_Y)
        assertTrue(DioramaLayout.BED_FOREGROUND_START_RATIO in 0f..1f)
        assertTrue(DioramaLayout.POND_FOREGROUND_START_RATIO in 0f..1f)
        assertEquals(40f, DioramaLayout.topFromCenter(50f, 20f))
    }

    @Test fun `idle corridor sits between opposite interactive props`() {
        assertTrue(InitialDioramaScene.bedAnchor.x < InitialDioramaScene.idleAnchor.x)
        assertTrue(InitialDioramaScene.idleAnchor.x < InitialDioramaScene.pondApproach.x)
    }
}
