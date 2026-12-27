package com.eyther.lumbridge.games.upstairs.domain.model

/** @param kept how many of the things [inside] can be kept. */
enum class ParcelSizeDomain(val inside: Int, val kept: Int) {
    SMALL(inside = 3, kept = 1),
    LARGE(inside = 5, kept = 1),
    HUGE(inside = 5, kept = 2),
}
