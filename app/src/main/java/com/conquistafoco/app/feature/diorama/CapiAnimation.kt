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
            CapiAnimationFrame(MascotState.WALK, 2_000, -.055f),
            CapiAnimationFrame(MascotState.ENTER_POND, 1_670),
            CapiAnimationFrame(MascotState.SWIM_LOOP, 86_400_000),
        )
        focusMode == "bed" -> listOf(
            CapiAnimationFrame(MascotState.WALK, 2_000, -.045f),
            CapiAnimationFrame(MascotState.LIE_DOWN, 2_000),
            CapiAnimationFrame(MascotState.SLEEP_LOOP, 86_400_000),
        )
        target == MascotState.HAPPY -> listOf(
            CapiAnimationFrame(MascotState.HAPPY, 700),
            CapiAnimationFrame(MascotState.IDLE, 900),
        )
        target == MascotState.IDLE -> listOf(
            CapiAnimationFrame(MascotState.IDLE, 2_200),
            CapiAnimationFrame(MascotState.WALK, 2_000, .045f),
            CapiAnimationFrame(MascotState.SIT, 1_500, .045f),
            CapiAnimationFrame(MascotState.WALK, 2_000),
        )
        else -> listOf(CapiAnimationFrame(target, 1_200))
    }
}
