package com.eyther.lumbridge.games.shedwar.data.local.model

import kotlinx.serialization.Serializable

/** Feuds and ages are kept by name, so a new one can be put anywhere in the list. */
@Serializable
internal data class SavedSheds(
    val wins: Map<String, Int> = emptyMap(),
    val quickest: Map<String, Int> = emptyMap(),
    val bestStreet: Int = 0,
    val street: SavedStreet? = null,
)
