package com.eyther.lumbridge.features.savings.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SavingsScheduleResponse(
    @SerialName("goal_id") val goalId: String,
    @SerialName("member_id") val memberId: String,
    @SerialName("amount_minor") val amountMinor: Long,
    @SerialName("next_on") val nextOn: String,
)
