package com.eyther.lumbridge.features.expenses.domain.model

/**
 * What an account spent in one calendar month, by whose share it was (minor units, in the
 * account's currency).
 */
data class MonthSpendingDomain(val shares: Map<String, Long> = emptyMap()) {
    val totalMinor: Long = shares.values.sum()
}
