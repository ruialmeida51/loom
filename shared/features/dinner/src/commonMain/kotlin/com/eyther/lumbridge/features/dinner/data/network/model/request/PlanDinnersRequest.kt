package com.eyther.lumbridge.features.dinner.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PlanDinnersRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_days") val days: List<DinnerDayRequest>,
)
