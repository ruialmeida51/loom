package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * What one run came to.
 *
 * @param escapes how often the fishmonger gave up.
 */
data class RunCountsDomain(
    val metres: Int = 0,
    val fish: Int = 0,
    val smashed: Int = 0,
    val closeShaves: Int = 0,
    val pigeons: Int = 0,
    val bestCombo: Int = 0,
    val escapes: Int = 0,
    val loot: Map<LootDomain, Int> = emptyMap(),
)
