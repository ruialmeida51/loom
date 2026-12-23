package com.eyther.lumbridge.games.catrunner.domain.model

/** They change nothing but how the cat looks. The [price] is in fish. */
enum class DisguiseDomain(val price: Int) {
    BOW(120),
    THIMBLE(250),
    WITCH(300),
    COSY(400),
    PIXEL_GLASSES(500),
    NIGHTCAP(700),
    DETECTIVE(850),
    SPACE_HELMET(1_000),
    CROWN(1_200),
}
