package com.eyther.lumbridge.features.home.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.expenses.domain.model.HouseholdLedgerDomain
import com.eyther.lumbridge.features.home.presentation.mapper.houseTilesUi
import com.eyther.lumbridge.features.home.presentation.mapper.toHousePeople
import com.eyther.lumbridge.features.home.presentation.model.HousePersonUi
import com.eyther.lumbridge.features.home.presentation.model.HouseTilesUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import com.eyther.lumbridge.features.notes.presentation.mapper.toUi
import com.eyther.lumbridge.features.notes.presentation.model.HouseActivityUi
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

/**
 * @param balances Null until they load, or when they can't: the faces show without amounts.
 * @param dinner Null until it loads, like [goals] and [wishlists]: the tile then says what it is.
 */
data class HouseState(
    val userId: String,
    val currency: String,
    val timeZone: TimeZone,
    val today: LocalDate,
    val members: List<MemberDomain> = emptyList(),
    val balances: Map<String, Long>? = null,
    val dinner: DinnerBookDomain? = null,
    val goals: List<SavingsGoalDomain>? = null,
    val wishlists: WishlistsDomain? = null,
    val activity: List<HouseActivityDomain> = emptyList(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadError: TextResource? = null,
) {
    val people: ImmutableList<HousePersonUi> = members.toHousePeople(
        settlements = safeCall { HouseholdLedgerDomain.suggestions(balances.orEmpty()) }
            .getOrNull()
            .orEmpty(),
        userId = userId,
        currency = currency,
    )

    val tiles: HouseTilesUi = houseTilesUi(
        dinner = dinner,
        goals = goals,
        wishlists = wishlists,
        others = members.filter { it.active && it.id != userId },
        today = today,
    )
    val news: ImmutableList<HouseActivityUi> = activity
        .take(HOUSE_NEWS_ROWS)
        .map { it.toUi(members = members, userId = userId, timeZone = timeZone, today = today) }
        .toImmutableList()

    // Only owners can bring someone in.
    val canInvite: Boolean = members.any { it.id == userId && it.isOwner }
}

private const val HOUSE_NEWS_ROWS = 3
