package com.eyther.lumbridge.features.admin.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class NotificationHealthResponse(
    @SerialName("sent") val sent: Long,
    @SerialName("failed") val failed: Long,
    @SerialName("late") val late: Long,
)
