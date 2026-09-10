package com.conquistafoco.app.feature.diorama

import com.conquistafoco.app.core.assets.DecorationCategory

data class WorldPoint(val x: Float, val y: Float)

data class DioramaSlot(
    val id: String,
    val acceptedCategories: Set<DecorationCategory>,
    val position: WorldPoint,
    val zOrder: Int,
)

data class DioramaSceneDefinition(
    val worldWidthInViewports: Float = 2f,
    val slots: List<DioramaSlot>,
    val bedAnchor: WorldPoint,
    val pondApproach: WorldPoint,
    val idleAnchor: WorldPoint,
)

object DioramaCamera {
    fun clampX(cameraX: Float, worldWidth: Float, viewportWidth: Float): Float =
        cameraX.coerceIn(0f, (worldWidth - viewportWidth).coerceAtLeast(0f))

    fun centeredOn(targetX: Float, worldWidth: Float, viewportWidth: Float): Float =
        clampX(targetX - viewportWidth / 2f, worldWidth, viewportWidth)
}

object DioramaLayout {
    const val MASCOT_REFERENCE_HEIGHT_PX = 251f
    // Lago e cama usam o centro visual como âncora; pontas transparentes não alteram a posição.
    const val PROP_CENTER_Y = .60f
    const val BED_MASCOT_BASELINE = .65f
    const val POND_ENTRY_BASELINE = .60f
    const val POND_MASCOT_BASELINE = .65f
    const val IDLE_MASCOT_BASELINE = .60f
    const val BED_COLLISION_HALF_WIDTH = .23f
    const val POND_COLLISION_HALF_WIDTH = .20f
    // Apenas o aro frontal de madeira fica sobre a Capi; a almofada não deve cortar o corpo.
    const val BED_FOREGROUND_START_RATIO = .76f
    // A camada frontal começa nas pedras inferiores; incluir a água criaria um corte reto na sprite.
    const val POND_FOREGROUND_START_RATIO = .74f

    fun worldWidth(viewportWidth: Float, viewportHeight: Float, imageWidth: Int, imageHeight: Int): Float =
        viewportWidth * 2f

    fun spriteScale(viewportHeight: Float): Float = viewportHeight * .13f / MASCOT_REFERENCE_HEIGHT_PX

    fun topFromBaseline(baselineY: Float, renderedHeight: Float): Float = baselineY - renderedHeight

    fun topFromCenter(centerY: Float, renderedHeight: Float): Float = centerY - renderedHeight / 2f
}

val InitialDioramaScene = DioramaSceneDefinition(
    slots = listOf(
        // Pontos estruturais do muro. Cada posição poderá receber uma prateleira e seus itens.
        DioramaSlot("WALL_SHELF_TOP_1", setOf(DecorationCategory.SHELF), WorldPoint(.10f, .25f), 5),
        DioramaSlot("WALL_SHELF_TOP_2", setOf(DecorationCategory.SHELF), WorldPoint(.36f, .25f), 5),
        DioramaSlot("WALL_SHELF_TOP_3", setOf(DecorationCategory.SHELF), WorldPoint(.64f, .25f), 5),
        DioramaSlot("WALL_SHELF_TOP_4", setOf(DecorationCategory.SHELF), WorldPoint(.90f, .25f), 5),
        DioramaSlot("WALL_SHELF_BOTTOM_1", setOf(DecorationCategory.SHELF), WorldPoint(.18f, .39f), 5),
        DioramaSlot("WALL_SHELF_BOTTOM_2", setOf(DecorationCategory.SHELF), WorldPoint(.43f, .39f), 5),
        DioramaSlot("WALL_SHELF_BOTTOM_3", setOf(DecorationCategory.SHELF), WorldPoint(.57f, .39f), 5),
        DioramaSlot("WALL_SHELF_BOTTOM_4", setOf(DecorationCategory.SHELF), WorldPoint(.82f, .39f), 5),
        DioramaSlot("GROUND_LEFT_BACK", setOf(DecorationCategory.FLOWER, DecorationCategory.BUSH, DecorationCategory.STATUE), WorldPoint(.12f, .68f), 8),
        DioramaSlot("GROUND_LEFT_FRONT", setOf(DecorationCategory.FLOWER, DecorationCategory.POT, DecorationCategory.ORNAMENT), WorldPoint(.24f, .83f), 12),
        DioramaSlot("GROUND_CENTER_FRONT", setOf(DecorationCategory.FLOWER, DecorationCategory.POT, DecorationCategory.STATUE), WorldPoint(.50f, .84f), 12),
        DioramaSlot("GROUND_RIGHT_BACK", setOf(DecorationCategory.FLOWER, DecorationCategory.BUSH, DecorationCategory.STATUE), WorldPoint(.74f, .68f), 8),
        DioramaSlot("GROUND_RIGHT_FRONT", setOf(DecorationCategory.FLOWER, DecorationCategory.POT, DecorationCategory.ORNAMENT), WorldPoint(.88f, .84f), 12),
    ),
    bedAnchor = WorldPoint(.18f, .68f),
    pondApproach = WorldPoint(.82f, .67f),
    idleAnchor = WorldPoint(.50f, .72f),
)
