package com.eyther.lumbridge.games.catrunner.domain.model

/** Something to run into on purpose. */
sealed interface LooseDomain {
    data object Fish : LooseDomain

    /** Worth many of the others, and only for who jumps again in the air. */
    data object GoldenFish : LooseDomain
    data class Breakable(val loot: LootDomain) : LooseDomain
    data class Power(val power: PowerDomain) : LooseDomain
}
