package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.presentation.model.RecurringExpenseUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * @param account The account Money shows, whose [bills] these are.
 * @param isOpen Whether Money lists its bills now. A list nobody sees reports nothing.
 * @param loadFailed Whether the last load failed, also once its [loadError] is dismissed. The list
 *   then offers to try again, instead of looking as if it still loads.
 */
data class RecurringExpensesState(
    val userId: String = "",
    val account: ExpenseAccountDomain? = null,
    val isOpen: Boolean = false,
    val bills: List<RecurringExpenseDomain> = emptyList(),
    val payerNames: Map<String, String> = emptyMap(),
    val role: String? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadFailed: Boolean = false,
    val error: TextResource? = null,
    val loadError: TextResource? = null,
) {

    // Where a new bill goes: the account shown, when this person can add to it.
    val newBillAccountId: String? = if (account?.canAddExpense(userId = userId) == true) {
        account.id
    } else {
        null
    }

    private val showsNothing: Boolean = !loading && bills.isEmpty()
    val showsEmpty: Boolean = showsNothing && !loadFailed
    val showsLoadFailed: Boolean = showsNothing && loadFailed && loadError == null
    val showsRefresh: Boolean = isOpen && refreshing
    val currency: String = account?.currency ?: "EUR"
    private val anyError: TextResource? = error ?: loadError
    val displayError: TextResource? = if (isOpen) anyError else null

    // What the bills still running add up to; paused ones cost nothing until they resume. Every
    // bill is monthly and in the account's own currency, so they can be added as they are.
    private val running: List<RecurringExpenseDomain> = bills.filter { it.active }
    val monthlyTotal: String? = if (running.isEmpty()) {
        null
    } else {
        money(running.sumOf { it.amountMinor })
    }
    val ownShare: String = money(running.sumOf { it.shares[userId] ?: 0L })

    val rows: ImmutableList<RecurringExpenseUi> = bills
        .map { bill ->
            RecurringExpenseUi(
                bill = bill,
                userId = userId,
                role = role,
                payerName = payerNames[bill.paidBy],
                currency = currency,
            )
        }
        .toImmutableList()
    val hasPausedBills: Boolean = rows.any { it.isPaused }

    private fun money(minorUnits: Long): String =
        MoneyDomain(minorUnits = minorUnits, currency = currency).formatted()
}
