package com.eyther.lumbridge.features.wishlists.domain.model

/**
 * @param visible Whether the signed-in person may see this person's list.
 * @param reminder When to be told about other people's birthdays. Everyone only gets their own.
 * @param hiddenFrom Who can't see this person's list. Everyone only gets their own.
 */
data class WishlistProfileDomain(
    val userId: String,
    val birthday: BirthdayDomain? = null,
    val visible: Boolean = true,
    val reminder: BirthdayReminderDomain = BirthdayReminderDomain.BOTH,
    val hiddenFrom: Set<String> = emptySet(),
)
