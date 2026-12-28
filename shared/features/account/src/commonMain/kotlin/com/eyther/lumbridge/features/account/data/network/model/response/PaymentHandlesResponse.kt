package com.eyther.lumbridge.features.account.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PaymentHandlesResponse(
    @SerialName("user_id") val userId: String,
    @SerialName("options") val options: List<PaymentOptionResponse> = emptyList(),
)
