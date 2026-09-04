package com.conquistafoco.app.feature.diorama

import com.conquistafoco.app.core.assets.MascotState

data class CapiAnimationFrame(
    val state: MascotState,
    val durationMillis: Long,
    val xOffset: Float = 0f,
    val facingLeft: Boolean = false,
    val snapPosition: Boolean = false,
)

object CapiAnimation {
    const val POND_WALK_START_OFFSET = -.11f
    const val POND_EDGE_OFFSET = -.10f
    const val POND_ENTRY_ANCHOR_OFFSET = -.06f
    const val POND_ENTRY_CLEAR_FRAME = 4

    fun pondVariant(state: MascotState, spriteFrame: Int = 0): String = when {
        state == MascotState.ENTER_POND && spriteFrame < POND_ENTRY_CLEAR_FRAME -> "leaves"
        state == MascotState.ENTER_POND || state == MascotState.SWIM_LOOP || state == MascotState.EXIT_POND -> "clear"
        else -> "leaves"
    }

    fun entryAnchorOffset(state: MascotState, spriteFrame: Int): Float {
        if (state != MascotState.ENTER_POND) return 0f
        val progress = (spriteFrame / 10f).coerceIn(0f, 1f)
        return POND_ENTRY_ANCHOR_OFFSET * (1f - progress)
    }

    fun timeline(target: MascotState, focusMode: String?): List<CapiAnimationFrame> = when {
        focusMode == "pond" -> listOf(
            CapiAnimationFrame(MascotState.WALK, 2_000, POND_WALK_START_OFFSET, snapPosition = true),
            CapiAnimationFrame(MascotState.WALK, 1_000, POND_EDGE_OFFSET),
            CapiAnimationFrame(MascotState.ENTER_POND, 3_006, snapPosition = true),
            CapiAnimationFrame(MascotState.SWIM_LOOP, 86_400_000, snapPosition = true),
        )
        focusMode == "bed" -> listOf(
            CapiAnimationFrame(MascotState.WALK, 2_000, -.045f, facingLeft = true),
            CapiAnimationFrame(MascotState.LIE_DOWN, 2_000),
            CapiAnimationFrame(MascotState.SLEEP_LOOP, 86_400_000),
        )
        target == MascotState.HAPPY -> listOf(
            CapiAnimationFrame(MascotState.HAPPY, 700),
            CapiAnimationFrame(MascotState.IDLE, 900),
        )
        target == MascotState.IDLE -> listOf(
            CapiAnimationFrame(MascotState.IDLE, 10_000),
            CapiAnimationFrame(MascotState.WALK, 3_000, .04f),
            CapiAnimationFrame(MascotState.IDLE, 10_000, .04f),
            CapiAnimationFrame(MascotState.WALK, 3_000, facingLeft = true),
        )
        else -> listOf(CapiAnimationFrame(target, 1_200))
    }
}
