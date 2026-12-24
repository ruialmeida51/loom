package com.eyther.lumbridge.games.catrunner.domain.model

/** How the cat looks, and one small thing it is good for. The [price] is in fish. */
enum class DisguiseDomain(val price: Int, val perks: PerksDomain) {
    BOW(price = 120, perks = PerksDomain(fish = 0.05f)),
    THIMBLE(price = 250, perks = PerksDomain(longer = mapOf(PowerDomain.SHIELD to 2f))),
    WITCH(price = 300, perks = PerksDomain(longer = mapOf(PowerDomain.MAGNET to 1f))),
    COSY(price = 400, perks = PerksDomain(combo = 0.5f)),
    PIXEL_GLASSES(price = 500, perks = PerksDomain(golden = 2)),
    NIGHTCAP(price = 700, perks = PerksDomain(longer = mapOf(PowerDomain.SPRINGS to 1f))),
    DETECTIVE(price = 850, perks = PerksDomain(escape = 0.25f)),
    SPACE_HELMET(price = 1_000, perks = PerksDomain(longer = mapOf(PowerDomain.DASH to 0.5f))),
    CROWN(price = 1_200, perks = PerksDomain(fish = 0.1f)),
}
