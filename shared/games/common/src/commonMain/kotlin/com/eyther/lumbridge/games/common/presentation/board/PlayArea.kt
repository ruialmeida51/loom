package com.eyther.lumbridge.games.common.presentation.board

/** The part of a board a game needs, from [top] to [bottom], in board units. */
data class PlayArea(val top: Float, val bottom: Float) {
    val height: Float get() = bottom - top
}
