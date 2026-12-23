package com.eyther.lumbridge.features.wishlists.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WishClaimResponse(
    @SerialName("user_id") val userId: String,
    @SerialName("amount_minor") val amountMinor: Long? = null,
    @SerialName("buyer") val buyer: Boolean,
    @SerialName("paid_back") val paidBack: Boolean,
)
