package com.eyther.lumbridge.features.savings.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SetSavingsScheduleRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_goal_id") val goalId: String,
    @SerialName("p_amount_minor") val amountMinor: Long?,
)
