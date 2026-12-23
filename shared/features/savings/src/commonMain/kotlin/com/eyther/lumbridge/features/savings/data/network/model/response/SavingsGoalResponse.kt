package com.eyther.lumbridge.features.savings.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SavingsGoalResponse(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("icon") val icon: String,
    @SerialName("target_minor") val targetMinor: Long? = null,
    @SerialName("target_month") val targetMonth: String? = null,
    @SerialName("remind_monthly") val remindMonthly: Boolean,
    @SerialName("created_at") val createdAt: String,
    @SerialName("version") val version: Long,
)
