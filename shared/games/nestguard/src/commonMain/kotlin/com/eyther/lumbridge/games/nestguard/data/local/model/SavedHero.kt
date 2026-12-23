package com.eyther.lumbridge.games.nestguard.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedHero(
    val level: Int = 1,
    val tricks: List<String> = emptyList(),
    val gear: List<String> = emptyList(),
)
