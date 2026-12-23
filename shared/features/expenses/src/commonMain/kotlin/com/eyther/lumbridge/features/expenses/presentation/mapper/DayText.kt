package com.eyther.lumbridge.features.expenses.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.history_today
import com.eyther.lumbridge.features.expenses.generated.resources.history_yesterday
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.stringResource

/** A day as people say it: Today, Yesterday, or its date. */
@Composable
internal fun dayText(day: LocalDate, today: LocalDate?): String =
    when {
        today == null -> calendarDateText(day)
        day == today -> stringResource(Res.string.history_today)
        day.daysUntil(today) == 1 -> stringResource(Res.string.history_yesterday)
        else -> calendarDateText(day)
    }
