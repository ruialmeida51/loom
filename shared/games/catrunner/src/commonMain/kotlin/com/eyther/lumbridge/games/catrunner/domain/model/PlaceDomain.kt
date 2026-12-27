package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * Where a run takes place, from its first metre to its last.
 *
 * @param opensAt the furthest you have to have been anywhere, in metres.
 * @param ownLoot what stands only here to be broken.
 */
enum class PlaceDomain(val opensAt: Int, val ownLoot: List<LootDomain> = emptyList()) {
    // Chimneys, and nothing else to learn.
    ROOFTOPS(opensAt = 0),

    // Washing hangs over the walls, and there it is better not to jump.
    GARDENS(opensAt = 250, ownLoot = listOf(LootDomain.GNOME, LootDomain.PUMPKIN)),

    // Awnings throw the cat on to the next one.
    MARKET(opensAt = 500, ownLoot = listOf(LootDomain.POPCORN, LootDomain.CRYSTAL_BALL)),

    // Pallets on cranes go up and down.
    HARBOUR(opensAt = 900, ownLoot = listOf(LootDomain.ROBOT, LootDomain.CARTRIDGES)),

    // Ice carries the cat off a little faster.
    SNOW(opensAt = 1_400, ownLoot = listOf(LootDomain.CAKE)),
}
