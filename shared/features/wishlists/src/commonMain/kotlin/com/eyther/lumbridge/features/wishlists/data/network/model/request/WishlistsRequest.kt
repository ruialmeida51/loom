package com.eyther.lumbridge.features.wishlists.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WishlistsRequest(
    @SerialName("p_household_id") val householdId: String,
)
