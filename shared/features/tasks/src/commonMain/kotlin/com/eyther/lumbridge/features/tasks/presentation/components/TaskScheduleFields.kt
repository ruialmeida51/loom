package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.eyther.lumbridge.core.presentation.components.DialogActions
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.core.presentation.resources.weekdayName
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.date_today
import com.eyther.lumbridge.features.tasks.generated.resources.date_tomorrow
import com.eyther.lumbridge.features.tasks.generated.resources.plan_any_time
import com.eyther.lumbridge.features.tasks.generated.resources.task_notification_time
import com.eyther.lumbridge.features.tasks.generated.resources.task_pick_day
import com.eyther.lumbridge.features.tasks.generated.resources.task_picker_done
import com.eyther.lumbridge.features.tasks.generated.resources.task_remind
import com.eyther.lumbridge.features.tasks.generated.resources.task_remind_hint
import com.eyther.lumbridge.features.tasks.generated.resources.task_repeat
import com.eyther.lumbridge.features.tasks.generated.resources.task_when
import com.eyther.lumbridge.features.tasks.generated.resources.ui_cancel
import com.eyther.lumbridge.features.tasks.generated.resources.ui_times_are_in_1_s
import com.eyther.lumbridge.features.tasks.presentation.mapper.taskRecurrenceLabel
import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

// Within a week a weekday is unmistakable; further away it needs its date.
private const val WEEKDAY_REACH = 6

/** When a chore is due and how often it comes back: the usual answers first, a calendar last. */
@Composable
internal fun TaskScheduleFields(
    today: LocalDate,
    date: LocalDate,
    hasDueDate: Boolean,
    recurrence: TaskRecurrenceDomain,
    enabled: Boolean,
    onDate: (date: LocalDate) -> Unit,
    onDueDateEnabled: (enabled: Boolean) -> Unit,
    onRecurrence: (recurrence: TaskRecurrenceDomain) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val tomorrow = today.plus(DatePeriod(days = 1))
    val picked = hasDueDate && date != today && date != tomorrow
    ChipGroup(label = stringResource(Res.string.task_when)) {
        PillChip(
            modifier = Modifier.testTag("task_anytime"),
            text = stringResource(Res.string.plan_any_time),
            selected = !hasDueDate,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = { onDueDateEnabled(false) },
        )
        PillChip(
            modifier = Modifier.testTag("task_today"),
            text = stringResource(Res.string.date_today),
            selected = hasDueDate && date == today,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = { onDate(today) },
        )
        PillChip(
            modifier = Modifier.testTag("task_tomorrow"),
            text = stringResource(Res.string.date_tomorrow),
            selected = hasDueDate && date == tomorrow,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = { onDate(tomorrow) },
        )
        PillChip(
            modifier = Modifier.testTag("task_date"),
            text = when {
                !picked -> stringResource(Res.string.task_pick_day)
                today.daysUntil(date) in 0..WEEKDAY_REACH -> weekdayName(date.dayOfWeek)
                else -> calendarShortDateText(date = date, currentYear = today.year)
            },
            leadingGlyph = Glyph.CALENDAR,
            selected = picked,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = { showDatePicker = true },
        )
    }
    ChipGroup(label = stringResource(Res.string.task_repeat)) {
        TaskRecurrenceDomain.entries.forEach { option ->
            PillChip(
                modifier = Modifier.testTag("task_repeat_${option.name.lowercase()}"),
                text = taskRecurrenceLabel(option),
                selected = recurrence == option,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = { onRecurrence(option) },
            )
        }
    }
    if (showDatePicker)
        TaskDateDialog(date = date, onDate = onDate, onDismiss = { showDatePicker = false })
}

/** Whether the household is reminded on the day, and at what time. For a grouped card. */
@Composable
internal fun ColumnScope.TaskReminderFields(
    time: LocalTime,
    notificationEnabled: Boolean,
    timeZone: String,
    enabled: Boolean,
    onTime: (time: LocalTime) -> Unit,
    onNotificationEnabled: (enabled: Boolean) -> Unit,
) {
    var showTimePicker by remember { mutableStateOf(false) }
    SwitchRow(
        modifier = Modifier.testTag("task_notification"),
        title = stringResource(Res.string.task_remind),
        description = stringResource(Res.string.task_remind_hint),
        checked = notificationEnabled,
        enabled = enabled,
        onCheckedChange = onNotificationEnabled,
    )
    if (notificationEnabled) {
        LoomDivider()
        NavigationRow(
            modifier = Modifier.testTag("task_time"),
            title = stringResource(Res.string.task_notification_time),
            description = stringResource(Res.string.ui_times_are_in_1_s, timeZone),
            value = time.toString().take(HOUR_AND_MINUTE_LENGTH),
            glyph = Glyph.BELL,
            onClick = { showTimePicker = true },
            enabled = enabled,
        )
    }
    if (showTimePicker)
        TaskTimeDialog(time = time, onTime = onTime, onDismiss = { showTimePicker = false })
}

private const val HOUR_AND_MINUTE_LENGTH = 5

@Composable
private fun ChipGroup(label: String, chips: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        TaskFieldLabel(label)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            chips()
        }
    }
}

/** Any other day, on Material's own calendar. Only the draft lives here. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskDateDialog(
    date: LocalDate,
    onDate: (date: LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            DialogActions(
                confirmText = stringResource(Res.string.task_picker_done),
                dismissText = stringResource(Res.string.ui_cancel),
                confirmEnabled = pickerState.selectedDateMillis != null,
                confirmModifier = Modifier.testTag("confirm_task_date"),
                onDismiss = onDismiss,
                onConfirm = {
                    pickerState.selectedDateMillis?.let { selected ->
                        onDate(
                            Instant.fromEpochMilliseconds(selected)
                                .toLocalDateTime(TimeZone.UTC)
                                .date,
                        )
                    }
                    onDismiss()
                },
            )
        },
    ) {
        DatePicker(state = pickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskTimeDialog(
    time: LocalTime,
    onTime: (time: LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val pickerState = rememberTimePickerState(
        initialHour = time.hour,
        initialMinute = time.minute,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.task_notification_time)) },
        text = { TimeInput(state = pickerState) },
        confirmButton = {
            DialogActions(
                confirmText = stringResource(Res.string.task_picker_done),
                dismissText = stringResource(Res.string.ui_cancel),
                confirmModifier = Modifier.testTag("confirm_task_time"),
                onDismiss = onDismiss,
                onConfirm = {
                    onTime(LocalTime(hour = pickerState.hour, minute = pickerState.minute))
                    onDismiss()
                },
            )
        },
    )
}
