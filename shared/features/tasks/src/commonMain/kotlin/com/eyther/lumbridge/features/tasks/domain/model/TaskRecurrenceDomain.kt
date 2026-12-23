package com.eyther.lumbridge.features.tasks.domain.model

import kotlinx.datetime.DatePeriod

enum class TaskRecurrenceDomain(val period: DatePeriod?) {
    NONE(null),
    DAILY(DatePeriod(days = 1)),
    WEEKLY(DatePeriod(days = 7)),
    MONTHLY(DatePeriod(months = 1)),
    YEARLY(DatePeriod(years = 1)),
    ;

    // Months differ in length, so these keep the day they were set for.
    val followsTheMonth: Boolean
        get() = this == MONTHLY || this == YEARLY
}
