package com.eyther.lumbridge.games.upstairs.domain.model

/** @param secret nobody is told about it until it is played. The best ones come last. */
enum class HandKindDomain(val secret: Boolean = false) {
    HIGH_CARD,
    PAIR,
    TWO_PAIR,
    THREE_ALIKE,
    STRAIGHT,
    FLUSH,
    FULL_HOUSE,
    FOUR_ALIKE,
    STRAIGHT_FLUSH,
    FIVE_ALIKE(secret = true),
    FULL_FLUSH(secret = true),
    FIVE_THE_SAME(secret = true),
}
