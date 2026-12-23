package com.eyther.lumbridge.features.savings.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SaveSavingsGoalRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_id") val id: String,
    @SerialName("p_version") val version: Long,
    @SerialName("p_name") val name: String,
    @SerialName("p_icon") val icon: String,
    @SerialName("p_target_minor") val targetMinor: Long?,
    @SerialName("p_target_month") val targetMonth: String?,
    @SerialName("p_remind_monthly") val remindMonthly: Boolean,
)
