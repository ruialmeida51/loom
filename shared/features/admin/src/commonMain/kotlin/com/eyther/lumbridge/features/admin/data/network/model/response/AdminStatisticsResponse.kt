package com.eyther.lumbridge.features.admin.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AdminStatisticsResponse(
    @SerialName("people") val people: Long,
    @SerialName("new_people") val newPeople: Long,
    @SerialName("active_people") val activePeople: Long,
    @SerialName("households") val households: Long,
    @SerialName("new_households") val newHouseholds: Long,
    @SerialName("household_members") val householdMembers: Long,
    @SerialName("weekly_households") val weeklyHouseholds: List<Long>,
    @SerialName("households_using") val householdsUsing: HouseholdUsageResponse,
)
