package com.eyther.lumbridge.games.tidyup.domain.cupboard

import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import com.eyther.lumbridge.games.tidyup.domain.model.IdeaDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyMoveDomain

/** The cupboard after [move], or the same one when it changes nothing. */
internal fun CupboardDomain.after(move: TidyMoveDomain): CupboardDomain {
    val moved = when (move) {
        is TidyMoveDomain.Stand -> standing(move)
        is TidyMoveDomain.Turn -> turned(move.thing)
    }
    if (moved == this) return this
    val from = shelves.indexOfFirst { shelf -> shelf.things.any { it.id == move.thing } }
    val uncovers = hidden.behind == move.thing && hidden.shelf == null
    return moved.copy(
        moves = moves + 1,
        hidden = if (uncovers) hidden.copy(shelf = from) else hidden,
    )
}

private fun CupboardDomain.standing(move: TidyMoveDomain.Stand): CupboardDomain {
    val from = shelves.indexOfFirst { shelf -> shelf.things.any { it.id == move.thing } }
    if (from < 0) return this
    val place = shelves[from].things.indexOfFirst { it.id == move.thing }
    val thing = shelves[from].things[place]
    val without = shelves.map { shelf -> shelf.copy(things = shelf.things - thing) }
    // Taking it out moves everything after it up.
    val at = if (from == move.shelf && place < move.place) move.place - 1 else move.place
    val target = without[move.shelf]
    val things = target.things.take(at) + thing + target.things.drop(at)
    return copy(
        shelves = without.mapIndexed { index, shelf ->
            if (index == move.shelf) shelf.copy(things = things) else shelf
        },
    )
}

private fun CupboardDomain.turned(id: Int): CupboardDomain = copy(
    shelves = shelves.map { shelf ->
        shelf.copy(
            things = shelf.things.map { thing ->
                when {
                    thing.id != id -> thing
                    thing.kind.idea == IdeaDomain.FACING -> thing.copy(flipped = !thing.flipped)
                    else -> thing.copy(tilt = 0f)
                }
            },
        )
    },
)
