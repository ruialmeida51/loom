package com.eyther.lumbridge.games.duststorm.data.local.model

import kotlinx.serialization.Serializable

/** How a person's nights are kept on the phone. Names stay as they are, for older saves. */
@Serializable
data class SavedStorm(
    val buttons: Int = 60,
    val upgrades: Map<String, Int> = emptyMap(),
    val longest: Float = 0f,
    val lasted: Map<String, Float> = emptyMap(),
    val level: Int = 1,
    val cleared: Int = 0,
    val boxes: Int = 0,
    val chests: Int = 0,
    val beaten: List<String> = emptyList(),
    // Null in a save from before it was kept.
    val dawned: List<String>? = null,
    val evolved: List<String> = emptyList(),
    val hero: String? = null,
    val room: String? = null,
    val wild: Boolean = false,
    val bright: Boolean = false,
    val walksAlone: Boolean = false,
    val night: SavedNight? = null,
)
