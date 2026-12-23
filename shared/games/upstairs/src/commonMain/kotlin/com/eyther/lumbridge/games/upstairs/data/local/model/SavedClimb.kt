package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedClimb(
    val hero: String,
    val seed: Int,
    val life: Int,
    val mostLife: Int,
    val deck: List<SavedCard>,
    val rooms: List<List<String>>,
    val path: List<Int> = emptyList(),
    val keepsakes: List<String> = emptyList(),
    val buttons: Int = 0,
    val floor: Int = 0,
    val stairs: Int = 0,
    val creaks: Int = 0,
    val day: String? = null,
    val endless: Boolean = false,
    val photographUsed: Boolean = false,
)
