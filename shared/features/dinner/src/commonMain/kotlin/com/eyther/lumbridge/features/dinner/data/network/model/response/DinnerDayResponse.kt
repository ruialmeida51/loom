package com.eyther.lumbridge.features.dinner.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class DinnerDayResponse(
    @SerialName("day") val day: String,
    @SerialName("kind") val kind: String,
    @SerialName("meal_id") val mealId: String? = null,
    @SerialName("starter_key") val starterKey: String? = null,
    @SerialName("title") val title: String,
    @SerialName("cook_id") val cookId: String? = null,
)
