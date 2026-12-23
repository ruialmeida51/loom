package com.eyther.lumbridge.features.expenses.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.bill_day
import com.eyther.lumbridge.features.expenses.generated.resources.bill_day_first
import com.eyther.lumbridge.features.expenses.generated.resources.bill_day_second
import com.eyther.lumbridge.features.expenses.generated.resources.bill_day_third
import org.jetbrains.compose.resources.stringResource

private const val DAYS_BEFORE_REPEAT = 10

/** The day a bill comes every month, such as "22nd of each month". */
@Composable
internal fun billDayText(day: Int): String =
    stringResource(
        when {
            // 11th, 12th and 13th, unlike 21st, 22nd and 23rd.
            day in 11..13 -> Res.string.bill_day
            day % DAYS_BEFORE_REPEAT == 1 -> Res.string.bill_day_first
            day % DAYS_BEFORE_REPEAT == 2 -> Res.string.bill_day_second
            day % DAYS_BEFORE_REPEAT == 3 -> Res.string.bill_day_third
            else -> Res.string.bill_day
        },
        day,
    )
