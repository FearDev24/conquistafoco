package com.conquistafoco.app.core.assets

import androidx.annotation.DrawableRes
import com.conquistafoco.app.R

enum class MascotState {
    IDLE, WALK, SIT, LIE_DOWN, SLEEP_LOOP, WAKE_UP,
    ENTER_POND, SWIM_LOOP, EXIT_POND, HAPPY,
}

enum class InteractivePropType { BED, POND }

enum class AssetAnchor { BOTTOM_CENTER, TOP_LEFT }
enum class AssetPlacement { BACKDROP, GROUND, FIXED_PROP, DECORATION }
enum class AssetLayer { SKY, DISTANT_VEGETATION, WALL, GROUND, PROP_BACK, MASCOT, PROP_FRONT, DECORATION }
enum class AssetStatus { PLANNED, ASSET_AVAILABLE, INTEGRATED, SCALE_VALIDATED, VISUALLY_VALIDATED, READY }

enum class DecorationCategory {
    WALL_COVERING, SHELF, SHELF_PLANT, FLOWER, BUSH, POT, STATUE, ORNAMENT,
}

data class VisualAsset(
    val semanticKey: String,
    val placeholderLabel: String,
    @param:DrawableRes val drawableResId: Int? = null,
    val defaultScale: Float = 1f,
    val anchor: AssetAnchor = AssetAnchor.BOTTOM_CENTER,
    val placement: AssetPlacement = AssetPlacement.DECORATION,
    val layer: AssetLayer = AssetLayer.DECORATION,
    val canOverlap: Boolean = true,
    val status: AssetStatus = AssetStatus.INTEGRATED,
    val tags: Set<String> = emptySet(),
)

interface AssetCatalog {
    fun mascot(state: MascotState): VisualAsset
    fun environment(assetKey: String): VisualAsset
    fun interactiveProp(type: InteractivePropType, variantId: String): VisualAsset
    fun decoration(assetKey: String): VisualAsset
    fun wallCovering(assetKey: String): VisualAsset
}

class PlaceholderAssetCatalog : AssetCatalog {
    override fun mascot(state: MascotState) = VisualAsset("mascot.${state.name.lowercase()}", "Capi")
    override fun environment(assetKey: String) = VisualAsset("environment.$assetKey", "Ambiente")
    override fun interactiveProp(type: InteractivePropType, variantId: String) =
        VisualAsset("prop.${type.name.lowercase()}.$variantId", type.name)
    override fun decoration(assetKey: String) = VisualAsset("decoration.$assetKey", "Decoração")
    override fun wallCovering(assetKey: String) = VisualAsset("wall.$assetKey", "Muro")
}

object ProductionAssetCatalog : AssetCatalog {
    private val environmentAssets = mapOf(
        "sky_forest" to VisualAsset("environment.sky_forest", "Céu e floresta", R.drawable.garden_sky_forest, anchor = AssetAnchor.TOP_LEFT, placement = AssetPlacement.BACKDROP, layer = AssetLayer.SKY, status = AssetStatus.VISUALLY_VALIDATED, tags = setOf("sky", "forest")),
        "wall_basic" to VisualAsset("environment.wall_basic", "Muro do jardim", R.drawable.garden_wall_basic, anchor = AssetAnchor.TOP_LEFT, placement = AssetPlacement.BACKDROP, layer = AssetLayer.WALL, status = AssetStatus.VISUALLY_VALIDATED, tags = setOf("wall", "stone")),
        "ground_grass" to VisualAsset("environment.ground_grass", "Solo gramado", R.drawable.garden_ground_grass, anchor = AssetAnchor.TOP_LEFT, placement = AssetPlacement.BACKDROP, layer = AssetLayer.GROUND, status = AssetStatus.VISUALLY_VALIDATED, tags = setOf("ground", "grass")),
    )
    private val mascotAssets = mapOf(
        MascotState.IDLE to R.drawable.capi_idle,
        MascotState.WALK to R.drawable.capi_walk,
        MascotState.SIT to R.drawable.capi_sit,
        MascotState.LIE_DOWN to R.drawable.capi_lie_down,
        MascotState.SLEEP_LOOP to R.drawable.capi_sleep_loop,
        MascotState.WAKE_UP to R.drawable.capi_wake_up,
        MascotState.ENTER_POND to R.drawable.capi_enter_pond,
        MascotState.SWIM_LOOP to R.drawable.capi_swim_loop,
        MascotState.EXIT_POND to R.drawable.capi_exit_pond,
        MascotState.HAPPY to R.drawable.capi_happy,
    )
    private val decorations = mapOf(
        "basic_pot" to R.drawable.decor_basic_pot,
        "garden_flower" to R.drawable.decor_garden_flower,
        "shelf_plant" to R.drawable.decor_shelf_plant,
        "garden_statue" to R.drawable.decor_garden_statue,
    )

    override fun mascot(state: MascotState) =
        VisualAsset("mascot.${state.name.lowercase()}", "Capi ${state.name}", mascotAssets.getValue(state))

    override fun environment(assetKey: String) = environmentAssets.getValue(assetKey)

    override fun interactiveProp(type: InteractivePropType, variantId: String): VisualAsset = when (type to variantId) {
        InteractivePropType.BED to "garden" -> VisualAsset("prop.bed.garden", "Cama da Capi", R.drawable.prop_bed_garden, .55f, placement = AssetPlacement.FIXED_PROP, layer = AssetLayer.PROP_BACK, canOverlap = false, status = AssetStatus.VISUALLY_VALIDATED, tags = setOf("bed", "focus"))
        InteractivePropType.POND to "clear" -> VisualAsset("prop.pond.clear", "Lago sem folhas", R.drawable.prop_pond_clear, .80f, placement = AssetPlacement.FIXED_PROP, layer = AssetLayer.PROP_BACK, canOverlap = false, status = AssetStatus.SCALE_VALIDATED, tags = setOf("pond", "occupied"))
        InteractivePropType.POND to "leaves" -> VisualAsset("prop.pond.leaves", "Lago com folhas", R.drawable.prop_pond_leaves, .80f, placement = AssetPlacement.FIXED_PROP, layer = AssetLayer.PROP_BACK, canOverlap = false, status = AssetStatus.SCALE_VALIDATED, tags = setOf("pond", "empty"))
        InteractivePropType.BED to "basic" -> interactiveProp(type, "garden")
        InteractivePropType.POND to "basic" -> interactiveProp(type, "leaves")
        else -> VisualAsset("prop.${type.name.lowercase()}.$variantId", type.name)
    }

    override fun decoration(assetKey: String) =
        VisualAsset("decoration.$assetKey", "Decoração", decorations[assetKey])

    override fun wallCovering(assetKey: String) =
        VisualAsset("wall.$assetKey", "Muro", if (assetKey == "wall_warm") R.drawable.wall_warm else null)
}
