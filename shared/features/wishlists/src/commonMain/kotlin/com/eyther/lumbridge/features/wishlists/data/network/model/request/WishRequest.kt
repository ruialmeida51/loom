package com.eyther.lumbridge.features.wishlists.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WishRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_id") val id: String,
)
