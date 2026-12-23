package com.eyther.lumbridge.games.catrunner.domain.model

/** What the roofs belong to. Only the looks change, and what stands there to be broken. */
enum class DistrictDomain(val ownLoot: List<LootDomain>) {
    OLD_TOWN(emptyList()),
    HAUNTED(listOf(LootDomain.PUMPKIN, LootDomain.CRYSTAL_BALL)),
    ARCADE(listOf(LootDomain.CARTRIDGES)),
    SPACE(listOf(LootDomain.ROBOT)),
    FILM(listOf(LootDomain.POPCORN)),
}
