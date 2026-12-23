package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard
import kotlin.math.floor

/** Where the box lies on the board, which is 390 across. */
internal object BoxPlaces {
    const val TILE = 52f
    const val LEFT = 13f
    const val BOTTOM = TILE * BoxBoard.ROWS

    fun middle(cell: BoxCellDomain): Offset =
        middle(column = cell.column.toFloat(), row = cell.row.toFloat())

    fun middle(column: Float, row: Float): Offset =
        Offset(x = LEFT + (column + 0.5f) * TILE, y = (row + 0.5f) * TILE)

    fun cellAt(at: Offset): BoxCellDomain = BoxCellDomain(
        column = floor((at.x - LEFT) / TILE).toInt(),
        row = floor(at.y / TILE).toInt(),
    )
}
