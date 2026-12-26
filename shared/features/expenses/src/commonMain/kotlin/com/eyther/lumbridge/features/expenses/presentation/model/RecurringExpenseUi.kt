package com.eyther.lumbridge.features.expenses.presentation.model

import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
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
    val canManage: Boolean = bill.canManage(userId = userId, isOwner = role == "owner")
    val canDelete: Boolean = bill.canDelete(userId = userId, isOwner = role == "owner")
    val amount: String = MoneyDomain(minorUnits = bill.amountMinor, currency = currency).formatted()
    val toggleAction: RecurringExpenseActionDomain = if (bill.active) {
        RecurringExpenseActionDomain.PAUSE
    } else {
        RecurringExpenseActionDomain.RESUME
    }
    val isPaused: Boolean = !bill.active && !bill.cancelled
    val nextOn: LocalDate = bill.nextOn
}
