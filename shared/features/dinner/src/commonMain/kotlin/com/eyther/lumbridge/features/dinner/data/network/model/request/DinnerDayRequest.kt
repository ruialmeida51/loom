package com.eyther.lumbridge.features.dinner.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class DinnerDayRequest(
    @SerialName("day") val day: String,
    @SerialName("kind") val kind: String?,
    @SerialName("meal_id") val mealId: String?,
    @SerialName("starter_key") val starterKey: String?,
    @SerialName("title") val title: String,
    @SerialName("cook_id") val cookId: String?,
    @SerialName("only_if_empty") val onlyIfEmpty: Boolean,
)
