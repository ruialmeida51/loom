package com.eyther.lumbridge.games.duststorm.data.local.model

import kotlinx.serialization.Serializable

@Serializable
data class SavedNight(
    val hero: String,
    val life: Float,
    val room: String? = null,
    val wild: Boolean = false,
    val seconds: Float,
    val level: Int,
    val crumbs: Float,
    val weapons: List<SavedArm>,
    val items: Map<String, Int> = emptyMap(),
    val ideas: List<String> = emptyList(),
    val cleared: Int = 0,
    val boxes: Int = 0,
    val buttons: Int = 0,
    val swaps: Int = 0,
    val refusals: Int = 0,
    val refusedWeapons: List<String> = emptyList(),
    val refusedItems: List<String> = emptyList(),
    val again: Int = 0,
    val polish: Int = 0,
    val owed: Int = 0,
    val thought: Int = 0,
    val chests: Int = 0,
    val bosses: Int = 0,
    val taken: List<String> = emptyList(),
    val beaten: List<String> = emptyList(),
    val evolved: List<String> = emptyList(),
    val endless: Boolean = false,
)
