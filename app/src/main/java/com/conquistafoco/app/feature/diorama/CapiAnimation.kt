package com.conquistafoco.app.feature.diorama

import com.conquistafoco.app.core.assets.MascotState

data class CapiAnimationFrame(
    val state: MascotState,
    val durationMillis: Long,
    val xOffset: Float = 0f,
    val facingLeft: Boolean = false,
    val snapPosition: Boolean = false,
    val movementDurationMillis: Int? = null,
)

object CapiAnimation {
    const val APPROACH_LEAD_IN_MILLIS = 600L
    const val APPROACH_WALK_MILLIS = 5_000L
    // As duas aproximações começam no centro do corredor de espera (x = .50).
    const val POND_WALK_START_OFFSET = -.32f
    const val POND_EDGE_OFFSET = -.10f
    const val BED_WALK_START_OFFSET = .32f
    const val BED_CENTER_OFFSET = 0f
    const val IDLE_LEFT_OFFSET = -.06f
    const val IDLE_RIGHT_OFFSET = .06f
    const val POND_ENTRY_CLEAR_FRAME = 4
    const val POND_JUMP_START_FRAME = 2
    const val POND_JUMP_IMPACT_FRAME = 7
    const val POND_ENTRY_FINAL_FRAME = 17

    fun pondEntryOffset(spriteFrame: Int): Float {
        if (spriteFrame <= POND_JUMP_START_FRAME) return POND_EDGE_OFFSET
        if (spriteFrame >= POND_JUMP_IMPACT_FRAME) return 0f

        val progress = (spriteFrame - POND_JUMP_START_FRAME).toFloat() /
            (POND_JUMP_IMPACT_FRAME - POND_JUMP_START_FRAME)
        val easedProgress = progress * progress * (3f - 2f * progress)
        return POND_EDGE_OFFSET * (1f - easedProgress)
    }

    fun pondSettleProgress(spriteFrame: Int): Float =
        ((spriteFrame - POND_JUMP_IMPACT_FRAME).toFloat() /
            (POND_ENTRY_FINAL_FRAME - POND_JUMP_IMPACT_FRAME))
            .coerceIn(0f, 1f)

    fun showsPondForeground(state: MascotState, spriteFrame: Int): Boolean =
        state == MascotState.SWIM_LOOP ||
            state == MascotState.EXIT_POND ||
            (state == MascotState.ENTER_POND && spriteFrame >= POND_JUMP_IMPACT_FRAME)

    fun showsBedForeground(state: MascotState): Boolean =
        state == MascotState.LIE_DOWN || state == MascotState.SLEEP_LOOP

    fun pondVariant(state: MascotState, spriteFrame: Int = 0): String = when {
        state == MascotState.ENTER_POND && spriteFrame < POND_ENTRY_CLEAR_FRAME -> "leaves"
        state == MascotState.ENTER_POND || state == MascotState.SWIM_LOOP || state == MascotState.EXIT_POND -> "clear"
        else -> "leaves"
    }

    fun timeline(target: MascotState, focusMode: String?): List<CapiAnimationFrame> = when {
        focusMode == "pond" -> listOf(
            CapiAnimationFrame(MascotState.WALK, APPROACH_LEAD_IN_MILLIS, POND_WALK_START_OFFSET),
            CapiAnimationFrame(MascotState.WALK, APPROACH_WALK_MILLIS, POND_EDGE_OFFSET),
            CapiAnimationFrame(MascotState.ENTER_POND, 3_006, POND_EDGE_OFFSET, facingLeft = false),
            CapiAnimationFrame(MascotState.SWIM_LOOP, 86_400_000, facingLeft = false, snapPosition = true),
        )
        focusMode == "bed" -> listOf(
            CapiAnimationFrame(MascotState.WALK, APPROACH_LEAD_IN_MILLIS, BED_WALK_START_OFFSET, facingLeft = true),
            CapiAnimationFrame(MascotState.WALK, APPROACH_WALK_MILLIS, BED_CENTER_OFFSET, facingLeft = true),
            CapiAnimationFrame(MascotState.LIE_DOWN, 2_000, BED_CENTER_OFFSET, facingLeft = true),
            CapiAnimationFrame(MascotState.SLEEP_LOOP, 86_400_000, BED_CENTER_OFFSET, facingLeft = true),
        )
        target == MascotState.HAPPY -> listOf(
            CapiAnimationFrame(MascotState.HAPPY, 700),
            CapiAnimationFrame(MascotState.IDLE, 900),
        )
        target == MascotState.IDLE -> listOf(
            CapiAnimationFrame(MascotState.IDLE, 10_000, IDLE_LEFT_OFFSET, snapPosition = true),
            CapiAnimationFrame(MascotState.WALK, 4_000, IDLE_RIGHT_OFFSET),
            CapiAnimationFrame(MascotState.IDLE, 10_000, IDLE_RIGHT_OFFSET),
            CapiAnimationFrame(MascotState.WALK, 4_000, IDLE_LEFT_OFFSET, facingLeft = true),
        )
        else -> listOf(CapiAnimationFrame(target, 1_200))
    }
}
