package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.rules

/** The charms after [events], as far as those let any of them grow or start over. */
internal fun List<OwnedCharmDomain>.grownBy(
    events: List<GrowthEventDomain>,
    times: Int = 1,
): List<OwnedCharmDomain> = map { owned ->
    var grown = owned.grown
    for (growth in owned.charm.rules.growth.filter { it.on in events }) {
        val by = growth.by
        grown = when {
            by == null -> 0
            by > 0 -> grown + by * times
            else -> grown
        }
    }
    owned.copy(grown = grown)
}

/**
 * The charms after [events] took something off them, [times] over. One that crumbles is gone at
 * nothing.
 */
internal fun List<OwnedCharmDomain>.shrunkBy(
    events: List<GrowthEventDomain>,
    times: Int = 1,
): List<OwnedCharmDomain> = map { owned ->
    val less = owned.charm.rules.growth.filter { it.on in events }
        .sumOf { (it.by ?: 0).coerceAtMost(0) }
    owned.copy(grown = (owned.grown + less * times).coerceAtLeast(0))
}.filterNot { it.charm.rules.crumbles && it.grown == 0 }
