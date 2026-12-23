package com.eyther.lumbridge.features.expenses.domain.model

fun Long.toMoney(currency: String): MoneyDomain =
    MoneyDomain(minorUnits = this, currency = currency)

/** What an amount field starts with: empty when there is no amount yet. */
fun Long?.toAmountInput(currency: String): String =
    if (this == null) "" else toMoney(currency = currency).inputText()
