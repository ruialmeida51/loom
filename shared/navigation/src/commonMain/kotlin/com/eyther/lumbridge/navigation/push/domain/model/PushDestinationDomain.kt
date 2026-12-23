package com.eyther.lumbridge.navigation.push.domain.model

/** What a tapped notification leads to, in the household it came from. */
sealed interface PushDestinationDomain {
    val householdId: String

    /** @param accountId Null for the household's own account. */
    data class Money(
        override val householdId: String,
        val accountId: String?,
    ) : PushDestinationDomain

    data class Balances(
        override val householdId: String,
        val accountId: String?,
    ) : PushDestinationDomain

    data class Tasks(override val householdId: String) : PushDestinationDomain

    data class Savings(override val householdId: String) : PushDestinationDomain

    data class Wishlists(override val householdId: String) : PushDestinationDomain
}
