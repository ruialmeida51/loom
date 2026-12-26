package com.eyther.lumbridge.features.expenses.presentation.mapper

import com.eyther.lumbridge.features.expenses.domain.model.LedgerRecordDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.presentation.model.ExpenseHistoryItemUi
import com.eyther.lumbridge.features.expenses.presentation.model.HistoryDayUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/** A ledger record as its row shows it to [userId]. */
internal fun LedgerRecordDomain.toHistoryItem(
    memberNames: Map<String, String>,
    userId: String,
    currency: String,
    timeZone: String,
): ExpenseHistoryItemUi =
    when (this) {
        is LedgerRecordDomain.Purchase ->
            ExpenseHistoryItemUi.Purchase(
                expense = expense,
                payerName = memberNames[expense.paidBy],
                isPayerCurrentUser = expense.paidBy == userId,
                enteredOn = enteredOn(timeZone = timeZone),
                amount = MoneyDomain(expense.amountMinor, currency).formatted(),
                standing = expense.standing(userId = userId).toUi(currency = currency),
                originalAmount = expense.original?.let { original ->
                    MoneyDomain(original.amountMinor, original.currency).formatted()
                },
            )
        is LedgerRecordDomain.Repayment ->
            ExpenseHistoryItemUi.Repayment(
                settlement = settlement,
                fromName = memberNames[settlement.from],
                toName = memberNames[settlement.to],
                enteredOn = enteredOn(timeZone = timeZone),
                isUserSender = settlement.from == userId,
                isUserRecipient = settlement.to == userId,
                amount = MoneyDomain(settlement.amountMinor, currency).formatted(),
            )
    }

/** The rows under the day each was added, in the order they come. */
internal fun List<ExpenseHistoryItemUi>.toHistoryDays(): ImmutableList<HistoryDayUi> =
    groupBy { it.enteredOn }
        .map { (day, items) -> HistoryDayUi(day = day, items = items.toImmutableList()) }
        .toImmutableList()
