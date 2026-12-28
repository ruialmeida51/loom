package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import kotlin.math.cos
import kotlin.math.sin

private const val SHAKES_FOR = 0.28f
private const val ACROSS = 74f
private const val DOWN = 91f

/** A knock against the whole room, that calms down by itself. */
internal class StormJolt {
    private var points = 0f
    private var left = 0f

    // How far everything is from where it should be.
    val offset: Offset
        get() = Offset(x = sin(left * ACROSS), y = cos(left * DOWN)) * (points * left / SHAKES_FOR)

    /** A light knock does not calm down a heavy one. */
    fun hit(points: Float) {
        if (points < this.points * left / SHAKES_FOR) return
        this.points = points
        left = SHAKES_FOR
    }

    fun onFrame(seconds: Float) {
        left = (left - seconds).coerceAtLeast(0f)
    }
}
