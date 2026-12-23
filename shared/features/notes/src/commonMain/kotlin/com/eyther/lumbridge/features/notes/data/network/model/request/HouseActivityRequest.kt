package com.eyther.lumbridge.features.notes.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class HouseActivityRequest(
    @SerialName("p_household_id") val householdId: String,
)
