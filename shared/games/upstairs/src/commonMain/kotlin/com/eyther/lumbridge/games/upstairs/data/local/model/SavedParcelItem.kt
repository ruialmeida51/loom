package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

/** Exactly one of these is there. */
@Serializable
internal data class SavedParcelItem(
    val card: SavedCard? = null,
    val treat: String? = null,
    val lesson: String? = null,
    val charm: SavedOffer? = null,
)
