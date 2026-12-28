package com.eyther.lumbridge.games.buttonbox.domain.model

import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard

/**
 * A drawer as it is drawn, a sign for each place:
 *
 * - `.` nothing, `#` a button
 * - `+` a patch under it, `2` two of them, `x` a knot around it, `%` a patch and a knot
 * - `t` a tin, `T` a tin with two lids
 * - `k` a key, `*` a tool
 * - `G` the giant knot, `Q` the moth queen, once for each place they take
 */
data class BoxMapDomain(private val rows: List<String>) {
    val shape: BoxShapeDomain = BoxShapeDomain(
        cells = BoxCellDomain.everyCell.filter { cell -> this[cell] != NOTHING },
    )

    init {
        require(rows.size == BoxBoard.ROWS && rows.all { it.length == BoxBoard.COLUMNS }) {
            "A map has ${BoxBoard.ROWS} rows of ${BoxBoard.COLUMNS}"
        }
    }

    operator fun get(cell: BoxCellDomain): Char = rows[cell.row][cell.column]

    fun cells(signs: String): List<BoxCellDomain> = shape.cells.filter { this[it] in signs }

    fun mirrored(): BoxMapDomain = copy(rows = rows.map { it.reversed() })

    companion object {
        const val PATCHES = "+%"
        const val DOUBLE_PATCHES = "2"
        const val KNOTS = "x%"
        const val TIN = "t"
        const val DOUBLE_TIN = "T"
        const val KEYS = "k"
        const val TOOLS = "*"
        const val GIANT_KNOT = "G"
        const val MOTH_QUEEN = "Q"
        private const val NOTHING = '.'

        val FULL = BoxMapDomain(rows = List(BoxBoard.ROWS) { "#".repeat(BoxBoard.COLUMNS) })
    }
}
