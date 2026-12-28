package com.eyther.lumbridge.games.catrunner.data.local.model

import kotlinx.serialization.Serializable

/** Names instead of numbers, and a default for each field, so an older save still opens. */
@Serializable
internal data class SavedCat(
    val fish: Int = 0,
    val open: Int = 1,
    val level: Int = 1,
    val bests: Map<Int, SavedLevelBest> = emptyMap(),
    val disguises: List<String> = emptyList(),
    val worn: String? = null,
    val upgrades: Map<String, Int> = emptyMap(),
    val runners: List<String> = emptyList(),
    val runner: String? = null,
)
