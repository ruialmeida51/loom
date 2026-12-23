package com.eyther.lumbridge.features.home.presentation.mapper

import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.home.presentation.model.HomeNextUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

private const val HOME_NEXT_ROWS = 4

// A bill is news in its last week; before that it only pushes the chores down.
private const val BILL_NOTICE_DAYS = 7

/**
 * The next few dated things at home, late ones first. [tasks] arrive soonest first; on a shared
 * day they come before dinner and the bill.
 */
internal fun homeNextUi(
    tasks: List<TaskDomain>,
    bill: RecurringExpenseDomain?,
    dinner: DinnerBookDomain?,
    today: String,
    timeZone: String,
    members: List<MemberDomain>,
    userId: String,
    currency: String,
): ImmutableList<HomeNextUi> {
    val chores = tasks.mapNotNull { task ->
        val row = task.toHomeUi(today = today, timeZone = timeZone, members = members)
        row.date?.let { date ->
            HomeNextUi.Chore(
                task = row,
                mine = task.assigneeId == userId,
                takesTurns = task.takesTurns,
                daysFromToday = date.daysFromToday,
            )
        }
    }
    val bills = listOfNotNull(bill?.toNextUi(today = today, currency = currency))
        .filter { it.daysFromToday <= BILL_NOTICE_DAYS }

    val tonight = listOfNotNull(
        dinner?.tonightUi(today = LocalDate.parse(today), members = members, userId = userId),
    )

    return (chores + tonight + bills)
        .sortedBy { it.daysFromToday }
        .take(HOME_NEXT_ROWS)
        .toImmutableList()
}

private fun DinnerBookDomain.tonightUi(
    today: LocalDate,
    members: List<MemberDomain>,
    userId: String,
): HomeNextUi.Dinner? {
    val planned = day(today) ?: return null
    if (planned.kind != DinnerKindDomain.MEAL) return null
    return HomeNextUi.Dinner(
        title = mealOn(day = planned)?.name ?: planned.title,
        cook = members.firstOrNull { it.id == planned.cookId },
        mine = planned.cookId == userId,
    )
}

private fun RecurringExpenseDomain.toNextUi(today: String, currency: String): HomeNextUi.Bill =
    HomeNextUi.Bill(
        title = title,
        amount = MoneyDomain(minorUnits = amountMinor, currency = currency).formattedMagnitude(),
        daysFromToday = LocalDate.parse(today).daysUntil(nextOn),
    )
