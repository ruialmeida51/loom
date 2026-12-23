package com.eyther.lumbridge.features.dinner.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class StarterMealResponse(
    @SerialName("key") val key: String,
    @SerialName("name") val name: String,
    @SerialName("minutes") val minutes: Int,
    @SerialName("tags") val tags: List<String>,
    @SerialName("notes") val notes: String,
    @SerialName("ingredients") val ingredients: List<IngredientResponse>,
)
