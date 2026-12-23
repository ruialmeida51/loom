package com.eyther.lumbridge.games.tidyup.data.local.model

import kotlinx.serialization.Serializable

/** Filled again from [seed], so only what changed since is kept. */
@Serializable
internal data class SavedCupboard(
    val number: Int,
    val seed: Int,
    val shelves: List<List<SavedThing>>,
    val foundOnShelf: Int? = null,
    val foundTaken: Boolean = false,
    val moves: Int = 0,
    val chain: Int = 0,
    val points: Int = 0,
)
