package com.eyther.lumbridge.games.sockmatch.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import kotlin.math.abs
import kotlin.math.sin

private const val FIRST_PEG = 48f
private const val PEG_APART = 49f
private const val LINE_Y = 668f
private const val SAG = 9f
private const val CHAIR_X = 96f
private const val CHAIR_Y = 741f
private const val CHAIR_WIDTH = 204f
private const val CHAIR_APART = 36f
private const val NEAR_ENOUGH = 0.1f

/** Where a sock is on the board. It glides to where it should be instead of jumping there. */
internal class SockPlace(var x: Float, var y: Float, var scale: Float, var turn: Float) {
    val at: Offset get() = Offset(x = x, y = y)

    /** @return whether it still has some way to go that can be seen. */
    fun glideTo(goal: SockPlace, part: Float): Boolean {
        x += (goal.x - x) * part
        y += (goal.y - y) * part
        scale += (goal.scale - scale) * part
        turn += (goal.turn - turn) * part
        return maxOf(abs(goal.x - x), abs(goal.y - y), abs(goal.turn - turn)) > NEAR_ENOUGH
    }

    companion object {
        fun inPile(sock: SockDomain) =
            SockPlace(x = sock.x, y = sock.y, scale = 1.3f, turn = sock.turn)

        fun onLine(peg: Int) = SockPlace(
            x = pegX(peg),
            y = LINE_Y + sag(pegX(peg)),
            scale = 0.98f,
            turn = 1f,
        )

        // They squeeze up when there are many.
        fun onChair(index: Int, count: Int) = SockPlace(
            x = CHAIR_X + index * minOf(CHAIR_APART, CHAIR_WIDTH / count),
            y = CHAIR_Y,
            scale = 0.68f,
            turn = 29f,
        )

        fun pegX(peg: Int): Float = FIRST_PEG + peg * PEG_APART

        fun sag(x: Float): Float = sin(x / 390 * 3.14f) * SAG
    }
}
