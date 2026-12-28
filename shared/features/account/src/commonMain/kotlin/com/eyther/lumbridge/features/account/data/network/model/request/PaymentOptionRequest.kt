package com.eyther.lumbridge.features.account.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PaymentOptionRequest(
    @SerialName("id") val id: String,
    @SerialName("kind") val kind: String,
    @SerialName("value") val value: String,
    @SerialName("name") val name: String?,
)
