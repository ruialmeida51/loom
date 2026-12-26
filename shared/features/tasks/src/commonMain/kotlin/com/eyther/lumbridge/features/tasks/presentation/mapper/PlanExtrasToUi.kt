package com.eyther.lumbridge.features.tasks.presentation.mapper

import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.presentation.model.PlanDayUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/** The planned dinners, by the name their meal has now. */
internal fun DinnerBookDomain.toPlanItems(
    members: List<MemberDomain>,
    userId: String,
    today: LocalDate,
): List<PlanItemUi.Dinner> =
    days.map { planned ->
        PlanItemUi.Dinner(
            planned = planned.copy(title = nameOf(day = planned)),
            cook = members.firstOrNull { it.id == planned.cookId },
            isMine = planned.cookId == userId,
            day = planned.day.toPlanDay(today = today),
        )
    }

/** Every day this bill is due up to [until]. */
internal fun RecurringExpenseDomain.toPlanItems(
    until: LocalDate,
    today: LocalDate,
    currency: String,
): List<PlanItemUi.Bill> {
    val amount = MoneyDomain(minorUnits = amountMinor, currency = currency).formattedMagnitude()
    return dueDates(until = until).map { date ->
        PlanItemUi.Bill(
            billId = id,
            title = title,
            amount = amount,
            day = date.toPlanDay(today = today),
        )
    }
}

private fun LocalDate.toPlanDay(today: LocalDate): PlanDayUi =
    PlanDayUi(date = this, daysFromToday = today.daysUntil(this))
