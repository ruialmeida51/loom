package com.eyther.lumbridge.games.tidyup.domain

/** Every number that sets how hard Tidy Up is. `TidyBalanceTest` tidies with them. */
internal object TidyTuning {
    // Cupboards get another shelf, more things and more of them on the wrong shelf.
    const val FIRST_SHELVES = 3
    const val SHELVES = 4
    const val FOURTH_SHELF_FROM = 3
    const val FEWEST_THINGS = 4
    const val CUPBOARDS_PER_THING = 3
    const val CUPBOARDS_PER_STRAY = 2
    const val MOST_STRAYS = 5
    const val MOST_ON_A_SHELF = 11
    const val FEWEST_LEFT_ON_A_SHELF = 3

    // How crooked a picture hangs, in degrees.
    const val CROOKED_CHANCE = 0.75f
    const val LEAST_CROOKED = 7f
    const val MOST_CROOKED = 18f

    const val POINTS = 5
    const val MOST_CHAIN = 12
    const val SHELF_POINTS = 50
    const val BRAM_DOES = 3

    const val WALL_OPENS_AFTER = 3
    const val WALL_STARTS_AT = 4
}
