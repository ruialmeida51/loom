package com.eyther.lumbridge.games.common.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class GameScoreRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_game") val game: String,
    @SerialName("p_best") val best: Int,
)
