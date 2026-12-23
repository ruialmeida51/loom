package com.eyther.lumbridge.features.notes.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class HouseNoteResponse(
    @SerialName("id") val id: String,
    @SerialName("kind") val kind: String,
    @SerialName("title") val title: String,
    @SerialName("body") val body: String,
    @SerialName("value") val value: String,
    @SerialName("version") val version: Long,
    @SerialName("created_at") val createdAt: String,
)
