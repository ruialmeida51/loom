package com.eyther.lumbridge.features.dinner.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class IngredientResponse(
    @SerialName("name") val name: String,
    @SerialName("amount") val amount: String = "",
)
