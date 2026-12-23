package com.eyther.lumbridge.games.tidyup.domain.cupboard

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.tidyup.domain.TidyTuning
import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import com.eyther.lumbridge.games.tidyup.domain.model.FindDomain
import com.eyther.lumbridge.games.tidyup.domain.model.HiddenFindDomain
import com.eyther.lumbridge.games.tidyup.domain.model.IdeaDomain
import com.eyther.lumbridge.games.tidyup.domain.model.RoomDomain
import com.eyther.lumbridge.games.tidyup.domain.model.ShelfDomain
import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain
import com.eyther.lumbridge.games.tidyup.domain.model.ThingDomain
import kotlinx.coroutines.flow.firstOrNull

/** Fills a cupboard and makes a mess of it. Every one of them can be tidied. */
internal class CupboardFiller(private val seed: Int) {
    private val dice = Dice(seed = seed)

    fun fill(number: Int): CupboardDomain {
        val room = RoomDomain.entries[(number - 1) % RoomDomain.entries.size]
        val count = if (number < TidyTuning.FOURTH_SHELF_FROM) {
            TidyTuning.FIRST_SHELVES
        } else {
            TidyTuning.SHELVES
        }
        val kinds = dice.shuffle(room.things).take(count)
        val tidy = kinds.mapIndexed { index, kind ->
            ShelfDomain(kind = kind, things = things(kind = kind, home = index, number = number))
        }
        val shelves = strayed(shelves = tidy.map(::messedUp), number = number)
        val hiding = dice.pick(shelves.flatMap(ShelfDomain::things))
        return CupboardDomain(
            number = number,
            seed = seed,
            room = room,
            shelves = shelves,
            before = shelves,
            hidden = HiddenFindDomain(
                find = dice.pick(FindDomain.entries),
                behind = hiding.id,
            ),
        )
    }

    private fun things(kind: ThingDomain, home: Int, number: Int): List<StoodThingDomain> {
        val count = (TidyTuning.FEWEST_THINGS + dice.below(2) +
            number / TidyTuning.CUPBOARDS_PER_THING).coerceAtMost(kind.idea.most)
        return List(count) { rank ->
            StoodThingDomain(
                id = home * TidyTuning.MOST_ON_A_SHELF + rank,
                kind = kind,
                home = home,
                rank = rank,
                of = count,
                look = dice.below(LOOKS),
                shade = dice.below(LOOKS),
            )
        }
    }

    private fun messedUp(shelf: ShelfDomain): ShelfDomain {
        val turned = when (shelf.idea) {
            // One of each at least, so there is something to do.
            IdeaDomain.FACING -> shelf.things.mapIndexed { index, thing ->
                thing.copy(flipped = if (index < 2) index == 0 else dice.chance(0.5f))
            }
            IdeaDomain.STRAIGHT -> shelf.things.mapIndexed { index, thing ->
                val crooked = index == 0 || dice.chance(TidyTuning.CROOKED_CHANCE)
                thing.copy(tilt = if (crooked) crookedness() else 0f)
            }
            IdeaDomain.COLOUR, IdeaDomain.HEIGHT, IdeaDomain.FULLNESS, IdeaDomain.SIZE,
            IdeaDomain.BURNT -> shelf.things
        }
        var mixed = shelf.copy(things = dice.shuffle(turned))
        while (mixed.inOrder) mixed = mixed.copy(things = dice.shuffle(turned))
        return mixed
    }

    private fun crookedness(): Float {
        val degrees = dice.between(from = TidyTuning.LEAST_CROOKED, to = TidyTuning.MOST_CROOKED)
        return if (dice.chance(0.5f)) degrees else -degrees
    }

    private fun strayed(shelves: List<ShelfDomain>, number: Int): List<ShelfDomain> {
        val strays = ((number + 1) / TidyTuning.CUPBOARDS_PER_STRAY)
            .coerceAtMost(TidyTuning.MOST_STRAYS)
        val mixed = shelves.map { it.things.toMutableList() }
        repeat(strays) {
            val from = dice.below(mixed.size)
            val to = (from + 1 + dice.below(mixed.size - 1)) % mixed.size
            val thing = mixed[from].firstOrNull { it.home == from }
            val fits = mixed[from].size > TidyTuning.FEWEST_LEFT_ON_A_SHELF &&
                mixed[to].size < TidyTuning.MOST_ON_A_SHELF
            if (thing == null || !fits) return@repeat
            mixed[from].remove(thing)
            mixed[to].add(index = dice.below(mixed[to].size + 1), element = thing)
        }
        return shelves.mapIndexed { index, shelf -> shelf.copy(things = mixed[index]) }
    }

    private companion object {
        const val LOOKS = 8
    }
}
