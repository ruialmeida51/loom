package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * @param place where it comes in a straight. An ace also comes before a two.
 * @param points what it is worth in a hand.
 */
enum class RankDomain(val place: Int, val points: Int) {
    TWO(place = 2, points = 2),
    THREE(place = 3, points = 3),
    FOUR(place = 4, points = 4),
    FIVE(place = 5, points = 5),
    SIX(place = 6, points = 6),
    SEVEN(place = 7, points = 7),
    EIGHT(place = 8, points = 8),
    NINE(place = 9, points = 9),
    TEN(place = 10, points = 10),
    JACK(place = 11, points = 10),
    QUEEN(place = 12, points = 10),
    KING(place = 13, points = 10),
    ACE(place = 14, points = 11),
    ;

    val isFace: Boolean get() = this == JACK || this == QUEEN || this == KING

    // After an ace comes a two.
    val next: RankDomain get() = entries[(ordinal + 1) % entries.size]
}
