package com.eyther.lumbridge.games.tidyup.domain.model

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import kotlin.math.abs
import kotlinx.coroutines.flow.firstOrNull

/**
 * A cupboard being tidied.
 *
 * @param seed what it was filled from. No two have the same one.
 * @param before how it was found, to compare with.
 * @param chain good moves so far. A bad one does not break it.
 */
data class CupboardDomain(
    val number: Int,
    val seed: Int,
    val room: RoomDomain,
    val shelves: List<ShelfDomain>,
    val before: List<ShelfDomain>,
    val hidden: HiddenFindDomain,
    val moves: Int = 0,
    val chain: Int = 0,
    val points: Int = 0,
) {
    val finished: Boolean get() = shelves.indices.all(::isTidy)

    // From 0 to 1. A shelf that is nearly there counts a little.
    val part: Float
        get() {
            val tidy = shelves.indices.count(::isTidy)
            val nearly = (order / (things * MOST_ORDER)).coerceAtMost(NEARLY)
            return (tidy + nearly * (shelves.size - tidy) / 2) / shelves.size
        }

    val things: Int get() = shelves.sumOf { it.things.size }

    // How much is right: things on their own shelf, and more when they also stand right there.
    val order: Float
        get() = shelves.withIndex().sumOf { (index, shelf) -> order(index, shelf) }.toFloat()

    /** Nothing that belongs elsewhere, nothing missing, and in order either way round. */
    fun isTidy(index: Int): Boolean {
        val shelf = shelves[index]
        val first = shelf.things.firstOrNull() ?: return false
        return shelf.things.all { it.home == index } &&
            shelf.things.size == first.of && shelf.inOrder
    }

    private fun order(index: Int, shelf: ShelfDomain): Double =
        shelf.things.withIndex().sumOf { (place, thing) ->
            when {
                thing.home != index -> 0.0
                standsRight(shelf, place) -> MOST_ORDER.toDouble()
                else -> AT_HOME
            }
        }

    private fun standsRight(shelf: ShelfDomain, place: Int): Boolean {
        val thing = shelf.things[place]
        return when (shelf.idea) {
            IdeaDomain.FACING -> thing.flipped == shelf.things.first().flipped
            IdeaDomain.STRAIGHT -> thing.tilt == 0f
            IdeaDomain.COLOUR, IdeaDomain.HEIGHT, IdeaDomain.FULLNESS, IdeaDomain.SIZE,
            IdeaDomain.BURNT -> {
                val before = shelf.things.getOrNull(place - 1)
                before != null && before.home == thing.home &&
                    abs(before.rank - thing.rank) == 1
            }
        }
    }

    private companion object {
        const val AT_HOME = 0.5
        const val MOST_ORDER = 1.5f
        const val NEARLY = 0.9f
    }
}
