package com.eyther.lumbridge.features.wishlists.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WishlistProfileResponse(
    @SerialName("user_id") val userId: String,
    @SerialName("birthday_month") val birthdayMonth: Int? = null,
    @SerialName("birthday_day") val birthdayDay: Int? = null,
    @SerialName("visible") val visible: Boolean,
    @SerialName("reminder") val reminder: String? = null,
    @SerialName("hidden_from") val hiddenFrom: List<String>? = null,
)
