package com.eyther.lumbridge.games.shedwar.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedStreet(
    val number: Int,
    val age: String,
    val coins: Int = 0,
    val experience: Int = 0,
    val turrets: List<String> = emptyList(),
    val places: Int = 1,
    val lifePart: Float = 1f,
)
