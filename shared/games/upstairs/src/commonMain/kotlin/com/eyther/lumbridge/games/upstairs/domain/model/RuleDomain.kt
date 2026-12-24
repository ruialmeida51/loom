package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * How whoever guards a big stair upsets the plan.
 *
 * @param last only at the end of a whole house, and worse.
 */
enum class RuleDomain(val last: Boolean = false) {
    SUIT_IGNORED,
    FIRST_HAND_HALVED,
    FACES_HIDDEN,
    NO_KIND_TWICE,
    ONE_KIND_ONLY,
    FIVE_CARDS_ONLY,
    NO_SWAPS,
    TWO_HANDS,
    SMALLER_HAND,
    TOLL,
    HALF_VALUE,
    CARDS_TAKEN,
    SMALL_CARDS_ASLEEP,
    KINDS_FORGOTTEN,
    MORE_POINTS,
    CHARM_NAPS,
    SUIT_CHANGES(last = true),
    CHARMS_NAP(last = true),
    DOUBLE_POINTS(last = true),
}
