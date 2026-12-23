package com.eyther.lumbridge.games.tidyup.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedThing(
    val id: Int,
    val flipped: Boolean = false,
    val tilt: Float = 0f,
)
