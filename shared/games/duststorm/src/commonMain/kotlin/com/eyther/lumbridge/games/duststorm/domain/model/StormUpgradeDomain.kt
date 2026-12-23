package com.eyther.lumbridge.games.duststorm.domain.model

/** Bought between nights, for every night after. [cost] is for the first, and grows. */
enum class StormUpgradeDomain(val most: Int, val cost: Int) {
    ARMS(most = 5, cost = 40),
    VEST(most = 5, cost = 35),
    FEET(most = 4, cost = 45),
    EYES(most = 5, cost = 50),
    REACH(most = 4, cost = 30),
    NOT_YET(most = 1, cost = 220),
    SWAPS(most = 3, cost = 60),
    HEAD_START(most = 3, cost = 120),
}
