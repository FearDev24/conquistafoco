package com.conquistafoco.app.feature.diorama

import com.conquistafoco.app.core.assets.MascotState

data class CapiAnimationFrame(
    val state: MascotState,
    val durationMillis: Long,
    val xOffset: Float = 0f,
)

object CapiAnimation {
    fun timeline(target: MascotState, focusMode: String?): List<CapiAnimationFrame> = when {
        focusMode == "pond" -> listOf(
            CapiAnimationFrame(MascotState.ENTER_POND, 900),
            CapiAnimationFrame(MascotState.SWIM_LOOP, 1_300, -.012f),
            CapiAnimationFrame(MascotState.SWIM_LOOP, 1_300, .012f),
        )
        focusMode == "bed" -> listOf(
            CapiAnimationFrame(MascotState.LIE_DOWN, 850),
            CapiAnimationFrame(MascotState.SLEEP_LOOP, 1_700),
        )
        target == MascotState.HAPPY -> listOf(
            CapiAnimationFrame(MascotState.HAPPY, 700),
            CapiAnimationFrame(MascotState.IDLE, 900),
        )
        target == MascotState.IDLE -> listOf(
            CapiAnimationFrame(MascotState.IDLE, 2_200),
            CapiAnimationFrame(MascotState.WALK, 900, .045f),
            CapiAnimationFrame(MascotState.SIT, 1_500, .045f),
            CapiAnimationFrame(MascotState.WALK, 900),
        )
        else -> listOf(CapiAnimationFrame(target, 1_200))
    }
}
