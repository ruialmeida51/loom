package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice

/** Puts [wrap] on [count] plain buttons, and leaves a move to make. */
internal fun BoxBoard.wrapped(count: Int, wrap: BoxWrapDomain, dice: Dice): BoxBoard {
    var board = this
    for (cell in dice.shuffle(shape.cells)) {
        if (board.wraps(wrap) - wraps(wrap) == count) break
        val button = board[cell]
        if (button !is BoxPieceDomain.Button || button.wrap != null) continue
        val wrapped = board.with(mapOf(cell to button.copy(wrap = wrap)))
        if (wrapped.findMoves().isNotEmpty()) board = wrapped
    }
    return board
}

/** Tops [wrap] up to [count]. */
internal fun BoxBoard.wrappedUpTo(count: Int, wrap: BoxWrapDomain, dice: Dice): BoxBoard {
    val missing = count - wraps(wrap)
    return if (missing > 0) wrapped(count = missing, wrap = wrap, dice = dice) else this
}

internal fun BoxBoard.wraps(wrap: BoxWrapDomain): Int =
    shape.cells.count { cell -> holds(cell = cell, wrap = wrap) }

/** Every moth goes to a plain button beside it, if there is one. */
internal fun BoxBoard.fluttered(dice: Dice): BoxBoard {
    val moths = shape.cells.filter { cell -> holds(cell = cell, wrap = BoxWrapDomain.MOTH) }
    return moths.fold(this) { board, cell ->
        val nearby = shape.cells.filter { other ->
            val piece = board[other]
            other.isBeside(cell) && piece is BoxPieceDomain.Button && piece.wrap == null
        }
        val from = board[cell]
        if (nearby.isEmpty() || from !is BoxPieceDomain.Button) return@fold board
        val next = dice.pick(nearby)
        val to = board[next]
        if (to !is BoxPieceDomain.Button) return@fold board
        board.with(
            mapOf(cell to from.copy(wrap = null), next to to.copy(wrap = BoxWrapDomain.MOTH)),
        )
    }
}
