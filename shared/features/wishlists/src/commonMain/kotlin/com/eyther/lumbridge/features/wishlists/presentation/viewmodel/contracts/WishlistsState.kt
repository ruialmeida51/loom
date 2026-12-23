package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import kotlinx.datetime.LocalDate

/** @param birthdayInput The birthday being chosen, or null while its sheet is closed. */
data class WishlistsState(
    val page: WishlistsPageState,
    val birthdayInput: BirthdayDomain? = null,
) {
    val nextBirthday: Pair<MemberDomain, LocalDate>? = page.lists
        .nextBirthday(userIds = page.others.map { it.id }, today = page.today)
        ?.let { (id, day) -> page.others.first { it.id == id } to day }
}
