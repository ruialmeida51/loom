package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxShapeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain

/**
 * What lies where.
 *
 * @param pieces row by row, null where a drawer has no place or nothing has fallen in yet.
 * @param patches layers of cloth sewn under each place.
 */
data class BoxBoard(
    val shape: BoxShapeDomain,
    val pieces: List<BoxPieceDomain?>,
    val patches: List<Int> = List(COLUMNS * ROWS) { 0 },
) {
    operator fun get(cell: BoxCellDomain): BoxPieceDomain? =
        if (cell.column in 0 until COLUMNS && cell.row in 0 until ROWS) {
            pieces[index(cell)]
        } else {
            null
        }

    fun patch(cell: BoxCellDomain): Int = patches[index(cell)]

    fun kind(cell: BoxCellDomain): ButtonKindDomain? = when (val piece = this[cell]) {
        is BoxPieceDomain.Button -> piece.kind
        is BoxPieceDomain.Tool,
        is BoxPieceDomain.Tin,
        is BoxPieceDomain.Key,
        is BoxPieceDomain.Boss,
        null,
        -> null
    }

    fun holds(cell: BoxCellDomain, wrap: BoxWrapDomain): Boolean =
        when (val piece = this[cell]) {
            is BoxPieceDomain.Button -> piece.wrap == wrap
            is BoxPieceDomain.Tool,
            is BoxPieceDomain.Tin,
            is BoxPieceDomain.Key,
            is BoxPieceDomain.Boss,
            null,
            -> false
        }

    fun canMove(cell: BoxCellDomain): Boolean =
        this[cell] != null && !isFixed(cell) && !holds(cell = cell, wrap = BoxWrapDomain.KNOT)

    /** Whether everything else falls past it. */
    fun isFixed(cell: BoxCellDomain): Boolean = isTin(cell) || isBoss(cell)

    fun isBoss(cell: BoxCellDomain): Boolean = this[cell] is BoxPieceDomain.Boss

    fun isTin(cell: BoxCellDomain): Boolean = this[cell] is BoxPieceDomain.Tin

    fun isKey(cell: BoxCellDomain): Boolean = this[cell] is BoxPieceDomain.Key

    /** Keys as low as they can fall, which is where they leave the box. */
    fun keysAtTheBottom(): List<BoxCellDomain> = shape.cells
        .filterNot(::isFixed)
        .groupBy { it.column }
        .values
        .map { column -> column.maxBy { it.row } }
        .filter(::isKey)

    fun swapped(from: BoxCellDomain, to: BoxCellDomain): BoxBoard =
        with(mapOf(from to this[to], to to this[from]))

    fun with(changes: Map<BoxCellDomain, BoxPieceDomain?>): BoxBoard {
        val changed = pieces.toMutableList()
        for ((cell, piece) in changes) changed[index(cell)] = piece
        return copy(pieces = changed)
    }

    fun unpicked(cells: Collection<BoxCellDomain>): BoxBoard {
        val changed = patches.toMutableList()
        for (cell in cells) {
            changed[index(cell)] = (changed[index(cell)] - 1).coerceAtLeast(0)
        }
        return copy(patches = changed)
    }

    companion object {
        const val COLUMNS = 7
        const val ROWS = 8

        fun index(cell: BoxCellDomain): Int = cell.row * COLUMNS + cell.column
    }
}
