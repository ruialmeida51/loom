package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val SHORTEST = 3
private const val FOR_SCISSORS = 4
private const val FOR_THIMBLE = 5

/** Every match on the board. Lines and squares that touch count as one. */
internal fun BoxBoard.findMatches(): List<BoxMatch> {
    val across = findLines(columns = 1, rows = 0)
    val down = findLines(columns = 0, rows = 1)
    val squares = shape.cells.map(::squareFrom).filter(::isOneKind)
    val left = (across + down + squares).toMutableList()
    return buildList {
        while (left.isNotEmpty()) {
            val group = mutableListOf(left.removeAt(0))
            while (true) {
                val touching = left.firstOrNull { line -> group.any { it.any(line::contains) } }
                    ?: break
                left -= touching
                group += touching
            }
            add(
                BoxMatch(
                    cells = group.flatten().toSet(),
                    tool = toolFor(
                        across = group.filter(across::contains),
                        down = group.filter(down::contains),
                        square = group.any(squares::contains),
                    ),
                ),
            )
        }
    }
}

internal fun BoxBoard.hasMatchAt(cell: BoxCellDomain): Boolean {
    val kind = kind(cell) ?: return false
    fun reach(columns: Int, rows: Int): Int =
        lineFrom(start = cell, columns = columns, rows = rows, kind = kind).size - 1

    return reach(columns = -1, rows = 0) + reach(columns = 1, rows = 0) >= SHORTEST - 1 ||
        reach(columns = 0, rows = -1) + reach(columns = 0, rows = 1) >= SHORTEST - 1 ||
        squareFrom(cell).any { corner ->
            isOneKind(
                squareFrom(
                    BoxCellDomain(
                        column = 2 * cell.column - corner.column,
                        row = 2 * cell.row - corner.row,
                    ),
                ),
            )
        }
}

private fun BoxBoard.findLines(columns: Int, rows: Int): List<List<BoxCellDomain>> =
    shape.cells.mapNotNull { start ->
        val kind = kind(start) ?: return@mapNotNull null
        val before = BoxCellDomain(column = start.column - columns, row = start.row - rows)
        if (kind(before) == kind) return@mapNotNull null
        lineFrom(start = start, columns = columns, rows = rows, kind = kind)
    }.filter { it.size >= SHORTEST }

private fun BoxBoard.lineFrom(
    start: BoxCellDomain,
    columns: Int,
    rows: Int,
    kind: ButtonKindDomain,
): List<BoxCellDomain> = generateSequence(start) { cell ->
    BoxCellDomain(column = cell.column + columns, row = cell.row + rows)
}.takeWhile { cell -> kind(cell) == kind }.toList()

private fun squareFrom(corner: BoxCellDomain): List<BoxCellDomain> = listOf(
    corner,
    corner.copy(column = corner.column + 1),
    corner.copy(row = corner.row + 1),
    BoxCellDomain(column = corner.column + 1, row = corner.row + 1),
)

private fun BoxBoard.isOneKind(cells: List<BoxCellDomain>): Boolean {
    val kind = kind(cells.first()) ?: return false
    return cells.all { cell -> kind(cell) == kind }
}

private fun toolFor(
    across: List<List<BoxCellDomain>>,
    down: List<List<BoxCellDomain>>,
    square: Boolean,
): BoxToolDomain? {
    val widest = across.maxOfOrNull { it.size } ?: 0
    val tallest = down.maxOfOrNull { it.size } ?: 0
    return when {
        maxOf(widest, tallest) >= FOR_THIMBLE -> BoxToolDomain.THIMBLE
        across.isNotEmpty() && down.isNotEmpty() -> BoxToolDomain.PINCUSHION
        widest >= FOR_SCISSORS -> BoxToolDomain.SCISSORS_DOWN
        tallest >= FOR_SCISSORS -> BoxToolDomain.SCISSORS_ACROSS
        square -> BoxToolDomain.NEEDLE
        else -> null
    }
}
