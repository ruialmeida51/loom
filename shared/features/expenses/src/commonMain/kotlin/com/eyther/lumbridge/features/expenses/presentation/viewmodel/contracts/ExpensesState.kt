package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi

/**
 * @param section The list under the balance. It stays open when another account is chosen.
 * @param showAccounts Whether every account is open to choose from or manage.
 */
data class ExpensesState(
    val section: MoneySectionUi = MoneySectionUi.EXPENSES,
    val showAccounts: Boolean = false,
)
