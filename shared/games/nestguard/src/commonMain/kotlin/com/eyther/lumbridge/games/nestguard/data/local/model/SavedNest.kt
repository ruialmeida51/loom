package com.eyther.lumbridge.games.nestguard.data.local.model

import kotlinx.serialization.Serializable

/**
 * Names instead of numbers, and a default for each field, so an older save still opens. The game
 * before this one used other names, so nothing of it is mistaken for something else.
 */
@Serializable
internal data class SavedNest(
    val levelStars: Map<String, Int> = emptyMap(),
    val upgrades: Map<String, Int> = emptyMap(),
    val told: List<String> = emptyList(),
    val met: List<String> = emptyList(),
    val bestWaves: Int = 0,
    val run: SavedRun? = null,
)
