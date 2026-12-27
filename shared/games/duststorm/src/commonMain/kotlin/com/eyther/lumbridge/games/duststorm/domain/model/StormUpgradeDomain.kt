package com.eyther.lumbridge.games.duststorm.domain.model

/** Bought between nights, for every night after. [cost] is for the first, and grows. */
enum class StormUpgradeDomain(val most: Int, val cost: Int) {
    ARMS(most = 5, cost = 40),
    VEST(most = 5, cost = 35),
    SKIN(most = 3, cost = 90),
    FEET(most = 4, cost = 45),
    HASTE(most = 3, cost = 110),
    EYES(most = 5, cost = 50),
    REACH(most = 4, cost = 30),
    LUCK(most = 3, cost = 70),
    GREED(most = 5, cost = 60),
    NOT_YET(most = 1, cost = 220),
    SWAPS(most = 3, cost = 60),
    NEVER(most = 3, cost = 60),
    HEAD_START(most = 3, cost = 120),
    ONE_MORE(most = 1, cost = 900),
    DOOR(most = 3, cost = 80),
}
