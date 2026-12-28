package com.eyther.lumbridge.games.sockmatch.domain

/** Every number that sets how hard Sock Match is. `SockBalanceTest` washes with them. */
internal object SockTuning {
    const val SET = 3

    // The line. It is full when every peg is taken, and then three socks go to the chair.
    const val PEGS = 7
    const val TO_THE_CHAIR = 3

    // Every third wash. There is no chair, so a full line ends it.
    const val LIMITED_EVERY = 3
    const val LIMITED_PEGS = 6
    const val LIMITED_KINDS = 10
    const val LIMITED_SETS = 28

    // A wash that ends has a few more kinds and sets every time.
    const val FIRST_KINDS = 5
    const val KINDS_PER_WASH = 0.625f
    const val FIRST_SETS = 14
    const val SETS_PER_WASH = 2
    const val MOST_SETS = 36

    // The endless pile starts big and is topped up before it runs out.
    const val ENDLESS_FIRST_KINDS = 6
    const val ENDLESS_KINDS_PER_LOAD = 0.7f
    const val ENDLESS_FIRST_SETS = 16
    const val ENDLESS_SETS = 9
    const val ENDLESS_REFILLS_BELOW = 26
    const val ENDLESS_OPENS_AFTER = 3

    // Surprises in a load.
    const val GOLD_CHANCE = 0.07f
    const val CAT_FROM_WASH = 4
    const val CAT_EVERY_LOADS = 3
    const val CAT_STAYS_FOLDS = 4

    // Tricks. A wash that shows a new one has more of it.
    const val TRICK_CHANCE = 0.09f
    const val NEW_TRICK_CHANCE = 0.18f
    const val MOST_TRICKS = 2
    const val ENDLESS_LOADS_PER_TRICK = 2
    const val ICE_FOLDS = 2
    const val SHY_EVERY = 2
    const val RARE_CHANCE = 0.7f

    // The score. The streak never drops, so it only ever gets better.
    const val POINTS = 10
    const val STREAK_PER_MULTIPLIER = 4
    const val HIGHEST_MULTIPLIER = 9
    const val NEAT_WITHIN_SOCKS = 3
    const val NEAT_STREAK = 2
    const val GOLD_TIMES = 5
    const val EMPTY_LINE_TIMES = 2
    const val GOLD_BUTTONS = 15
    const val MULTIPLIER_PER_BUTTON = 3

    const val FIRST_HELPERS = 1
    const val FOLDS_PER_HELPER = 5
    const val FOLDS_FOR_A_NAME = 5

    fun isLimited(wash: Int): Boolean = wash % LIMITED_EVERY == 0
}
