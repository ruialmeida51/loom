package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxMoveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import kotlinx.coroutines.flow.map

/** Every swap that makes a match, and every tool that can be used. */
internal fun BoxBoard.findMoves(): List<BoxMoveDomain> = shape.cells.flatMap { cell ->
    val right = cell.copy(column = cell.column + 1)
    val below = cell.copy(row = cell.row + 1)
    val swaps = listOf(right, below)
        .filter { other -> canMatch(from = cell, to = other) }
        .map { other -> BoxMoveDomain.Swap(from = cell, to = other) }
    if (this[cell] is BoxPieceDomain.Tool) swaps + BoxMoveDomain.Use(cell) else swaps
}

private fun BoxBoard.canMatch(from: BoxCellDomain, to: BoxCellDomain): Boolean {
    if (!canMove(from) || !canMove(to) || kind(from) == kind(to)) return false
    val swapped = swapped(from = from, to = to)
    return swapped.hasMatchAt(from) || swapped.hasMatchAt(to)
}
