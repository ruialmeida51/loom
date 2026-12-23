package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain

/** @param things how many a chest holds. Null leaves it to luck. */
class StormLoot internal constructor(
    val loot: StormLootDomain,
    val x: Float,
    val y: Float,
    internal val things: Int? = null,
) {
    var age: Float = 0f
        internal set
}
