package com.eyther.lumbridge.features.savings.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AddSavingsEntryRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_goal_id") val goalId: String,
    @SerialName("p_id") val id: String,
    @SerialName("p_member_id") val memberId: String,
    @SerialName("p_amount_minor") val amountMinor: Long,
    @SerialName("p_note") val note: String,
    @SerialName("p_happened_on") val happenedOn: String,
    @SerialName("p_monthly") val monthly: Boolean,
)
