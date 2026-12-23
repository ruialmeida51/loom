package com.eyther.lumbridge.games.nestguard.data.local.model

import kotlinx.serialization.Serializable

/** Names instead of numbers, and a default for each field, so an older save still opens. */
@Serializable
internal data class SavedNest(
    val buttons: Double = 0.0,
    val heroes: Map<String, SavedHero> = emptyMap(),
    val team: List<String> = emptyList(),
    val found: List<String> = emptyList(),
    val room: String? = null,
    val wave: Int = 1,
    val helpers: List<String> = emptyList(),
    val offer: List<String> = emptyList(),
    val fixes: List<String> = emptyList(),
    val choosingFix: Boolean = false,
    val finished: Boolean = false,
    val springCleans: Int = 0,
    val twist: String? = null,
    val scene: String? = null,
    val spots: Map<String, Map<String, List<Int>>> = emptyMap(),
    val climb: SavedClimb? = null,
    val earnedUntil: Long = 0,
)
