package com.eyther.lumbridge.features.expenses.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One person's share of a month, from the `account_month_spending` view. */
@Serializable
internal data class AccountMonthSpendingResponse(
    @SerialName("user_id") val userId: String,
    @SerialName("share_minor") val shareMinor: Long,
)
