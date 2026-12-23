package com.eyther.lumbridge.games.catrunner.domain.model

/** Something to run into on purpose. */
sealed interface LooseDomain {
    data object Fish : LooseDomain
    data class Breakable(val loot: LootDomain) : LooseDomain
    data class Power(val power: PowerDomain) : LooseDomain
}
