package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedShop(
    val charms: List<String>,
    val treats: List<String>,
    val lessons: List<String>,
    val looks: Int,
)
