package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedCharm(
    val charm: String,
    val grown: Int = 0,
    val finish: String? = null,
    val stickers: List<String> = emptyList(),
    val stairsLeft: Int = 0,
)
