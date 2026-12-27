package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import kotlin.math.sin

private const val SHAKES_FOR = 0.18f
private const val SHAKES = 90f

/**
 * Where the board looks. The cat stays in one place, nothing gets larger or smaller and the roofs
 * only go past, so that a jump always looks the same.
 */
internal class RunCamera {
    // How far along the cat is.
    var x = 0f
        private set
    private var jolt = 0f
    private var joltLeft = 0f

    fun follow(x: Float) {
        this.x = x
    }

    fun onFrame(seconds: Float) {
        joltLeft = (joltLeft - seconds).coerceAtLeast(0f)
    }

    /** Shakes it a little, for what hurts. */
    fun jolt(points: Float) {
        jolt = points
        joltLeft = SHAKES_FOR
    }

    fun across(x: Float): Float = x - this.x + CAT_AT

    fun down(y: Float): Float =
        y + STREET + sin(joltLeft * SHAKES) * jolt * joltLeft / SHAKES_FOR

    fun spot(x: Float, y: Float): Offset = Offset(x = across(x), y = down(y))

    companion object {
        const val CAT_AT = 100f

        // Where a roof of no height is on the board.
        const val STREET = 600f
    }
}
