package com.eyther.lumbridge.features.admin.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class FeedHealthResponse(
    @SerialName("total") val total: Long,
    @SerialName("failing") val failing: Long,
)
