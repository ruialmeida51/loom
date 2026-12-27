package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.DialogActions
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.LoomSwitch
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.components.PillRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.loomDatePickerColors
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.date_today
import com.eyther.lumbridge.features.tasks.generated.resources.date_tomorrow
import com.eyther.lumbridge.features.tasks.generated.resources.plan_any_time
import com.eyther.lumbridge.features.tasks.generated.resources.task_notification_time
import com.eyther.lumbridge.features.tasks.generated.resources.task_pick_day
import com.eyther.lumbridge.features.tasks.generated.resources.task_picker_done
import com.eyther.lumbridge.features.tasks.generated.resources.task_remind_hint
import com.eyther.lumbridge.features.tasks.generated.resources.task_remind_time
import com.eyther.lumbridge.features.tasks.generated.resources.task_repeat
import com.eyther.lumbridge.features.tasks.generated.resources.task_when
import com.eyther.lumbridge.features.tasks.generated.resources.ui_cancel
import com.eyther.lumbridge.features.tasks.generated.resources.ui_times_are_in_1_s
import com.eyther.lumbridge.features.tasks.presentation.mapper.hourAndMinute
import com.eyther.lumbridge.features.tasks.presentation.mapper.taskRecurrenceLabel
import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

private val PickDaySize = 44.dp
private val SettingRowHeight = 60.dp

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
    val quickDay = if (picked) date else quickDayAfter(today)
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
            modifier = Modifier.testTag("task_quick_day"),
            // A day gone by keeps its date: "Friday" would read as the one still to come.
            text = if (quickDay < today) {
                calendarShortDateText(date = quickDay, currentYear = today.year)
            } else {
                nearDayText(date = quickDay, today = today)
            },
            selected = picked,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = { onDate(quickDay) },
        )
        PickDayButton(enabled = enabled, onClick = { showDatePicker = true })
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

/** Any other day. */
@Composable
private fun PickDayButton(enabled: Boolean, onClick: () -> Unit) {
    val label = stringResource(Res.string.task_pick_day)
    Box(
        modifier = Modifier
            .size(PickDaySize)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .testTag("task_date")
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        LoomIcon(
            glyph = Glyph.CALENDAR,
            tint = MaterialTheme.colorScheme.primary,
            decorative = true,
        )
    }
}

/** The weekday offered next to today and tomorrow: Friday, or Monday when Friday is one of them. */
internal fun quickDayAfter(today: LocalDate): LocalDate {
    val fridayIsNear = today.dayOfWeek == DayOfWeek.THURSDAY || today.dayOfWeek == DayOfWeek.FRIDAY
    val offered = if (fridayIsNear) DayOfWeek.MONDAY else DayOfWeek.FRIDAY
    return (2..8)
        .map { today.plus(DatePeriod(days = it)) }
        .first { it.dayOfWeek == offered }
}

/** Whether a notification goes out on the day, to whom and at what time. For a grouped card. */
@Composable
internal fun TaskReminderFields(
    label: String,
    time: LocalTime,
    notificationEnabled: Boolean,
    timeZone: String,
    enabled: Boolean,
    onTime: (time: LocalTime) -> Unit,
    onNotificationEnabled: (enabled: Boolean) -> Unit,
) {
    var showTimePicker by remember { mutableStateOf(false) }
    val hint = stringResource(Res.string.task_remind_hint)
    val timeText = stringResource(Res.string.task_remind_time, time.hourAndMinute())
    Row(verticalAlignment = Alignment.CenterVertically) {
        // Once it is on, the words change the time and only the switch turns it off.
        SettingText(
            modifier = Modifier
                .weight(1f)
                .clickable(enabled = enabled && notificationEnabled, role = Role.Button) {
                    showTimePicker = true
                }
                .testTag("task_time"),
            title = label,
            description = if (notificationEnabled) timeText else hint,
            highlighted = notificationEnabled,
        )
        LoomSwitch(
            modifier = Modifier
                .padding(end = LoomSpacing.content)
                .testTag("task_notification")
                .semantics { contentDescription = label },
            checked = notificationEnabled,
            enabled = enabled,
            onCheckedChange = onNotificationEnabled,
        )
    }
    if (showTimePicker)
        TaskTimeDialog(
            time = time,
            timeZone = timeZone,
            onTime = onTime,
            onDismiss = { showTimePicker = false },
        )
}

@Composable
private fun SettingText(
    title: String,
    description: String,
    highlighted: Boolean,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = SettingRowHeight)
            .padding(horizontal = LoomSpacing.content, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Normal,
            color = if (highlighted) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun ChipGroup(label: String, chips: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        GroupHeading(text = label)
        PillRow {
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
        DatePicker(state = pickerState, colors = loomDatePickerColors())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskTimeDialog(
    time: LocalTime,
    timeZone: String,
    onTime: (time: LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val pickerState = rememberTimePickerState(
        initialHour = time.hour,
        initialMinute = time.minute,
        is24Hour = true,
    )
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.task_notification_time)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                TimeInput(state = pickerState)
                Text(
                    text = stringResource(Res.string.ui_times_are_in_1_s, timeZone),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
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
