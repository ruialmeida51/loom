package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.DialogActions
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.loomDatePickerColors
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_notification_time
import com.eyther.lumbridge.features.tasks.generated.resources.task_picker_done
import com.eyther.lumbridge.features.tasks.generated.resources.ui_cancel
import com.eyther.lumbridge.features.tasks.generated.resources.ui_times_are_in_1_s
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

/** Any other day, on Material's own calendar. Only the draft lives here. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TaskDateDialog(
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

/** The hour of the reminder. Only the draft lives here. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TaskTimeDialog(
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
