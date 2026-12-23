package com.eyther.lumbridge.features.expenses.presentation.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate

/** The records added to an account on one [day], which is not always the day they happened. */
@Immutable
data class HistoryDayUi(val day: LocalDate, val items: ImmutableList<ExpenseHistoryItemUi>)
