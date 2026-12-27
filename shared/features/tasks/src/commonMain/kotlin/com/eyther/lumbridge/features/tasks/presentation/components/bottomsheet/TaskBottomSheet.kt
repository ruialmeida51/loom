package com.eyther.lumbridge.features.tasks.presentation.components.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.ViewModel
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.ChoiceRow
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_action
import com.eyther.lumbridge.features.tasks.generated.resources.task_edit_title
import com.eyther.lumbridge.features.tasks.generated.resources.task_mark_not_done
import com.eyther.lumbridge.features.tasks.generated.resources.task_new_title
import com.eyther.lumbridge.features.tasks.generated.resources.task_reminds_everyone
import com.eyther.lumbridge.features.tasks.generated.resources.task_reminds_person
import com.eyther.lumbridge.features.tasks.generated.resources.task_reminds_turn
import com.eyther.lumbridge.features.tasks.generated.resources.task_reminds_you
import com.eyther.lumbridge.features.tasks.generated.resources.task_repeat
import com.eyther.lumbridge.features.tasks.generated.resources.task_select_more
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_mark_done
import com.eyther.lumbridge.features.tasks.generated.resources.ui_what_needs_doing
import com.eyther.lumbridge.features.tasks.presentation.components.TaskWhenRow
import com.eyther.lumbridge.features.tasks.presentation.components.TaskWhoRow
import com.eyther.lumbridge.features.tasks.presentation.mapper.taskRecurrenceLabel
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
    onAnyTime: () -> Unit,
    onReminder: (time: LocalTime?) -> Unit,
    onRecurrence: (recurrence: TaskRecurrenceDomain) -> Unit,
    onDismiss: () -> Unit,
    onAdd: () -> Unit,
    members: List<MemberDomain>,
    userId: String,
    assigneeId: String?,
    takesTurns: Boolean,
    canTakeTurns: Boolean,
    onAssignee: (memberId: String?) -> Unit,
    onTakesTurns: (enabled: Boolean) -> Unit,
    editingTask: TaskDomain?,
    onEditedCompleted: () -> Unit,
    onEditedSelected: () -> Unit,
    onEditedRemoved: () -> Unit,
) {
    val goesRound = takesTurns && canTakeTurns
    FormBottomSheet(
        title = stringResource(
            if (editingTask != null) Res.string.task_edit_title else Res.string.task_new_title,
        ),
        onAction = onAdd,
        onDismiss = onClose,
        busy = busy,
        menu = editingTask?.let { task ->
            {
                EditedTaskMenu(
                    completed = task.completed,
                    enabled = !busy,
                    onCompleted = onEditedCompleted,
                    onSelected = onEditedSelected,
                    onRemoved = onEditedRemoved,
                )
            }
        },
        actionModifier = Modifier.testTag("save_task"),
    ) {
        LabelledTextField(
            modifier = Modifier.testTag("task_title"),
            value = title,
            onValueChange = onTitle,
            label = stringResource(Res.string.ui_what_needs_doing),
            enabled = !busy,
        )
        GroupedSurface {
            TaskWhenRow(
                today = today,
                date = date,
                time = time,
                hasDueDate = hasDueDate,
                notificationEnabled = notificationEnabled,
                reminds = remindsText(
                    assignee = members.firstOrNull { it.id == assigneeId },
                    userId = userId,
                    takesTurns = goesRound,
                ),
                timeZone = timeZone,
                enabled = !busy,
                onDate = onDate,
                onAnyTime = onAnyTime,
                onReminder = onReminder,
            )
            LoomDivider()
            ChoiceRow(
                title = stringResource(Res.string.task_repeat),
                choices = TaskRecurrenceDomain.entries,
                selected = recurrence,
                label = { choice -> taskRecurrenceLabel(choice) },
                onSelected = onRecurrence,
                tag = "task_repeat",
                glyph = Glyph.REPEAT,
                enabled = !busy,
            )
            if (members.size > 1) {
                LoomDivider()
                TaskWhoRow(
                    members = members,
                    userId = userId,
                    assigneeId = assigneeId,
                    takesTurns = goesRound,
                    repeats = recurrence != TaskRecurrenceDomain.NONE,
                    editing = editingTask != null,
                    enabled = !busy,
                    onAssignee = onAssignee,
                    onTakesTurns = onTakesTurns,
                )
            }
        }
        formNotice?.let { message -> DraftNotice(message = message) }
        formError?.let { message -> ErrorNotice(message = message, onDismiss = onDismiss) }
    }
}

/** What else can be done to the chore the form is on. */
@Composable
private fun EditedTaskMenu(
    completed: Boolean,
    enabled: Boolean,
    onCompleted: () -> Unit,
    onSelected: () -> Unit,
    onRemoved: () -> Unit,
) {
    ActionMenu(
        modifier = Modifier.testTag("task_menu"),
        heading = true,
        items = listOf(
            ActionMenuItem(
                text = TextResource.Resource(
                    if (completed) Res.string.task_mark_not_done else Res.string.tasks_mark_done,
                ),
                onClick = onCompleted,
                enabled = enabled,
            ),
            ActionMenuItem(
                text = TextResource.Resource(Res.string.task_select_more),
                onClick = onSelected,
                enabled = enabled,
            ),
            ActionMenuItem(
                text = TextResource.Resource(Res.string.task_delete_action),
                onClick = onRemoved,
                enabled = enabled,
                destructive = true,
            ),
        ),
    )
}

/** The server reminds whoever the chore is for, or the whole household when it is anyone's. */
@Composable
private fun remindsText(assignee: MemberDomain?, userId: String, takesTurns: Boolean): String =
    when {
        assignee == null -> stringResource(Res.string.task_reminds_everyone)
        takesTurns -> stringResource(Res.string.task_reminds_turn)
        assignee.id == userId -> stringResource(Res.string.task_reminds_you)
        else -> stringResource(Res.string.task_reminds_person, assignee.name)
    }
