package com.eyther.lumbridge.games.catrunner.domain.model.level

import com.eyther.lumbridge.games.catrunner.domain.level.LevelTuning
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain

private const val SHELF_IN = 12f

/**
 * One way home over the roofs. Heights go up from the street, and one is a pixel of the drawings.
 *
 * @param loot what the cat takes from the fishmonger.
 * @param speed how fast the cat runs, all the way.
 * @param houses and the awnings between them, from the first to the last.
 * @param ledges what else there is to stand on, above and below the houses.
 * @param lanterns where the cat goes on after it was caught.
 * @param chase the stretch where the fishmonger throws things.
 * @param edge the end of the last roof before home.
 * @param home where the cat's own roof starts, and [spot] is where it lies down.
 */
data class LevelDomain(
    val number: Int,
    val place: PlaceDomain,
    val loot: LootDomain,
    val power: PowerDomain,
    val speed: Float,
    val houses: List<StandDomain>,
    val ledges: List<StandDomain>,
    val things: List<LevelThingDomain>,
    val signs: List<SignDomain>,
    val lanterns: List<Float>,
    val chase: ClosedFloatingPointRange<Float>,
    val edge: Float,
    val home: Float,
    val spot: Float,
) {
    // The one that throws the cat home.
    val lastAwning: StandDomain get() = houses[houses.lastIndex - 1]
    // Its own roof ends there, and what lies on the edge falls.
    val shelf: Float get() = houses.last().end - SHELF_IN
    val secrets: Int get() = things.count { it.kind == ThingKindDomain.SECRET }

    // All there is to have, pots included.
    val fish: Int
        get() = things.count { it.kind == ThingKindDomain.FISH } +
            things.count { it.kind == ThingKindDomain.POT } * LevelTuning.FISH_IN_A_POT
}
