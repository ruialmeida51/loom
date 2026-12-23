package com.eyther.lumbridge.games.quietcolours.presentation.board

import androidx.compose.ui.geometry.Offset

/** Something moving on the board. Times are in seconds since the board first moved. */
internal sealed interface BoardMotion {

    /** Colour growing out from where the finger was until it fills a piece. */
    data class Spread(
        val piece: Int,
        val x: Float,
        val y: Float,
        val reach: Float,
        val startedAt: Float,
        val seconds: Float,
    ) : BoardMotion

    /** A move the board makes by itself, such as going back to the whole picture. */
    data class Flight(
        val from: Viewport,
        val to: Viewport,
        val startedAt: Float,
        val seconds: Float,
    ) : BoardMotion

    /** A ring around a piece someone is looking for. */
    data class Ring(val piece: Int, val startedAt: Float) : BoardMotion

    /** The finished picture colouring itself again, in the order it was done. */
    data class Replay(
        val order: List<Int>,
        val startedAt: Float,
        val seconds: Float,
        val done: Int = 0,
    ) : BoardMotion

    /** The board sliding on after a finger lets go, in pixels a second. */
    data class Slide(val speed: Offset, val pivot: Offset) : BoardMotion
}
