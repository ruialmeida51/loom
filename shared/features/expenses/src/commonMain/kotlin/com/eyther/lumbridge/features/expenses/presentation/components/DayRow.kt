package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.MenuRow
import com.eyther.lumbridge.core.presentation.resources.dayText
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.day_pick
import com.eyther.lumbridge.features.expenses.generated.resources.payment_when
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.stringResource

/** The day of a record: today and yesterday at hand, any other day in the date sheet. */
@Composable
internal fun DayRow(
    date: LocalDate?,
    today: LocalDate?,
    enabled: Boolean,
    onDay: (day: LocalDate) -> Unit,
    onPickDay: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    MenuRow(
        modifier = modifier,
        title = stringResource(Res.string.payment_when),
        tag = tag,
        value = date?.let { dayText(day = it, today = today) },
        glyph = Glyph.CALENDAR,
        enabled = enabled,
    ) { onDismiss ->
        today?.let {
            listOf(it, it.minus(value = 1, unit = DateTimeUnit.DAY)).forEach { day ->
                LoomMenuItem(
                    text = dayText(day = day, today = it),
                    selected = day == date,
                    onClick = {
                        onDismiss()
                        onDay(day)
                    },
                )
            }
        }
        LoomMenuItem(
            modifier = Modifier.testTag("pick_day"),
            text = stringResource(Res.string.day_pick),
            onClick = {
                onDismiss()
                onPickDay()
            },
        )
    }
}
