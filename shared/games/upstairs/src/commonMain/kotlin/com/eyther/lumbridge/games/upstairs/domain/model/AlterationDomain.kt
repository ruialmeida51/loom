package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * Building work on the house. It lasts for the whole climb.
 *
 * @param after the one that has to be there first.
 */
enum class AlterationDomain(val after: AlterationDomain? = null) {
    LONGER_TABLE,
    LONGEST_TABLE(after = LONGER_TABLE),
    SALE_SIGN,
    CLEARANCE_SIGN(after = SALE_SIGN),
    REVOLVING_DOOR,
    MOTOR(after = REVOLVING_DOOR),
    VARNISH,
    MORE_VARNISH(after = VARNISH),
    DEEP_POCKETS,
    CHIMNEY_LETTERBOX(after = DEEP_POCKETS),
    HANDRAIL,
    SECOND_HANDRAIL(after = HANDRAIL),
    LAUNDRY_CHUTE,
    DUMB_WAITER(after = LAUNDRY_CHUTE),
    SAVINGS_JAR,
    WALL_SAFE(after = SAVINGS_JAR),
    BLANK_WALL,
    FALSE_WALL(after = BLANK_WALL),
    CARD_TABLE,
    BANQUET_TABLE(after = CARD_TABLE),
    BASEMENT,
    CELLAR(after = BASEMENT),
    COMPLAINTS_BOX,
    TENANTS_UNION(after = COMPLAINTS_BOX),
}
