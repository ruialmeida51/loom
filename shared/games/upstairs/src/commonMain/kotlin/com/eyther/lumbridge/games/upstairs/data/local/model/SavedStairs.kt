package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedStairs(
    val hero: String? = null,
    val unlocked: List<String> = emptyList(),
    val best: Int = 0,
    val beaten: Int = 0,
    val bosses: Int = 0,
    val highestMultiplier: Int = 1,
    val hardestHit: Int = 0,
    val keepsakesFound: Int = 0,
    val highestFloor: Int = 1,
    val wins: Int = 0,
    val creaks: Int = 0,
    val dailyDay: String? = null,
    val dailyStairs: Int = 0,
    val climb: SavedClimb? = null,
)
