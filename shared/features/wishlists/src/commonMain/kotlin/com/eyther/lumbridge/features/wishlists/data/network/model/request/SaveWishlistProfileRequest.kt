package com.eyther.lumbridge.features.wishlists.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SaveWishlistProfileRequest(
    @SerialName("p_household_id") val householdId: String,
    @SerialName("p_birthday_month") val birthdayMonth: Int?,
    @SerialName("p_birthday_day") val birthdayDay: Int?,
    @SerialName("p_reminder") val reminder: String,
    @SerialName("p_hidden_from") val hiddenFrom: List<String>,
)
