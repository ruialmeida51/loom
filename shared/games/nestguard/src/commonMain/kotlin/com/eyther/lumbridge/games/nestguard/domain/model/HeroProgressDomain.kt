package com.eyther.lumbridge.games.nestguard.domain.model

data class HeroProgressDomain(
    val level: Int = 1,
    val tricks: Set<TrickDomain> = emptySet(),
    val gear: Map<GearSlotDomain, GearDomain> = emptyMap(),
) {
    fun trick(pair: Int): TrickDomain? = tricks.firstOrNull { it.pair == pair }
}
