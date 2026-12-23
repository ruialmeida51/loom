package com.eyther.lumbridge.games.common.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class GameScoreResponse(
    @SerialName("user_id") val userId: String,
    @SerialName("game") val game: String,
    @SerialName("best") val best: Int,
)
