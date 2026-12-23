package com.eyther.lumbridge.features.wishlists.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WishResponse(
    @SerialName("id") val id: String,
    @SerialName("owner_id") val ownerId: String,
    @SerialName("title") val title: String,
    @SerialName("detail") val detail: String,
    @SerialName("link") val link: String,
    @SerialName("price_minor") val priceMinor: Long? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("received") val received: Boolean,
    @SerialName("version") val version: Long,
    @SerialName("removed") val removed: Boolean,
    @SerialName("revealed") val revealed: Boolean,
    @SerialName("can_reveal") val canReveal: Boolean? = null,
    @SerialName("claims") val claims: List<WishClaimResponse>? = null,
)
