package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.features.expenses.domain.model.MonthlyRecurrenceDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import kotlinx.datetime.LocalDate

/** As the server pauses and resumes a bill. Resumed, it carries on after [today]. */
internal fun RecurringExpenseDomain.repeating(
    on: Boolean,
    today: LocalDate,
): RecurringExpenseDomain {
    val next = MonthlyRecurrenceDomain.resumeOn(
        nextOn = nextOn,
        today = today,
        anchorDay = anchorDay,
    )
    return copy(active = on, version = version + 1, nextOn = if (on) next else nextOn)
}
