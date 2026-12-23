package com.eyther.lumbridge.features.notes.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SaveHouseNoteRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_id") val id: String,
    @SerialName("p_version") val version: Long,
    @SerialName("p_kind") val kind: String,
    @SerialName("p_title") val title: String,
    @SerialName("p_body") val body: String,
    @SerialName("p_value") val value: String,
)
