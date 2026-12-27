package com.eyther.lumbridge.games.catrunner.presentation.board

import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain

private const val POINTS_PER_FRAME = 13f
internal const val RUN_FRAMES = 8
private const val NEARLY_STILL = 210f

/** What the cat is doing, as far as there is a drawing for it. */
internal enum class CatPose {
    RUN,
    RISE,
    TOP,
    FALL,
    LAND,
    HURT,
    ;

    companion object {
        /** @param landedFor how long it has been on a roof again. */
        fun of(cat: CatDomain, landedFor: Float): CatPose = when {
            cat.onRoof -> if (landedFor < CROUCHES_FOR) LAND else RUN
            cat.fall < -NEARLY_STILL -> RISE
            cat.fall < NEARLY_STILL -> TOP
            else -> FALL
        }

        /** Which part of a stride it is in at [x], so that its feet never slide. */
        fun frameAt(x: Float): Int = (x / POINTS_PER_FRAME).toInt() % RUN_FRAMES

        private const val CROUCHES_FOR = 0.07f
    }
}
