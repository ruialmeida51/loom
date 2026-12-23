package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxMoveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import kotlin.math.abs
import kotlinx.coroutines.flow.first

private const val SWIPE = 17f

/** Turns one finger into moves: a swipe swaps, and so does tapping two buttons in turn. */
internal class BoxFinger(
    private val board: () -> BoxBoard,
    private val onMove: (move: BoxMoveDomain) -> Unit,
) : BoardTouch {
    private var from: Offset? = null

    // The button waiting for a second tap.
    var chosen: BoxCellDomain? = null
        private set

    override fun onDown(at: Offset) {
        from = at
    }

    override fun onMove(at: Offset) {
        val start = from ?: return
        val way = at - start
        if (way.getDistance() < SWIPE) return
        from = null
        chosen = null
        val cell = BoxPlaces.cellAt(start)
        val across = abs(way.x) > abs(way.y)
        val to = if (across) {
            cell.copy(column = cell.column + if (way.x > 0) 1 else -1)
        } else {
            cell.copy(row = cell.row + if (way.y > 0) 1 else -1)
        }
        onMove(BoxMoveDomain.Swap(from = cell, to = to))
    }

    override fun onUp(at: Offset) {
        val cell = from?.let(BoxPlaces::cellAt) ?: return
        val first = chosen
        from = null
        chosen = null
        val piece = board()[cell] ?: return
        when {
            piece is BoxPieceDomain.Tool -> onMove(BoxMoveDomain.Use(cell))
            first == null -> chosen = cell
            first.isBeside(cell) -> onMove(BoxMoveDomain.Swap(from = first, to = cell))
            first != cell -> chosen = cell
        }
    }

    override fun onCancel() {
        from = null
    }
}
