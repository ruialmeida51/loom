package com.eyther.lumbridge.features.expenses.data.network.mapper

import com.eyther.lumbridge.features.expenses.data.network.model.request.RecordSettlementRequest
import com.eyther.lumbridge.features.expenses.data.network.model.request.SaveExpenseAndSetRepeatRequest
import com.eyther.lumbridge.features.expenses.data.network.model.request.SaveExpenseRequest
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain

internal fun ExpenseDomain.toRequest(householdId: String): SaveExpenseRequest =
    SaveExpenseRequest(
        householdId = householdId,
        id = id,
        accountId = accountId.ifBlank { householdId },
        version = version,
        splitMethod = splitMethod.toWireValue(),
        splitValues = splitValues,
        title = title,
        amountMinor = amountMinor,
        paidBy = paidBy,
        category = category.key,
        occurredOn = occurredOn.toString(),
        shares = shares,
        recurring = recurring,
        originalCurrency = original?.currency,
        originalAmountMinor = original?.amountMinor,
        exchangeRate = original?.rate,
    )

internal fun ExpenseDomain.toRepeatRequest(
    householdId: String,
    repeats: Boolean,
): SaveExpenseAndSetRepeatRequest =
    SaveExpenseAndSetRepeatRequest(
        householdId = householdId,
        id = id,
        accountId = accountId.ifBlank { householdId },
        version = version,
        splitMethod = splitMethod.toWireValue(),
        splitValues = splitValues,
        title = title,
        amountMinor = amountMinor,
        paidBy = paidBy,
        category = category.key,
        occurredOn = occurredOn.toString(),
        shares = shares,
        repeats = repeats,
        originalCurrency = original?.currency,
        originalAmountMinor = original?.amountMinor,
        exchangeRate = original?.rate,
    )

internal fun SettlementDomain.toRequest(householdId: String): RecordSettlementRequest =
    RecordSettlementRequest(
        householdId = householdId,
        id = id,
        accountId = accountId.ifBlank { householdId },
        from = from,
        to = to,
        amountMinor = amountMinor,
        occurredOn = occurredOn.toString(),
    )
