package com.eyther.lumbridge.games.nestguard.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedClimb(
    val floor: Int = 1,
    val best: Int = 0,
    val climbing: Boolean = false,
    val helpers: List<String> = emptyList(),
)
