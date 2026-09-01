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
)

object DioramaCamera {
    fun clampX(cameraX: Float, worldWidth: Float, viewportWidth: Float): Float =
        cameraX.coerceIn(0f, (worldWidth - viewportWidth).coerceAtLeast(0f))

    fun centeredOn(targetX: Float, worldWidth: Float, viewportWidth: Float): Float =
        clampX(targetX - viewportWidth / 2f, worldWidth, viewportWidth)
}

object DioramaLayout {
    const val MASCOT_REFERENCE_HEIGHT_PX = 251f

    fun worldWidth(viewportWidth: Float, viewportHeight: Float, imageWidth: Int, imageHeight: Int): Float =
        maxOf(viewportWidth, viewportHeight * imageWidth / imageHeight.toFloat())

    fun spriteScale(viewportHeight: Float): Float = viewportHeight * .13f / MASCOT_REFERENCE_HEIGHT_PX

    fun topFromBaseline(baselineY: Float, renderedHeight: Float): Float = baselineY - renderedHeight
}

val InitialDioramaScene = DioramaSceneDefinition(
    slots = listOf(
        DioramaSlot("SHELF_LEFT_1", setOf(DecorationCategory.SHELF_PLANT, DecorationCategory.POT, DecorationCategory.ORNAMENT), WorldPoint(.12f, .28f), 5),
        DioramaSlot("SHELF_LEFT_2", setOf(DecorationCategory.SHELF_PLANT, DecorationCategory.POT, DecorationCategory.ORNAMENT), WorldPoint(.25f, .24f), 5),
        DioramaSlot("SHELF_CENTER_1", setOf(DecorationCategory.SHELF_PLANT, DecorationCategory.POT, DecorationCategory.ORNAMENT), WorldPoint(.43f, .30f), 5),
        DioramaSlot("SHELF_CENTER_2", setOf(DecorationCategory.SHELF_PLANT, DecorationCategory.POT, DecorationCategory.ORNAMENT), WorldPoint(.57f, .25f), 5),
        DioramaSlot("SHELF_RIGHT_1", setOf(DecorationCategory.SHELF_PLANT, DecorationCategory.POT, DecorationCategory.ORNAMENT), WorldPoint(.74f, .29f), 5),
        DioramaSlot("SHELF_RIGHT_2", setOf(DecorationCategory.SHELF_PLANT, DecorationCategory.POT, DecorationCategory.ORNAMENT), WorldPoint(.88f, .24f), 5),
        DioramaSlot("GROUND_LEFT_BACK", setOf(DecorationCategory.FLOWER, DecorationCategory.BUSH, DecorationCategory.STATUE), WorldPoint(.12f, .68f), 8),
        DioramaSlot("GROUND_LEFT_FRONT", setOf(DecorationCategory.FLOWER, DecorationCategory.POT, DecorationCategory.ORNAMENT), WorldPoint(.24f, .83f), 12),
        DioramaSlot("GROUND_CENTER_FRONT", setOf(DecorationCategory.FLOWER, DecorationCategory.POT, DecorationCategory.STATUE), WorldPoint(.50f, .84f), 12),
        DioramaSlot("GROUND_RIGHT_BACK", setOf(DecorationCategory.FLOWER, DecorationCategory.BUSH, DecorationCategory.STATUE), WorldPoint(.74f, .68f), 8),
        DioramaSlot("GROUND_RIGHT_FRONT", setOf(DecorationCategory.FLOWER, DecorationCategory.POT, DecorationCategory.ORNAMENT), WorldPoint(.88f, .84f), 12),
    ),
    bedAnchor = WorldPoint(.23f, .68f),
    pondApproach = WorldPoint(.78f, .67f),
)
