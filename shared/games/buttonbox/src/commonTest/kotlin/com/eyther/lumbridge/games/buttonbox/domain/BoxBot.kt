package com.eyther.lumbridge.games.buttonbox.domain

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxMoveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxPlay
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxStep
import com.eyther.lumbridge.games.buttonbox.domain.play.findMoves
import com.eyther.lumbridge.games.common.domain.chance.Dice

/** Plays drawers so a test can say how long they take. */
internal object BoxBot {
    private const val PATIENCE = 400

    /** Plays until the drawer is finished, or for this many [swaps]. */
    fun play(
        start: BoxRoundDomain,
        careful: Boolean,
        swaps: Int = PATIENCE,
    ): BoxRoundDomain {
        val dice = Dice(seed = start.luck)
        var round = start
        while (!round.finished && round.swaps < swaps) {
            val moves = dice.shuffle(round.board.findMoves())
            val move = if (careful) moves.maxBy { worth(round, it) } else moves.first()
            round = BoxPlay(round).play(move).last().round
        }
        return round
    }

    private fun BoxBoard.keyDepth(): Int = shape.cells.filter(::isKey).sumOf { it.row }

    // Looks one swap ahead, as somebody who is paying attention does.
    private fun worth(round: BoxRoundDomain, move: BoxMoveDomain): Int {
        val after = BoxPlay(round).play(move).first { it is BoxStep.Fell }.round
        val done = round.left.sum() - after.left.sum()
        val tools = after.board.pieces.count { it is BoxPieceDomain.Tool }
        val lower = after.board.keyDepth() - round.board.keyDepth()
        val gone = after.buttons - round.buttons
        return done * 3 + lower * 2 + tools * 2 + gone / 3
    }
}
