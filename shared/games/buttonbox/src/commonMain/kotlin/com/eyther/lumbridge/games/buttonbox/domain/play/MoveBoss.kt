package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxBossDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice

// Who is in the way, if anybody still is.
internal val BoxBoard.boss: BoxBossDomain?
    get() = pieces.firstNotNullOfOrNull { piece ->
        if (piece is BoxPieceDomain.Boss) piece.boss else null
    }

/**
 * The boss changes places with the buttons somewhere else, where that matches nothing by itself
 * and leaves a move to make. It stays when there is no such place.
 */
internal fun BoxBoard.withBossElsewhere(dice: Dice): BoxBoard {
    val size = boss?.size ?: return this
    val from = shape.cells.filter(::isBoss)
    for (corner in dice.shuffle(shape.cells)) {
        val to = List(size * size) { part ->
            BoxCellDomain(column = corner.column + part % size, row = corner.row + part / size)
        }
        if (!to.all(::canMove)) continue
        val moved = with(to.zip(from.map(::get)).toMap() + from.zip(to.map(::get)))
        if (moved.findMatches().isEmpty() && moved.findMoves().isNotEmpty()) return moved
    }
    return this
}
