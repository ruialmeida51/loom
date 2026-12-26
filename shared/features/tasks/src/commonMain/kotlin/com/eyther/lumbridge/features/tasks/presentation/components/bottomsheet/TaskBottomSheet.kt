package com.eyther.lumbridge.features.tasks.presentation.components.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_edit_title
import com.eyther.lumbridge.features.tasks.generated.resources.task_new_title
import com.eyther.lumbridge.features.tasks.generated.resources.task_remind
import com.eyther.lumbridge.features.tasks.generated.resources.task_remind_me
import com.eyther.lumbridge.features.tasks.generated.resources.task_remind_person
import com.eyther.lumbridge.features.tasks.generated.resources.task_remind_turn
import com.eyther.lumbridge.features.tasks.generated.resources.ui_what_needs_doing
import com.eyther.lumbridge.features.tasks.presentation.components.TaskPeopleChips
import com.eyther.lumbridge.features.tasks.presentation.components.TaskReminderFields
import com.eyther.lumbridge.features.tasks.presentation.components.TaskScheduleFields
import com.eyther.lumbridge.features.tasks.presentation.components.TaskTurnsRow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

/** Title-first task form. The Host owns dismissal; confirmed inputs belong to the ViewModel. */
@Composable
fun TaskBottomSheet(
    title: String,
    today: LocalDate,
    date: LocalDate,
    time: LocalTime,
    hasDueDate: Boolean,
    notificationEnabled: Boolean,
    recurrence: TaskRecurrenceDomain,
    busy: Boolean,
    formError: TextResource?,
    formNotice: TextResource?,
    timeZone: String,
    onClose: () -> Unit,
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
    val showsPeople = members.size > 1
    FormBottomSheet(
        title = stringResource(
            if (editing) Res.string.task_edit_title else Res.string.task_new_title,
        ),
        onAction = onAdd,
        onDismiss = onClose,
        busy = busy,
        actionModifier = Modifier.testTag("save_task"),
    ) {
        LabelledTextField(
            modifier = Modifier.testTag("task_title"),
            value = title,
            onValueChange = onTitle,
            label = stringResource(Res.string.ui_what_needs_doing),
            enabled = !busy,
        )
        TaskScheduleFields(
            today = today,
            date = date,
            hasDueDate = hasDueDate,
            recurrence = recurrence,
            enabled = !busy,
            onDate = onDate,
            onDueDateEnabled = onDueDateEnabled,
            onRecurrence = onRecurrence,
        )
        if (showsPeople)
            TaskPeopleChips(
                members = members,
                userId = userId,
                assigneeId = assigneeId,
                enabled = !busy,
                onAssignee = onAssignee,
            )
        if (showsPeople || hasDueDate)
            GroupedSurface {
                if (showsPeople)
                    TaskTurnsRow(
                        members = members,
                        userId = userId,
                        assigneeId = assigneeId,
                        takesTurns = takesTurns,
                        canTakeTurns = canTakeTurns,
                        repeats = recurrence != TaskRecurrenceDomain.NONE,
                        enabled = !busy,
                        onTakesTurns = onTakesTurns,
                    )
                if (showsPeople && hasDueDate) LoomDivider()
                if (hasDueDate)
                    TaskReminderFields(
                        label = reminderLabel(
                            assignee = members.firstOrNull { it.id == assigneeId },
                            userId = userId,
                            takesTurns = takesTurns && canTakeTurns,
                        ),
                        time = time,
                        notificationEnabled = notificationEnabled,
                        timeZone = timeZone,
                        enabled = !busy,
                        onTime = onTime,
                        onNotificationEnabled = onNotificationEnabled,
                    )
            }
        formNotice?.let { message -> DraftNotice(message = message) }
        formError?.let { message -> ErrorNotice(message = message, onDismiss = onDismiss) }
    }
}

/** The server reminds whoever the chore is for, or the whole household when it is anyone's. */
@Composable
private fun reminderLabel(assignee: MemberDomain?, userId: String, takesTurns: Boolean): String =
    when {
        assignee == null -> stringResource(Res.string.task_remind)
        takesTurns -> stringResource(Res.string.task_remind_turn)
        assignee.id == userId -> stringResource(Res.string.task_remind_me)
        else -> stringResource(Res.string.task_remind_person, assignee.name)
    }
