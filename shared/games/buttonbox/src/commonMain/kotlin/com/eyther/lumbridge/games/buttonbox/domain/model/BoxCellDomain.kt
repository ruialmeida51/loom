package com.eyther.lumbridge.games.buttonbox.domain.model

import kotlin.math.abs

/** A place in the box. */
data class BoxCellDomain(val column: Int, val row: Int) {
    fun isBeside(other: BoxCellDomain): Boolean =
        abs(column - other.column) + abs(row - other.row) == 1
}
