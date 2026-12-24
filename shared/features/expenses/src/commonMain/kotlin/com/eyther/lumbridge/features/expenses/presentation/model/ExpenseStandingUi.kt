package com.eyther.lumbridge.features.expenses.presentation.model

import androidx.compose.runtime.Immutable

/** What one expense means for the reader, with the amount ready to show. */
@Immutable
sealed interface ExpenseStandingUi {
    data class Lent(val amount: String) : ExpenseStandingUi

    data class Owes(val amount: String) : ExpenseStandingUi

    data object OnlyYours : ExpenseStandingUi

    data object NotInvolved : ExpenseStandingUi
}
