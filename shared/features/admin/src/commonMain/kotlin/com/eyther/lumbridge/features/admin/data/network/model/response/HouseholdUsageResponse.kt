package com.eyther.lumbridge.features.admin.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class HouseholdUsageResponse(
    @SerialName("shopping") val shopping: Long,
    @SerialName("money") val money: Long,
    @SerialName("tasks") val tasks: Long,
    @SerialName("news") val news: Long,
)
