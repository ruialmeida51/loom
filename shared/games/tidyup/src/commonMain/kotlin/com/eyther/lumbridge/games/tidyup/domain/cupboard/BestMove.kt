package com.eyther.lumbridge.games.tidyup.domain.cupboard

import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import com.eyther.lumbridge.games.tidyup.domain.model.IdeaDomain
import com.eyther.lumbridge.games.tidyup.domain.model.ShelfDomain
import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyMoveDomain
import kotlinx.coroutines.flow.firstOrNull

/** The move that helps most, or null when everything is tidy. Bram uses it, and so does the bot. */
internal fun CupboardDomain.bestMove(): TidyMoveDomain? {
    shelves.forEachIndexed { index, shelf ->
        val stray = shelf.things.firstOrNull { it.home != index }
        if (stray != null) return bringHome(stray)
    }
    val messy = shelves.indices.firstOrNull { !isTidy(it) } ?: return null
    val shelf = shelves[messy]
    return when (shelf.idea) {
        IdeaDomain.FACING -> {
            val mostFlipped = shelf.things.count { it.flipped } > shelf.things.size / 2
            TidyMoveDomain.Turn(shelf.things.first { it.flipped != mostFlipped }.id)
        }
        IdeaDomain.STRAIGHT -> TidyMoveDomain.Turn(shelf.things.first { it.tilt != 0f }.id)
        IdeaDomain.COLOUR, IdeaDomain.HEIGHT, IdeaDomain.FULLNESS, IdeaDomain.SIZE,
        IdeaDomain.BURNT -> shelf.nextInOrder(messy)
    }
}

// Beside its neighbours, whichever way round that shelf already runs.
private fun CupboardDomain.bringHome(stray: StoodThingDomain): TidyMoveDomain {
    val things = shelves[stray.home].things
    val highest = things.indexOfFirst { thing ->
        thing.rank == things.maxOf(StoodThingDomain::rank)
    }
    val downwards = things.size > 1 && highest < things.size / 2
    val place = things.indexOfFirst { thing ->
        if (downwards) thing.rank < stray.rank else thing.rank > stray.rank
    }
    return TidyMoveDomain.Stand(
        thing = stray.id,
        shelf = stray.home,
        place = if (place < 0) things.size else place,
    )
}

// Continues the way round that needs the fewest moves.
private fun ShelfDomain.nextInOrder(index: Int): TidyMoveDomain {
    val ranks = things.map(StoodThingDomain::rank)
    val upwards = ranks.startsLike(ranks.sorted())
    val downwards = ranks.startsLike(ranks.sortedDescending())
    val place = maxOf(upwards, downwards)
    val wanted = if (upwards >= downwards) place else ranks.lastIndex - place
    return TidyMoveDomain.Stand(
        thing = things.first { it.rank == wanted }.id,
        shelf = index,
        place = place,
    )
}

private fun List<Int>.startsLike(other: List<Int>): Int =
    zip(other).takeWhile { (now, right) -> now == right }.size
