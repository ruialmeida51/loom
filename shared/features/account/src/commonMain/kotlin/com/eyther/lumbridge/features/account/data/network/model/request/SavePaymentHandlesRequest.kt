package com.eyther.lumbridge.features.account.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SavePaymentHandlesRequest(
    @SerialName("user_id") val userId: String,
    @SerialName("options") val options: List<PaymentOptionRequest>,
)
