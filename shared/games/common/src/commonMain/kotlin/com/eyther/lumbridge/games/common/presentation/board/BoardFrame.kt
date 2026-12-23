package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawTransform

// How many board units span the part of a board that every screen shows, side to side.
internal const val BOARD_WIDTH = 390f

/**
 * Where a board sits on the screen. It fills the width of a phone held upright. On anything wider
 * or shorter it shrinks until [playArea] fits, and the scene shows more at the sides.
 *
 * @param screen in pixels, as are [above] and [below]: what covers the board at each end.
 */
internal class BoardFrame(
    private val screen: Size,
    playArea: PlayArea,
    above: Float,
    below: Float,
) {
    private val free = (screen.height - above - below).coerceAtLeast(1f)
    private val unit = minOf(screen.width / BOARD_WIDTH, free / playArea.height)
    private val left = (screen.width - BOARD_WIDTH * unit) / 2
    private val top = above + (free - playArea.height * unit) / 2 - playArea.top * unit

    // Everything on show, in board units. It starts below zero when there is room to spare.
    val area: Rect = Rect(offset = Offset(x = -left / unit, y = -top / unit), size = screen / unit)

    fun toBoard(pixel: Offset): Offset =
        Offset(x = (pixel.x - left) / unit, y = (pixel.y - top) / unit)

    fun toScreen(at: Offset): Offset = Offset(x = at.x * unit + left, y = at.y * unit + top)

    fun place(transform: DrawTransform) = with(transform) {
        translate(left = left, top = top)
        scale(scaleX = unit, scaleY = unit, pivot = Offset.Zero)
    }
}
