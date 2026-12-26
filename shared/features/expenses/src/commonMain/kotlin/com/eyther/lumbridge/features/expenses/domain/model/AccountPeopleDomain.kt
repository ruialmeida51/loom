package com.eyther.lumbridge.features.expenses.domain.model

import com.eyther.lumbridge.features.household.domain.model.MemberDomain

/**
 * An account and everyone its records can name.
 *
 * @param people Household members, those who left included, then the account's guests.
 */
data class AccountPeopleDomain(
    val account: ExpenseAccountDomain,
    val people: List<MemberDomain>,
) {
    /** Everyone whose name contains [text], ignoring case and accents. */
    fun idsNamed(text: String): Set<String> = people
        .filter { it.name.toSearchText().contains(text.toSearchText()) }
        .map { it.id }
        .toSet()
}
