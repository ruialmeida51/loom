package com.eyther.lumbridge.features.savings.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class StopSavingsScheduleRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_goal_id") val goalId: String,
)
