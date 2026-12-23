package com.eyther.lumbridge.features.dinner.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SaveMealRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_id") val id: String,
    @SerialName("p_version") val version: Long,
    @SerialName("p_starter_key") val starterKey: String?,
    @SerialName("p_name") val name: String,
    @SerialName("p_minutes") val minutes: Int?,
    @SerialName("p_serves") val serves: Int,
    @SerialName("p_ingredients") val ingredients: List<IngredientRequest>,
    @SerialName("p_notes") val notes: String,
    @SerialName("p_loved_by") val lovedBy: List<String>,
)
