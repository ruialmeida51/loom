package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.MenuRow
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.plan_any_time
import com.eyther.lumbridge.features.tasks.generated.resources.task_pick_day
import com.eyther.lumbridge.features.tasks.generated.resources.task_reminder_add
import com.eyther.lumbridge.features.tasks.generated.resources.task_reminder_at
import com.eyther.lumbridge.features.tasks.generated.resources.task_reminder_remove
import com.eyther.lumbridge.features.tasks.generated.resources.task_when
import com.eyther.lumbridge.features.tasks.presentation.mapper.hourAndMinute
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource

/**
 * The day a chore is for and, when somebody is to be reminded, the hour: the usual days first, a
 * calendar for any other. [reminds] says who the reminder goes to.
 */
@Composable
internal fun TaskWhenRow(
    today: LocalDate,
    date: LocalDate,
    time: LocalTime,
    hasDueDate: Boolean,
    notificationEnabled: Boolean,
    reminds: String,
    timeZone: String,
    enabled: Boolean,
    onDate: (date: LocalDate) -> Unit,
    onAnyTime: () -> Unit,
    onReminder: (time: LocalTime?) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val anyTime = stringResource(Res.string.plan_any_time)
    val day = dayText(date = date, today = today)
    MenuRow(
        title = stringResource(Res.string.task_when),
        tag = "task_when",
        glyph = Glyph.CALENDAR,
        value = when {
            !hasDueDate -> anyTime
            notificationEnabled -> "$day, ${time.hourAndMinute()}"
            else -> day
        },
        description = if (notificationEnabled) reminds else null,
        enabled = enabled,
    ) { onDismiss ->
        LoomMenuItem(
            modifier = Modifier.testTag("task_anytime"),
            text = anyTime,
            selected = !hasDueDate,
            onClick = {
                onDismiss()
                onAnyTime()
            },
        )
        offeredDays(today = today, chosen = if (hasDueDate) date else null).forEach { offered ->
            LoomMenuItem(
                modifier = Modifier.testTag("task_day_$offered"),
                text = dayText(date = offered, today = today),
                selected = hasDueDate && date == offered,
                onClick = {
                    onDismiss()
                    onDate(offered)
                },
            )
        }
        LoomMenuItem(
            modifier = Modifier.testTag("task_date"),
            text = stringResource(Res.string.task_pick_day),
            onClick = {
                onDismiss()
                showDatePicker = true
            },
        )
        LoomDivider()
        LoomMenuItem(
            modifier = Modifier.testTag("task_reminder"),
            text = if (notificationEnabled) {
                stringResource(Res.string.task_reminder_at, time.hourAndMinute())
            } else {
                stringResource(Res.string.task_reminder_add)
            },
            onClick = {
                onDismiss()
                showTimePicker = true
            },
        )
        if (notificationEnabled)
            LoomMenuItem(
                modifier = Modifier.testTag("task_reminder_none"),
                text = stringResource(Res.string.task_reminder_remove),
                onClick = {
                    onDismiss()
                    onReminder(null)
                },
            )
    }
    if (showDatePicker)
        TaskDateDialog(date = date, onDate = onDate, onDismiss = { showDatePicker = false })
    if (showTimePicker)
        TaskTimeDialog(
            time = time,
            timeZone = timeZone,
            onTime = onReminder,
            onDismiss = { showTimePicker = false },
        )
}

@Composable
private fun dayText(date: LocalDate, today: LocalDate): String =
    planDayText(date = date, daysFromToday = today.daysUntil(date))

/** Today, tomorrow and one weekday, with the [chosen] day among them when it is another. */
internal fun offeredDays(today: LocalDate, chosen: LocalDate?): List<LocalDate> =
    listOfNotNull(today, today.plus(DatePeriod(days = 1)), quickDayAfter(today), chosen)
        .distinct()
        .sorted()

/** The weekday offered next to today and tomorrow: Friday, or Monday when Friday is one of them. */
internal fun quickDayAfter(today: LocalDate): LocalDate {
    val fridayIsNear = today.dayOfWeek == DayOfWeek.THURSDAY || today.dayOfWeek == DayOfWeek.FRIDAY
    val offered = if (fridayIsNear) DayOfWeek.MONDAY else DayOfWeek.FRIDAY
    return (2..8)
        .map { today.plus(DatePeriod(days = it)) }
        .first { it.dayOfWeek == offered }
}
