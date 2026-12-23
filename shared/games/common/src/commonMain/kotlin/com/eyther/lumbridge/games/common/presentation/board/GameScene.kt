package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope

/** What a [GameBoard] plays. Everything is in board units, whatever the size of the phone. */
interface GameScene {
    /** Moves the game on. [seconds] is never long, even after the phone was busy. */
    fun onFrame(seconds: Float)

    /**
     * Draws the board. The game itself plays between 0 and 390 across; [area] is everything on
     * show, which is taller on most phones and wider on a tablet or a computer.
     */
    fun DrawScope.draw(area: Rect)
}
