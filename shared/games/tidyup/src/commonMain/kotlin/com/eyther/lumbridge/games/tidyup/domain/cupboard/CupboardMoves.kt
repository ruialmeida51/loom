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
    val from = shelfOf(move.thing)
    val uncovers = hidden.behind == move.thing && hidden.shelf == null
    return moved.copy(
        moves = moves + 1,
        hidden = if (uncovers) hidden.copy(shelf = from) else hidden,
    )
}

/** The shelf that [thing] stands on, or -1 when it isn't in this cupboard. */
internal fun CupboardDomain.shelfOf(thing: Int): Int =
    shelves.indexOfFirst { shelf -> shelf.things.any { it.id == thing } }

/**
 * Puts [thing] down on [shelf] at a [place] that was counted without the thing itself. Null when
 * that is where it stands, or when it isn't here any more.
 */
internal fun CupboardDomain.moveTo(thing: Int, shelf: Int, place: Int): TidyMoveDomain.Stand? {
    val from = shelfOf(thing)
    if (from < 0) return null
    val own = shelves[from].things.indexOfFirst { it.id == thing }
    if (shelf == from && place == own) return null
    // On its own shelf everything behind it moves up.
    val behind = shelf == from && place > own
    return TidyMoveDomain.Stand(
        thing = thing,
        shelf = shelf,
        place = if (behind) place + 1 else place,
    )
}

private fun CupboardDomain.standing(move: TidyMoveDomain.Stand): CupboardDomain {
    val from = shelfOf(move.thing)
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
