package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxShapeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice

private const val MOST_TRIES = 60

/** Fills a board, and puts new buttons in where others went. */
internal class BoxDealer(private val dice: Dice, private var nextId: Int) {
    val id: Int get() = nextId

    fun takeId(): Int = nextId++

    /** A board with nothing matched yet and at least one move to make. */
    fun deal(shape: BoxShapeDomain, kinds: List<ButtonKindDomain>): BoxBoard {
        var board: BoxBoard
        do {
            board = BoxBoard(
                shape = shape,
                pieces = List(BoxBoard.COLUMNS * BoxBoard.ROWS) { null },
            )
            for (cell in shape.cells) board = board.with(mapOf(cell to fitting(board, cell, kinds)))
        } while (board.findMoves().isEmpty())
        return board
    }

    /** Everything drops past what is fixed as far as it can, and new buttons follow from above. */
    fun settle(board: BoxBoard, kinds: List<ButtonKindDomain>): BoxBoard {
        val changes = mutableMapOf<BoxCellDomain, BoxPieceDomain?>()
        for (column in 0 until BoxBoard.COLUMNS) {
            val places = board.shape.cells
                .filter { it.column == column && !board.isFixed(it) }
                .reversed()
            val falling = places.mapNotNull(board::get)
            places.forEachIndexed { index, cell ->
                changes[cell] = falling.getOrNull(index)
                    ?: BoxPieceDomain.Button(id = takeId(), kind = dice.pick(kinds))
            }
        }
        return board.with(changes)
    }

    /**
     * Moves the loose buttons about until something can be matched. When nothing helps, new
     * ones are dealt around the tins and keys, with as many knots and moths as before.
     */
    fun shake(board: BoxBoard, kinds: List<ButtonKindDomain>): BoxBoard {
        val loose = board.shape.cells.filter(board::canMove)
        repeat(MOST_TRIES) {
            val mixed = board.with(loose.zip(dice.shuffle(loose.map(board::get))).toMap())
            if (mixed.findMatches().isEmpty() && mixed.findMoves().isNotEmpty()) return mixed
        }
        val kept = board.shape.cells
            .filter { board.isFixed(it) || board.isKey(it) }
            .associateWith(board::get)
        var dealt: BoxBoard
        do {
            dealt = deal(shape = board.shape, kinds = kinds)
                .with(kept)
                .copy(patches = board.patches)
        } while (dealt.findMoves().isEmpty())
        return BoxWrapDomain.entries.fold(dealt) { wrapped, wrap ->
            wrapped.wrapped(count = board.wraps(wrap), wrap = wrap, dice = dice)
        }
    }

    private fun fitting(
        board: BoxBoard,
        cell: BoxCellDomain,
        kinds: List<ButtonKindDomain>,
    ): BoxPieceDomain {
        val fitting = kinds.filter { kind ->
            val piece = BoxPieceDomain.Button(id = 0, kind = kind)
            !board.with(mapOf(cell to piece)).hasMatchAt(cell)
        }
        return BoxPieceDomain.Button(id = takeId(), kind = dice.pick(fitting))
    }
}
