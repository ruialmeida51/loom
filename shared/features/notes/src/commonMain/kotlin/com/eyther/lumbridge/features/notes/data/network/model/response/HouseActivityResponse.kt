package com.eyther.lumbridge.features.notes.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class HouseActivityResponse(
    @SerialName("kind") val kind: String,
    @SerialName("actor_id") val actorId: String,
    @SerialName("target_id") val targetId: String? = null,
    @SerialName("subject") val subject: String,
    @SerialName("amount_minor") val amountMinor: Long? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("count") val count: Int,
    @SerialName("happened_at") val happenedAt: String,
)
