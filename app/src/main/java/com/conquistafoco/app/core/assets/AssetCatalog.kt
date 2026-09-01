package com.conquistafoco.app.core.assets

import androidx.annotation.DrawableRes
import com.conquistafoco.app.R

enum class MascotState {
    IDLE, WALK, SIT, LIE_DOWN, SLEEP_LOOP, WAKE_UP,
    ENTER_POND, SWIM_LOOP, EXIT_POND, HAPPY,
}

enum class InteractivePropType { BED, POND }

enum class DecorationCategory {
    WALL_COVERING, SHELF_PLANT, FLOWER, BUSH, POT, STATUE, ORNAMENT,
}

data class VisualAsset(
    val semanticKey: String,
    val placeholderLabel: String,
    @param:DrawableRes val drawableResId: Int? = null,
)

interface AssetCatalog {
    fun mascot(state: MascotState): VisualAsset
    fun interactiveProp(type: InteractivePropType, variantId: String): VisualAsset
    fun decoration(assetKey: String): VisualAsset
    fun wallCovering(assetKey: String): VisualAsset
}

class PlaceholderAssetCatalog : AssetCatalog {
    override fun mascot(state: MascotState) = VisualAsset("mascot.${state.name.lowercase()}", "Capi")
    override fun interactiveProp(type: InteractivePropType, variantId: String) =
        VisualAsset("prop.${type.name.lowercase()}.$variantId", type.name)
    override fun decoration(assetKey: String) = VisualAsset("decoration.$assetKey", "Decoração")
    override fun wallCovering(assetKey: String) = VisualAsset("wall.$assetKey", "Muro")
}

object ProductionAssetCatalog : AssetCatalog {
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

    override fun interactiveProp(type: InteractivePropType, variantId: String) = when (type) {
        InteractivePropType.BED -> VisualAsset("prop.bed.$variantId", "Cama", R.drawable.prop_bed_basic)
        InteractivePropType.POND -> VisualAsset("prop.pond.$variantId", "Lago", R.drawable.prop_pond_basic)
    }

    override fun decoration(assetKey: String) =
        VisualAsset("decoration.$assetKey", "Decoração", decorations[assetKey])

    override fun wallCovering(assetKey: String) =
        VisualAsset("wall.$assetKey", "Muro", if (assetKey == "wall_warm") R.drawable.wall_warm else null)
}
