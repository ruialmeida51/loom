package com.eyther.lumbridge.features.admin.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class JobRunResponse(
    @SerialName("finished_at") val finishedAt: String,
    @SerialName("succeeded") val succeeded: Boolean,
)
