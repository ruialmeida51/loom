package com.eyther.lumbridge.games.catrunner.domain.model

/** Who runs. The [price] is in fish, and the first one is free because it did it. */
enum class RunnerDomain(val price: Int) {
    BLACK_CAT(price = 0),
    MARMALADE(price = 400),
    GRANNY(price = 900),
    SAUSAGE(price = 1_800),
    BARON(price = 3_000),
    GRANDAD(price = 5_000),
}
