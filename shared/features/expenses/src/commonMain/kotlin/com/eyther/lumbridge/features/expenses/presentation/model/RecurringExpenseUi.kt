package com.eyther.lumbridge.features.expenses.presentation.model

import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import kotlinx.datetime.LocalDate

/** Rebuilt from schedule and membership facts so a role update also updates available actions. */
data class RecurringExpenseUi(
    val bill: RecurringExpenseDomain,
    val userId: String,
    val role: String?,
    val payerName: String?,
    val currency: String,
) {

    val isPayerCurrentUser: Boolean = bill.paidBy == userId

    // A cancelled bill can no longer change, but its page still deletes it.
    val canOpen: Boolean = bill.canDelete(userId = userId, isOwner = role == "owner")
    val amount: String = MoneyDomain(minorUnits = bill.amountMinor, currency = currency).formatted()
    val isPaused: Boolean = !bill.active && !bill.cancelled
    val nextOn: LocalDate = bill.nextOn
}
