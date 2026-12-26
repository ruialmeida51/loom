package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ActionProgress
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_assign_action
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_action
import com.eyther.lumbridge.features.tasks.generated.resources.task_edit_action
import com.eyther.lumbridge.features.tasks.generated.resources.task_former_member
import com.eyther.lumbridge.features.tasks.generated.resources.task_nobody_yet
import com.eyther.lumbridge.features.tasks.generated.resources.task_options
import com.eyther.lumbridge.features.tasks.generated.resources.task_select_action
import com.eyther.lumbridge.features.tasks.generated.resources.task_takes_turns
import com.eyther.lumbridge.features.tasks.generated.resources.task_turn_then
import com.eyther.lumbridge.features.tasks.generated.resources.task_you_inline
import com.eyther.lumbridge.features.tasks.generated.resources.task_your_turn_then
import com.eyther.lumbridge.features.tasks.presentation.mapper.taskRepeatText
import com.eyther.lumbridge.features.tasks.presentation.model.TaskRowUi
import org.jetbrains.compose.resources.stringResource

/** Where a chore says which day it is for: nowhere, under its title or at the end of its row. */
internal enum class PlanDayPlacement { NONE, DETAIL, END }

/**
 * One chore of a grouped card. The whole row toggles completion; everything else lives in its
 * overflow menu. Pulling the row aside deletes it and holding it starts [selecting], when the
 * check says whether it is [selected]. [dayPlacement] is for groups that hold more than one day.
 * [first], [last] and [gap] join rows into one card.
 */
@Composable
internal fun TaskListRow(
    row: TaskRowUi,
    completing: Boolean,
    removing: Boolean,
    onComplete: (task: TaskDomain) -> Unit,
    onRemove: (taskId: String) -> Unit,
    onAssign: (task: TaskDomain) -> Unit = {},
    onEdit: (task: TaskDomain) -> Unit = {},
    onSwiped: (taskId: String) -> Unit = {},
    onSelect: (taskId: String) -> Unit = {},
    onSelectedToggled: (taskId: String) -> Unit = {},
    selecting: Boolean = false,
    selected: Boolean = false,
    showsPeople: Boolean = false,
    userId: String = "",
    first: Boolean = true,
    last: Boolean = true,
    gap: Dp = 0.dp,
    dayPlacement: PlanDayPlacement = PlanDayPlacement.NONE,
) {
    val dayAtEnd = dayPlacement == PlanDayPlacement.END
    val task = row.task
    val checked = if (selecting) selected else task.completed
    val idle = !completing && !removing
    val selectLabel = stringResource(Res.string.task_select_action)
    TaskSwipeToDelete(
        modifier = Modifier.testTag("swipe_${task.id}"),
        enabled = idle && !selecting,
        first = first,
        last = last,
        gap = gap,
        onDelete = { onSwiped(task.id) },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = TaskRowMinimumHeight)
                // The menu brings its own room; without it the row reaches the card's edge.
                .padding(end = if (selecting) 0.dp else LoomSpacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .combinedClickable(
                        enabled = idle,
                        role = Role.Checkbox,
                        onLongClickLabel = if (selecting) null else selectLabel,
                        onLongClick = if (selecting) {
                            null
                        } else {
                            { onSelect(task.id) }
                        },
                        onClick = {
                            if (selecting) onSelectedToggled(task.id) else onComplete(task)
                        },
                    )
                    .testTag("complete_${task.id}")
                    .semantics {
                        contentDescription = task.title
                        toggleableState = ToggleableState(checked)
                        if (idle && !selecting)
                            customActions = listOf(
                                CustomAccessibilityAction(selectLabel) {
                                    onSelect(task.id)
                                    true
                                },
                            )
                    }
                    .padding(
                        start = LoomSpacing.extraSmall,
                        top = LoomSpacing.small,
                        end = if (selecting) LoomSpacing.medium else 0.dp,
                        bottom = LoomSpacing.small,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
            ) {
                Box(modifier = Modifier.size(TaskCheckSlot), contentAlignment = Alignment.Center) {
                    if (completing)
                        ActionProgress(size = TaskProgressSize)
                    else CheckCircle(checked = checked, onCheckedChange = null, muted = false)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                        color = if (task.completed) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                    val detail = taskDetailText(
                        row = row,
                        userId = userId,
                        showsPeople = showsPeople,
                        namesAssignee = dayAtEnd,
                        showsDay = dayPlacement == PlanDayPlacement.DETAIL,
                    )
                    if (detail.isNotEmpty())
                        Text(
                            modifier = Modifier.testTag("task_detail_${task.id}"),
                            text = detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                }
                if (dayAtEnd) row.date?.let { PlanDayLabel(it.date, it.daysFromToday) }
                if (showsPeople && !dayAtEnd)
                    row.assignee?.let {
                        // Nothing else in the row says the name, so the picture does.
                        MemberAvatar(
                            modifier = Modifier.semantics { contentDescription = it.name },
                            memberId = it.id,
                            name = it.name,
                            picturePath = it.avatarPath,
                            size = TaskAvatarSize,
                        )
                    }
            }
            when {
                removing ->
                    Box(Modifier.size(TaskCheckSlot), contentAlignment = Alignment.Center) {
                        ActionProgress(size = TaskProgressSize)
                    }
                !selecting ->
                    ActionMenu(
                        modifier = Modifier.testTag("task_actions_${task.id}"),
                        contentDescription = stringResource(Res.string.task_options, task.title),
                        items = listOfNotNull(
                            ActionMenuItem(
                                text = TextResource.Resource(Res.string.task_edit_action),
                                onClick = { onEdit(task) },
                                enabled = !completing,
                            ),
                            if (showsPeople) {
                                ActionMenuItem(
                                    text = TextResource.Resource(Res.string.task_assign_action),
                                    onClick = { onAssign(task) },
                                    enabled = !completing && !task.completed,
                                )
                            } else {
                                null
                            },
                            ActionMenuItem(
                                text = TextResource.Resource(Res.string.task_select_action),
                                onClick = { onSelect(task.id) },
                                enabled = !completing,
                            ),
                            ActionMenuItem(
                                text = TextResource.Resource(Res.string.task_delete_action),
                                onClick = { onRemove(task.id) },
                                enabled = !completing,
                                destructive = true,
                            ),
                        ),
                    )
            }
        }
    }
}

/** The small print under a chore: when it reminds, how often it repeats and whose turn it is. */
@Composable
private fun taskDetailText(
    row: TaskRowUi,
    userId: String,
    showsPeople: Boolean,
    namesAssignee: Boolean,
    showsDay: Boolean,
): String {
    val repeat = taskRepeatText(row.task.recurrence)
    val people = if (showsPeople) {
        taskPeopleText(row = row, userId = userId, namesAssignee = namesAssignee)
    } else {
        null
    }
    val day = if (showsDay) {
        row.date?.let { planDayText(date = it.date, daysFromToday = it.daysFromToday) }
    } else {
        null
    }
    return listOfNotNull(day, row.date?.time, repeat, people)
        .joinToString()
        .replaceFirstChar { it.uppercase() }
}

/**
 * Whose job it is. [namesAssignee] is for rows without an avatar; beside one the name would only
 * repeat it, so those just say when people take turns.
 */
@Composable
private fun taskPeopleText(row: TaskRowUi, userId: String, namesAssignee: Boolean): String? {
    val assignee = row.assignee
    val you = stringResource(Res.string.task_you_inline)
    val next = row.next?.let { if (it.id == userId) you else it.name }
    return when {
        row.assigneeMissing -> stringResource(Res.string.task_former_member)
        assignee == null ->
            if (row.task.completed) null else stringResource(Res.string.task_nobody_yet)
        !namesAssignee ->
            if (next == null) null else stringResource(Res.string.task_takes_turns)
        next == null -> if (row.isMine) you else assignee.name
        row.isMine -> stringResource(Res.string.task_your_turn_then, next)
        else -> stringResource(Res.string.task_turn_then, assignee.name, next)
    }
}

// Reserve the same leading geometry while a completion request is running.
private val TaskCheckSlot = 48.dp
private val TaskProgressSize = 22.dp
private val TaskAvatarSize = 28.dp
private val TaskRowMinimumHeight = 56.dp
