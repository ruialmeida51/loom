package com.eyther.lumbridge.features.dinner.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class IngredientRequest(
    @SerialName("name") val name: String,
    @SerialName("amount") val amount: String,
)
