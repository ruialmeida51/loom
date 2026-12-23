package com.eyther.lumbridge.features.home.presentation.mapper

import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.home.presentation.model.HouseBirthdayUi
import com.eyther.lumbridge.features.home.presentation.model.HouseDinnerUi
import com.eyther.lumbridge.features.home.presentation.model.HouseSavingsUi
import com.eyther.lumbridge.features.home.presentation.model.HouseTilesUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

private const val BIRTHDAY_NOTICE_DAYS = 60
private const val PERCENT = 100

internal fun houseTilesUi(
    dinner: DinnerBookDomain?,
    goals: List<SavingsGoalDomain>?,
    wishlists: WishlistsDomain?,
    others: List<MemberDomain>,
    today: LocalDate,
): HouseTilesUi =
    HouseTilesUi(
        dinner = dinner?.toHouseUi(today = today),
        savings = goals?.firstOrNull { !it.reached }?.let { goal ->
            // Rounded down, so 100 is only ever said of a goal that is there.
            HouseSavingsUi(
                name = goal.name,
                percent = goal.progress?.let { (it * PERCENT).toInt() },
            )
        },
        birthday = wishlists?.birthdayUi(others = others, today = today),
    )

private fun DinnerBookDomain.toHouseUi(today: LocalDate): HouseDinnerUi {
    val planned = day(today) ?: return HouseDinnerUi(kind = null, meal = "")
    return HouseDinnerUi(kind = planned.kind, meal = nameOf(day = planned))
}

private fun WishlistsDomain.birthdayUi(
    others: List<MemberDomain>,
    today: LocalDate,
): HouseBirthdayUi? {
    val (id, day) = nextBirthday(userIds = others.map { it.id }, today = today) ?: return null
    val daysLeft = today.daysUntil(day)
    if (daysLeft > BIRTHDAY_NOTICE_DAYS) return null
    return HouseBirthdayUi(name = others.first { it.id == id }.name, daysLeft = daysLeft)
}
