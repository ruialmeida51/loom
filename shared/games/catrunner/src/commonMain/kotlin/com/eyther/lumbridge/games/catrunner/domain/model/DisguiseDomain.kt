package com.eyther.lumbridge.games.catrunner.domain.model

/** What the cat has on. It helps with nothing. The [price] is in fish. */
enum class DisguiseDomain(val price: Int) {
    BOW(price = 120),
    THIMBLE(price = 250),
    WITCH(price = 300),
    COSY(price = 400),
    PIXEL_GLASSES(price = 500),
    NIGHTCAP(price = 700),
    DETECTIVE(price = 850),
    SPACE_HELMET(price = 1_000),
    CROWN(price = 1_200),
}
