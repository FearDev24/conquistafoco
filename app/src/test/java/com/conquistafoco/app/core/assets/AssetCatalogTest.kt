package com.conquistafoco.app.core.assets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AssetCatalogTest {
    @Test fun `garden bed uses full display scale`() {
        assertEquals(1f, ProductionAssetCatalog.interactiveProp(InteractivePropType.BED, "garden").defaultScale)
    }

    @Test fun `pond variants share geometry metadata but use different art`() {
        val leaves = ProductionAssetCatalog.interactiveProp(InteractivePropType.POND, "leaves")
        val clear = ProductionAssetCatalog.interactiveProp(InteractivePropType.POND, "clear")

        assertEquals(leaves.defaultScale, clear.defaultScale)
        assertEquals(leaves.anchor, clear.anchor)
        assertEquals(leaves.placement, clear.placement)
        assertEquals(leaves.layer, clear.layer)
        assertEquals(.80f, leaves.defaultScale)
        assertNotEquals(leaves.drawableResId, clear.drawableResId)
    }

    @Test fun `environment layers have explicit world metadata`() {
        val sky = ProductionAssetCatalog.environment("sky_forest")
        val wall = ProductionAssetCatalog.environment("wall_basic")
        val ground = ProductionAssetCatalog.environment("ground_grass")

        assertEquals(AssetLayer.SKY, sky.layer)
        assertEquals(AssetLayer.WALL, wall.layer)
        assertEquals(AssetLayer.GROUND, ground.layer)
        assertEquals(setOf(AssetAnchor.TOP_LEFT), setOf(sky.anchor, wall.anchor, ground.anchor))
    }
}
