package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** What a [GameBoard] plays. Everything is in board units, whatever the size of the phone. */
interface GameScene {
    // How long the board stays exactly as it is now, asked after each onFrame. Drawing costs
    // battery, so say Duration.INFINITE when nothing moves, DRIFT when only decoration does
    // and the default while the game itself moves.
    //
    // A finger always ends the rest. So does a change of any Compose state read here, so read
    // whatever comes from outside before anything else.
    val restsFor: Duration get() = Duration.ZERO

    /**
     * Moves the game on. [seconds] is never long, even after the phone was busy. Only a scene that
     * rested as long as it asked to gets all of that time at once.
     */
    fun onFrame(seconds: Float)

    /**
     * Draws the board. The game itself plays between 0 and 390 across; [area] is everything on
     * show, which is taller on most phones and wider on a tablet or a computer.
     */
    fun DrawScope.draw(area: Rect)

    companion object {
        // Thirty frames a second, enough for whatever only sways, glows or breathes.
        val DRIFT: Duration = 1.seconds / 30
    }
}
