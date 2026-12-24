package com.eyther.lumbridge.games.catrunner.domain.model

/** What the roofs of a place belong to: how they look, and what stands there to be broken. */
enum class DistrictDomain(val ownLoot: List<LootDomain>) {
    OLD_TOWN(emptyList()),
    GARDENS(listOf(LootDomain.GNOME, LootDomain.PUMPKIN)),
    MARKET(listOf(LootDomain.POPCORN, LootDomain.CRYSTAL_BALL)),
    HARBOUR(listOf(LootDomain.ROBOT, LootDomain.CARTRIDGES)),
    SNOW(listOf(LootDomain.CAKE)),
    HAUNTED(listOf(LootDomain.PUMPKIN, LootDomain.CRYSTAL_BALL)),
    ARCADE(listOf(LootDomain.CARTRIDGES)),
    SPACE(listOf(LootDomain.ROBOT)),
    FILM(listOf(LootDomain.POPCORN)),
}
