package com.eyther.lumbridge.features.expenses.domain.model

/** What one expense means for one person, before any payment settles it. */
sealed interface ExpenseStandingDomain {
    /** They paid, and [amountMinor] of it was for other people. */
    data class Lent(val amountMinor: Long) : ExpenseStandingDomain

    /** Someone else paid, and [amountMinor] of it was for them. */
    data class Owes(val amountMinor: Long) : ExpenseStandingDomain

    /** They paid for themselves alone. */
    data object OnlyTheirs : ExpenseStandingDomain

    /** They neither paid nor took part. */
    data object NotInvolved : ExpenseStandingDomain
}
