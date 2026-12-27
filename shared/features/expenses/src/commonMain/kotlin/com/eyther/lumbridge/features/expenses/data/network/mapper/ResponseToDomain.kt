package com.eyther.lumbridge.features.expenses.data.network.mapper

import com.eyther.lumbridge.features.expenses.data.network.model.response.ExpenseResponse
import com.eyther.lumbridge.features.expenses.data.network.model.response.RecurringExpenseResponse
import com.eyther.lumbridge.features.expenses.data.network.model.response.SettlementResponse
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.OriginalAmountDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import kotlinx.datetime.LocalDate

internal fun ExpenseResponse.toDomain(): ExpenseDomain =
    ExpenseDomain(
        id = id,
        accountId = accountId,
        title = title,
        amountMinor = amountMinor,
        paidBy = paidBy,
        category = ExpenseCategoryDomain.fromKey(category),
        occurredOn = LocalDate.parse(occurredOn),
        shares = shares,
        recurring = recurring,
        version = version,
        createdBy = createdBy,
        splitMethod = splitMethod.toSplitMethod(),
        splitValues = splitValues,
        createdAt = createdAt,
        hasReceipt = hasReceipt,
        original = originalAmount(),
        billId = billId,
        repeats = repeats,
        managesBill = managesBill,
    )

// Without a rate that can be read, the account's own amount is all there is to go by.
private fun ExpenseResponse.originalAmount(): OriginalAmountDomain? {
    if (originalCurrency == null || originalAmountMinor == null || exchangeRate == null) return null
    val rate = OriginalAmountDomain.normalizeRate(exchangeRate.content) ?: return null
    return OriginalAmountDomain(
        currency = originalCurrency,
        amountMinor = originalAmountMinor,
        rate = rate,
    )
}

internal fun SettlementResponse.toDomain(): SettlementDomain =
    SettlementDomain(
        id = id,
        accountId = accountId,
        from = from,
        to = to,
        amountMinor = amountMinor,
        occurredOn = LocalDate.parse(occurredOn),
        createdBy = createdBy,
        version = version,
        createdAt = createdAt,
    )

internal fun RecurringExpenseResponse.toDomain(): RecurringExpenseDomain =
    RecurringExpenseDomain(
        id = id,
        accountId = accountId,
        title = title,
        amountMinor = amountMinor,
        paidBy = paidBy,
        category = ExpenseCategoryDomain.fromKey(category),
        nextOn = LocalDate.parse(nextOn),
        anchorDay = anchorDay,
        active = active,
        cancelled = cancelledAt != null,
        createdBy = createdBy,
        version = version,
        shares = shares,
        splitMethod = splitMethod.toSplitMethod(),
        splitValues = splitValues,
    )
