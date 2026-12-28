package com.eyther.lumbridge.games.buttonbox.domain

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxShapeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxDealer
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxDrawers
import com.eyther.lumbridge.games.buttonbox.domain.play.findMoves
import com.eyther.lumbridge.games.buttonbox.domain.play.wraps
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val KNOT_DRAWER = 6

class BoxKnotsTest {
    @Test
    fun aBoardThatHasToBeDealtAgainKeepsItsKnotsAndMoths() {
        val dealer = BoxDealer(dice = Dice(seed = 1), nextId = 0)
        val kinds = ButtonKindDomain.entries
        // Six loose buttons, none beside another, so no shuffle ever makes a move.
        val stuck = dealer.deal(shape = BoxShapeDomain.FULL, kinds = kinds).wrappedWhere { index ->
            when {
                index % 9 != 0 || index / 9 == 6 -> BoxWrapDomain.KNOT
                index < 18 -> BoxWrapDomain.MOTH
                else -> null
            }
        }
        assertTrue(stuck.findMoves().isEmpty())

        val shaken = dealer.shake(board = stuck, kinds = kinds)

        assertTrue(shaken.findMoves().isNotEmpty())
        for (wrap in BoxWrapDomain.entries) assertEquals(stuck.wraps(wrap), shaken.wraps(wrap))
    }

    @Test
    fun aDrawerKeptWithoutItsKnotsCanStillBeFinished() {
        val opened = BoxDrawers.open(number = KNOT_DRAWER, luck = 1)
        val stuck = opened.copy(board = opened.board.wrappedWhere { null })
        assertEquals(0, stuck.board.wraps(BoxWrapDomain.KNOT))

        val next = BoxBot.play(stuck, careful = false, swaps = 1)

        assertEquals(next.left.first(), next.board.wraps(BoxWrapDomain.KNOT))
        assertTrue(BoxBot.play(next, careful = false).finished)
    }

    private fun BoxBoard.wrappedWhere(wrap: (index: Int) -> BoxWrapDomain?): BoxBoard = copy(
        pieces = pieces.mapIndexed { index, piece ->
            if (piece is BoxPieceDomain.Button) piece.copy(wrap = wrap(index)) else piece
        },
    )
}
