package com.eyther.lumbridge.games.catrunner.domain.model

/** Who runs. The [price] is in fish, and the first one is free because it did it. */
enum class RunnerDomain(val price: Int, val perks: PerksDomain) {
    BLACK_CAT(price = 0, perks = PerksDomain()),
    MARMALADE(price = 900, perks = PerksDomain(fish = 0.1f)),
    GRANNY(price = 2_400, perks = PerksDomain(combo = 1f)),
    SAUSAGE(price = 5_500, perks = PerksDomain(longer = mapOf(PowerDomain.DASH to 1f))),
    BARON(price = 11_000, perks = PerksDomain(reach = 0.35f)),
    GRANDAD(price = 20_000, perks = PerksDomain(shielded = true)),
}
