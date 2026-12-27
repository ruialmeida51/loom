package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedCard(
    val id: Int,
    val rank: String,
    val suit: String,
    val trim: String? = null,
    val finish: String? = null,
    val wax: String? = null,
    val learned: Int = 0,
)
