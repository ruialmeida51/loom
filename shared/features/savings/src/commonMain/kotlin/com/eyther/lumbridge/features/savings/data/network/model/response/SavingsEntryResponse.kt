package com.eyther.lumbridge.features.savings.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SavingsEntryResponse(
    @SerialName("id") val id: String,
    @SerialName("goal_id") val goalId: String,
    @SerialName("member_id") val memberId: String,
    @SerialName("amount_minor") val amountMinor: Long,
    @SerialName("note") val note: String,
    @SerialName("happened_on") val happenedOn: String,
    @SerialName("created_at") val createdAt: String,
)
