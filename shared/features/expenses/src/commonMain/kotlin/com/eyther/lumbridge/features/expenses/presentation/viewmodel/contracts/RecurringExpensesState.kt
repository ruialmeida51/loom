package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.bill_delete_message
import com.eyther.lumbridge.features.expenses.generated.resources.bill_delete_title
import com.eyther.lumbridge.features.expenses.generated.resources.detail_delete
import com.eyther.lumbridge.features.expenses.generated.resources.ui_cancel
import com.eyther.lumbridge.features.expenses.presentation.model.RecurringExpenseUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

data class RecurringExpensesState(
    val userId: String = "",
    val deletion: RecurringExpenseDomain? = null,
    val account: ExpenseAccountDomain? = null,
    val rules: List<RecurringExpenseDomain> = emptyList(),
    val payerNames: Map<String, String> = emptyMap(),
    val role: String? = null,
    val busy: Boolean = false,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: TextResource? = null,
    val loadError: TextResource? = null,
) {

    // Where "New recurring bill" adds one: the account shown, when this person can add to it.
    val newBillAccountId: String? = if (account?.canAddExpense(userId = userId) == true) {
        account.id
    } else {
        null
    }

    val deletionConfirmation: DestructiveConfirmationUi? = deletion?.let {
        DestructiveConfirmationUi(
            title = TextResource.Resource(Res.string.bill_delete_title),
            message = TextResource.Resource(
                Res.string.bill_delete_message,
                args = listOf(it.title),
            ),
            confirmText = TextResource.Resource(Res.string.detail_delete),
            cancelText = TextResource.Resource(Res.string.ui_cancel),
        )
    }

    val showEmpty: Boolean = !loading && account != null && rules.isEmpty() && loadError == null
    val currency: String = account?.currency ?: "EUR"
    val displayError: TextResource? = error ?: loadError

    // What the bills still running add up to; paused ones cost nothing until they resume. Every
    // bill is monthly and in the account's own currency, so they can be added as they are.
    private val running: List<RecurringExpenseDomain> = rules.filter { it.active }
    val monthlyTotal: String? = if (running.isEmpty()) {
        null
    } else {
        money(running.sumOf { it.amountMinor })
    }
    val monthlyPart: String = money(running.sumOf { it.shares[userId] ?: 0L })

    val isOwner: Boolean = role == "owner"
    val rows: ImmutableList<RecurringExpenseUi> = rules
        .map { rule ->
            RecurringExpenseUi(
                rule = rule,
                userId = userId,
                role = role,
                payerName = payerNames[rule.paidBy],
                currency = currency,
            )
        }
        .toImmutableList()

    /**
     * The state to show for [accountId]. Right after a switch it still holds the bills of the
     * account before, which count as loading.
     */
    fun forAccount(accountId: String?): RecurringExpensesState =
        if (loading || account?.id == accountId) {
            this
        } else {
            copy(
                account = null,
                rules = emptyList(),
                loading = loadError == null,
            )
        }

    private fun money(minorUnits: Long): String =
        MoneyDomain(minorUnits = minorUnits, currency = currency).formatted()
}
