package com.eyther.lumbridge.features.expenses.presentation.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDate

/** What an account spent in the month of [month], and how much of it was the reader's. */
@Immutable
data class MonthSpendingUi(val month: LocalDate, val total: String, val ownShare: String)
