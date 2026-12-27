package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

/** It goes back to a [below], or to the [shop], or else to the stair ahead. */
@Serializable
internal data class SavedOpenParcel(
    val parcel: SavedParcel,
    val items: List<SavedParcelItem>,
    val left: Int,
    val shop: SavedShop? = null,
    val below: SavedOpenParcel? = null,
)
