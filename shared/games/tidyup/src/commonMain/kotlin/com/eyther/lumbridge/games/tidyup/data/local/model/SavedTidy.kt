package com.eyther.lumbridge.games.tidyup.data.local.model

import kotlinx.serialization.Serializable

/** Names instead of numbers, and a default for each field, so an older save still opens. */
@Serializable
internal data class SavedTidy(
    val nextCupboard: Int = 1,
    val thingsPutRight: Int = 0,
    val wallLength: Int = 0,
    val finds: List<String> = emptyList(),
    val cupboard: SavedCupboard? = null,
    val wallCupboard: SavedCupboard? = null,
)
