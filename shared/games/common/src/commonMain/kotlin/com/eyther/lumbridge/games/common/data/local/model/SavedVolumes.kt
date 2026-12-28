package com.eyther.lumbridge.games.common.data.local.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SavedVolumes(
    @SerialName("on") val on: Boolean,
    @SerialName("music") val music: Float,
    @SerialName("effects") val effects: Float,
)
