package com.conquistafoco.app.core.assets

enum class MascotState {
    IDLE, WALK, SIT, LIE_DOWN, SLEEP_LOOP, WAKE_UP,
    ENTER_POND, SWIM_LOOP, EXIT_POND, HAPPY,
}

enum class InteractivePropType { BED, POND }

enum class DecorationCategory {
    WALL_COVERING, SHELF_PLANT, FLOWER, BUSH, POT, STATUE, ORNAMENT,
}

data class VisualAsset(val semanticKey: String, val placeholderLabel: String)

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

