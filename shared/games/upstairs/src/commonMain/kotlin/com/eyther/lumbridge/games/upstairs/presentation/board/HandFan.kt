package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs

private const val WIDEST_GAP = 70f
private const val WIDTH = 262f
private const val MIDDLE_X = 195f
private const val MIDDLE_Y = 746f
private const val DROOP = 9f
private const val TURN = 2.6f
private const val FINGER = 54f
private const val HAND_TOP = 662f
private const val LIFTED_Y = 634f
private const val LIFTED_FROM = 204f
private const val LIFTED_TO = 306f

/** Where each card of a hand lies, fanned out along the bottom of the board. */
internal class HandFan(private val count: Int) {
    private val gap = minOf(WIDEST_GAP, WIDTH / (count - 1).coerceAtLeast(1))

    fun place(index: Int): Offset {
        val side = side(index)
        return Offset(
            x = MIDDLE_X + side * gap,
            y = MIDDLE_Y + if (count > 1) side * side * DROOP / count else 0f,
        )
    }

    fun turn(index: Int): Float = side(index) * TURN

    /** A lifted card stands clear of the hero, whichever one it is. */
    fun lifted(index: Int): Offset =
        Offset(x = place(index).x.coerceIn(LIFTED_FROM, LIFTED_TO), y = LIFTED_Y)

    /** The card under a finger. The later ones lie on top. */
    fun cardAt(at: Offset): Int? {
        if (at.y < HAND_TOP) return null
        return (count - 1 downTo 0).firstOrNull { abs(at.x - place(it).x) < FINGER }
    }

    private fun side(index: Int) = index - (count - 1) / 2f
}
