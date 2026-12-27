package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedStairs(
    val hero: String? = null,
    val unlocked: List<String> = emptyList(),
    val highestStair: Int = 0,
    val bestHand: String = "0",
    val goals: Map<String, Int> = emptyMap(),
    val secrets: List<String> = emptyList(),
    val hints: List<String> = emptyList(),
    val todaysDate: String? = null,
    val todaysStairs: Int = 0,
    val trouble: String? = null,
    val tops: Map<String, String> = emptyMap(),
    val bySuit: Boolean = false,
    val quick: Boolean = false,
    val climbNow: SavedClimb? = null,
)
