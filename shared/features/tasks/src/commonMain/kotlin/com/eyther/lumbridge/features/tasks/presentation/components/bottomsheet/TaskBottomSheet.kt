package com.eyther.lumbridge.features.tasks.presentation.components.bottomsheet

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_edit_title
import com.eyther.lumbridge.features.tasks.generated.resources.ui_a_little_task
import com.eyther.lumbridge.features.tasks.generated.resources.ui_what_needs_doing
import com.eyther.lumbridge.features.tasks.presentation.components.TaskPeopleFields
import com.eyther.lumbridge.features.tasks.presentation.components.TaskScheduleFields
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

/** Title-first task form. The Host owns dismissal; confirmed inputs belong to the ViewModel. */
@Composable
fun TaskBottomSheet(
    title: String,
    date: LocalDate,
    time: LocalTime,
    hasDueDate: Boolean,
    notificationEnabled: Boolean,
    recurrence: TaskRecurrenceDomain,
    busy: Boolean,
    formError: TextResource?,
    timeZone: String,
    onShowAdd: (show: Boolean) -> Unit,
    onTitle: (title: String) -> Unit,
    onDate: (date: LocalDate) -> Unit,
    onTime: (time: LocalTime) -> Unit,
    onDueDateEnabled: (enabled: Boolean) -> Unit,
    onNotificationEnabled: (enabled: Boolean) -> Unit,
    onRecurrence: (recurrence: TaskRecurrenceDomain) -> Unit,
    onDismiss: () -> Unit,
    onAdd: () -> Unit,
    members: List<MemberDomain> = emptyList(),
    userId: String = "",
    assigneeId: String? = null,
    takesTurns: Boolean = false,
    canTakeTurns: Boolean = false,
    onAssignee: (memberId: String?) -> Unit = {},
    onTakesTurns: (enabled: Boolean) -> Unit = {},
    editing: Boolean = false,
) {
    FormBottomSheet(
        title = stringResource(
            if (editing) Res.string.task_edit_title else Res.string.ui_a_little_task,
        ),
        onAction = onAdd,
        onDismiss = { onShowAdd(false) },
        busy = busy,
        actionModifier = Modifier.testTag("save_task"),
    ) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth().testTag("task_title"),
            value = title,
            onValueChange = onTitle,
            label = { Text(stringResource(Res.string.ui_what_needs_doing)) },
            singleLine = true,
            enabled = !busy,
        )
        TaskScheduleFields(
            date = date,
            time = time,
            hasDueDate = hasDueDate,
            notificationEnabled = notificationEnabled,
            recurrence = recurrence,
            busy = busy,
            timeZone = timeZone,
            onDate = onDate,
            onTime = onTime,
            onDueDateEnabled = onDueDateEnabled,
            onNotificationEnabled = onNotificationEnabled,
            onRecurrence = onRecurrence,
        )
        if (members.size > 1)
            TaskPeopleFields(
                members = members,
                userId = userId,
                assigneeId = assigneeId,
                takesTurns = takesTurns,
                canTakeTurns = canTakeTurns,
                repeats = recurrence != TaskRecurrenceDomain.NONE,
                enabled = !busy,
                onAssignee = onAssignee,
                onTakesTurns = onTakesTurns,
            )
        formError?.let { message -> ErrorNotice(message = message, onDismiss = onDismiss) }
    }
}
