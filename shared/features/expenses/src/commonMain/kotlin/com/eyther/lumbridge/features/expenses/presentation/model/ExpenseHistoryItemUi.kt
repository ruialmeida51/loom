package com.eyther.lumbridge.features.expenses.presentation.model

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import kotlinx.datetime.LocalDate

@Stable
sealed interface ExpenseHistoryItemUi {
    val key: String

    // The day the record was entered, which groups the ledger.
    val enteredOn: LocalDate
    val calendarDate: LocalDate
    val amount: String

    /**
     * @param payerAvatarPath The payer's photo, beside their name in the row.
     * @param originalAmount What was paid in another currency, such as "£48.00"; null when paid in
     *   the account's.
     */
    @Stable
    data class Purchase(
        val expense: ExpenseDomain,
        val payerName: String?,
        override val enteredOn: LocalDate,
        val canManage: Boolean = false,
        override val amount: String,
        val payerAvatarPath: String? = null,
        val originalAmount: String? = null,
        val isPayerCurrentUser: Boolean = false,
    ) : ExpenseHistoryItemUi {
        override val key: String = "expense-${expense.id}"
        override val calendarDate: LocalDate = expense.occurredOn
    }

    @Stable
    data class Repayment(
        val settlement: SettlementDomain,
        val fromName: String?,
        val toName: String?,
        override val enteredOn: LocalDate,
        val canManage: Boolean = false,
        val isUserSender: Boolean = false,
        val isUserRecipient: Boolean = false,
        override val amount: String,
    ) : ExpenseHistoryItemUi {
        override val key: String = "settlement-${settlement.id}"
        override val calendarDate: LocalDate = settlement.occurredOn
    }
}
