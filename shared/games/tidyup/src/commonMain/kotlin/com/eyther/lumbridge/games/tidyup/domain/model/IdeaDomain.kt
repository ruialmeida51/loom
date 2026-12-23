package com.eyther.lumbridge.games.tidyup.domain.model

/**
 * What tidy means on one shelf. Either direction counts for those that are an order.
 *
 * @param most how many things fit when this is the idea.
 */
enum class IdeaDomain(val most: Int) {
    COLOUR(most = 10),
    HEIGHT(most = 10),
    FULLNESS(most = 7),
    SIZE(most = 6),
    FACING(most = 6),
    STRAIGHT(most = 5),
    BURNT(most = 9),
    ;

    // Put right by a tap instead of by moving things about.
    val isTurned: Boolean get() = this == FACING || this == STRAIGHT
}
