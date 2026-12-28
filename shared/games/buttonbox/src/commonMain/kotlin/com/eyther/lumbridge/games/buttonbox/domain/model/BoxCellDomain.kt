package com.eyther.lumbridge.games.buttonbox.domain.model

import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard
import kotlin.math.abs

/** A place in the box. */
data class BoxCellDomain(val column: Int, val row: Int) {
    fun isBeside(other: BoxCellDomain): Boolean =
        abs(column - other.column) + abs(row - other.row) == 1

    /** Whether something that hits [cells] is felt here: right on it, or beside it. */
    fun isReachedBy(cells: Set<BoxCellDomain>): Boolean = this in cells || cells.any(::isBeside)

    companion object {
        // Kept here and not in BoxBoard, which needs a shape before it can load.
        val everyCell: List<BoxCellDomain> = List(BoxBoard.COLUMNS * BoxBoard.ROWS) { index ->
            BoxCellDomain(column = index % BoxBoard.COLUMNS, row = index / BoxBoard.COLUMNS)
        }
    }
}
