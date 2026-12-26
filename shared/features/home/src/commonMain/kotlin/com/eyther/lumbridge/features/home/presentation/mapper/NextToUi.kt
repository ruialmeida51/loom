package com.eyther.lumbridge.features.home.presentation.mapper

import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.home.presentation.model.HomeNextRowUi
import com.eyther.lumbridge.features.home.presentation.model.HomeNextUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

private const val TODAY_ROWS = 4
private const val COMING_UP_ROWS = 3

// A bill is news in its last week; before that it only pushes the chores down.
private const val BILL_NOTICE_DAYS = 7

/**
 * Splits what is due today, late things first, from what comes after. [tasks] arrive soonest first;
 * on a shared day they come before dinner and the bill. On a busy day the chores give way: the page
 * counts them all, while dinner and a due bill are said nowhere else.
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
): HomeNextUi {
    val chores = tasks.mapNotNull { task ->
        val row = task.toHomeUi(today = today, timeZone = timeZone, members = members)
        row.date?.let { date ->
            HomeNextRowUi.Chore(
                task = row,
                mine = task.assigneeId == userId,
                takesTurns = task.takesTurns,
                daysFromToday = date.daysFromToday,
            )
        }
    }
    val bills = listOfNotNull(bill?.toNextRowUi(today = today, currency = currency))
        .filter { it.daysFromToday <= BILL_NOTICE_DAYS }

    val tonight = listOfNotNull(
        dinner?.tonightUi(today = LocalDate.parse(today), members = members, userId = userId),
    )

    val (choresToday, choresLater) = chores.partition { it.daysFromToday <= 0 }
    val (billsToday, billsLater) = bills.partition { it.daysFromToday <= 0 }
    val besideChores = tonight + billsToday

    return HomeNextUi(
        dueToday = (choresToday.take(TODAY_ROWS - besideChores.size) + besideChores)
            .toImmutableList(),
        comingUp = (choresLater + billsLater)
            .sortedBy { it.daysFromToday }
            .take(COMING_UP_ROWS)
            .toImmutableList(),
    )
}

private fun DinnerBookDomain.tonightUi(
    today: LocalDate,
    members: List<MemberDomain>,
    userId: String,
): HomeNextRowUi.Dinner? {
    val planned = day(today) ?: return null
    if (planned.kind != DinnerKindDomain.MEAL) return null
    return HomeNextRowUi.Dinner(
        title = nameOf(day = planned),
        cook = members.firstOrNull { it.id == planned.cookId },
        mine = planned.cookId == userId,
    )
}

private fun RecurringExpenseDomain.toNextRowUi(
    today: String,
    currency: String,
): HomeNextRowUi.Bill =
    HomeNextRowUi.Bill(
        title = title,
        amount = MoneyDomain(minorUnits = amountMinor, currency = currency).formattedMagnitude(),
        daysFromToday = LocalDate.parse(today).daysUntil(nextOn),
    )
