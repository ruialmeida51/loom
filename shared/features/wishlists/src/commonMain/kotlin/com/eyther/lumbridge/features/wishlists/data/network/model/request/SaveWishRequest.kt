package com.eyther.lumbridge.features.wishlists.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SaveWishRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_id") val id: String,
    @SerialName("p_version") val version: Long,
    @SerialName("p_title") val title: String,
    @SerialName("p_detail") val detail: String,
    @SerialName("p_link") val link: String,
    @SerialName("p_price_minor") val priceMinor: Long?,
)
