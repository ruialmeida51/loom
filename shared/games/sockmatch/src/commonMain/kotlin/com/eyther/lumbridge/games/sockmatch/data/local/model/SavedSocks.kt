package com.eyther.lumbridge.games.sockmatch.data.local.model

import kotlinx.serialization.Serializable

/** Names instead of numbers, and a default for each field, so an older save still opens. */
@Serializable
internal data class SavedSocks(
    val nextWash: Int = 1,
    val buttons: Int = 0,
    val mostFolds: Int = 0,
    val drawer: Map<String, Int> = emptyMap(),
    val things: List<String> = emptyList(),
    val rares: List<String> = emptyList(),
    val wash: SavedWash? = null,
    val endlessWash: SavedWash? = null,
)
