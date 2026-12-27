package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedOffer(
    val charm: String,
    val finish: String? = null,
    val stickers: List<String> = emptyList(),
)
