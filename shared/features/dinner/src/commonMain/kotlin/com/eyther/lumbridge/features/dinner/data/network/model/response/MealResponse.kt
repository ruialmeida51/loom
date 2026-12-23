package com.eyther.lumbridge.features.dinner.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MealResponse(
    @SerialName("id") val id: String,
    @SerialName("starter_key") val starterKey: String? = null,
    @SerialName("name") val name: String,
    @SerialName("minutes") val minutes: Int? = null,
    @SerialName("serves") val serves: Int,
    @SerialName("ingredients") val ingredients: List<IngredientResponse>,
    @SerialName("notes") val notes: String,
    @SerialName("loved_by") val lovedBy: List<String>,
    @SerialName("version") val version: Long,
)
