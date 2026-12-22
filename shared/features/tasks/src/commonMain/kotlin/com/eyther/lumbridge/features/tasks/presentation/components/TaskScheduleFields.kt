package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.components.DestructiveIconButton
import com.eyther.lumbridge.core.presentation.components.DialogActions
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_due_date
import com.eyther.lumbridge.features.tasks.generated.resources.task_no_date
import com.eyther.lumbridge.features.tasks.generated.resources.task_notification_time
import com.eyther.lumbridge.features.tasks.generated.resources.task_notify_household
import com.eyther.lumbridge.features.tasks.generated.resources.task_picker_done
import com.eyther.lumbridge.features.tasks.generated.resources.task_remove_date
import com.eyther.lumbridge.features.tasks.generated.resources.ui_cancel
import com.eyther.lumbridge.features.tasks.generated.resources.ui_times_are_in_1_s
import com.eyther.lumbridge.features.tasks.presentation.mapper.taskRecurrenceLabel
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

/**
 * Only picker drafts are transient here; confirmed schedule values belong to the Task ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TaskScheduleFields(
    date: LocalDate,
    time: LocalTime,
    hasDueDate: Boolean,
    notificationEnabled: Boolean,
    recurrence: TaskRecurrenceDomain,
    busy: Boolean,
    timeZone: String,
    onDate: (date: LocalDate) -> Unit,
    onTime: (time: LocalTime) -> Unit,
    onDueDateEnabled: (enabled: Boolean) -> Unit,
    onNotificationEnabled: (enabled: Boolean) -> Unit,
    onRecurrence: (recurrence: TaskRecurrenceDomain) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    GroupedSurface {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NavigationRow(
                modifier = Modifier.weight(1f).testTag("task_date"),
                title = stringResource(Res.string.task_due_date),
                description = if (hasDueDate) {
                    calendarDateText(date)
                } else {
                    stringResource(Res.string.task_no_date)
                },
                glyph = Glyph.CALENDAR,
                onClick = { showDatePicker = true },
                enabled = !busy,
            )
            if (hasDueDate)
                DestructiveIconButton(
                    modifier = Modifier.padding(end = LoomSpacing.small),
                    description = stringResource(Res.string.task_remove_date),
                    onClick = { onDueDateEnabled(false) },
                    enabled = !busy,
                )
        }
    }
    if (hasDueDate) {
        val notificationLabel = stringResource(Res.string.task_notify_household)
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(modifier = Modifier.weight(1f), text = notificationLabel)
            Switch(
                modifier = Modifier.testTag("task_notification").semantics {
                    contentDescription = notificationLabel
                },
                checked = notificationEnabled,
                onCheckedChange = onNotificationEnabled,
                enabled = !busy,
            )
        }
        if (notificationEnabled) {
            GroupedSurface {
                NavigationRow(
                    modifier = Modifier.testTag("task_time"),
                    title = stringResource(Res.string.task_notification_time),
                    value = "${time.hour
                        .toString()
                        .padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}",
                    glyph = Glyph.BELL,
                    onClick = { showTimePicker = true },
                    enabled = !busy,
                )
            }
            Text(
                stringResource(Res.string.ui_times_are_in_1_s, timeZone),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
            TaskRecurrenceDomain.entries.forEach { option ->
                FilterChip(
                    selected = recurrence == option,
                    onClick = { onRecurrence(option) },
                    label = { Text(taskRecurrenceLabel(option)) },
                    enabled = !busy,
                )
            }
        }
    }
    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                DialogActions(
                    confirmText = stringResource(Res.string.task_picker_done),
                    dismissText = stringResource(Res.string.ui_cancel),
                    confirmEnabled = pickerState.selectedDateMillis != null,
                    confirmModifier = Modifier.testTag("confirm_task_date"),
                    onDismiss = { showDatePicker = false },
                    onConfirm = {
                        pickerState.selectedDateMillis?.let { selected ->
                            onDate(
                                Instant.fromEpochMilliseconds(selected)
                                    .toLocalDateTime(TimeZone.UTC)
                                    .date,
                            )
                        }
                        showDatePicker = false
                    },
                )
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = time.hour,
            initialMinute = time.minute,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(Res.string.task_notification_time)) },
            text = { TimeInput(state = pickerState) },
            confirmButton = {
                DialogActions(
                    confirmText = stringResource(Res.string.task_picker_done),
                    dismissText = stringResource(Res.string.ui_cancel),
                    confirmModifier = Modifier.testTag("confirm_task_time"),
                    onDismiss = { showTimePicker = false },
                    onConfirm = {
                        onTime(LocalTime(hour = pickerState.hour, minute = pickerState.minute))
                        showTimePicker = false
                    },
                )
            },
        )
    }
}
