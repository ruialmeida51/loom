package com.eyther.lumbridge.games.shedwar.presentation.board

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sin

private const val ARC = 34f

/** Something on its way through the air. The hit has already counted, but shows when it lands. */
internal class Shot(
    val sprite: String,
    private val from: Offset,
    private val to: Offset,
    private val high: Boolean,
) {
    private var part = 0f

    val done: Boolean get() = part >= 1
    val turn: Float
        get() = atan2(y = to.y - from.y, x = to.x - from.x) * HALF_TURN / PI.toFloat()
    val at: Offset
        get() {
            val lift = if (high) sin(part * PI.toFloat()) * ARC else 0f
            return from + (to - from) * part - Offset(x = 0f, y = lift)
        }

    fun onFrame(seconds: Float) {
        part += seconds / FLIGHT
    }

    companion object {
        const val FLIGHT = 0.16f
        private const val HALF_TURN = 180f
    }
}
