package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ActionProgress
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_anyone_inline
import com.eyther.lumbridge.features.tasks.generated.resources.task_former_member
import com.eyther.lumbridge.features.tasks.generated.resources.task_open_action
import com.eyther.lumbridge.features.tasks.generated.resources.task_select_action
import com.eyther.lumbridge.features.tasks.generated.resources.task_takes_turns
import com.eyther.lumbridge.features.tasks.presentation.mapper.taskRepeatText
import com.eyther.lumbridge.features.tasks.presentation.model.TaskRowUi
import org.jetbrains.compose.resources.stringResource

/**
 * One chore of a grouped card. Tapping it opens it, holding it starts [selecting], and only its
 * circle ticks it. While selecting, the whole row says whether it is [selected]. [showsDay] is for
 * a group that holds more than one day; [first] and [last] join rows into one card.
 */
@Composable
internal fun TaskListRow(
    row: TaskRowUi,
    completing: Boolean,
    removing: Boolean,
    selecting: Boolean,
    selected: Boolean,
    showsPeople: Boolean,
    showsDay: Boolean,
    first: Boolean,
    last: Boolean,
    onComplete: (task: TaskDomain) -> Unit,
    onEdit: (task: TaskDomain) -> Unit,
    onSelect: (taskId: String) -> Unit,
    onSelectedToggled: (taskId: String) -> Unit,
) {
    val task = row.task
    val idle = !completing && !removing
    val selectLabel = stringResource(Res.string.task_select_action)
    val taps = if (selecting) {
        Modifier
            .toggleable(
                value = selected,
                enabled = idle,
                role = Role.Checkbox,
                onValueChange = { onSelectedToggled(task.id) },
            )
            .semantics { contentDescription = task.title }
    } else {
        Modifier.combinedClickable(
            enabled = idle,
            role = Role.Button,
            onClickLabel = stringResource(Res.string.task_open_action),
            onLongClickLabel = selectLabel,
            onLongClick = { onSelect(task.id) },
            onClick = { onEdit(task) },
        )
    }
    TaskRowLayout(
        modifier = Modifier
            .cardSegment(first = first, last = last)
            .testTag("task_${task.id}")
            .then(taps),
        title = task.title,
        detail = taskDetailText(row = row, showsPeople = showsPeople, showsDay = showsDay),
        detailModifier = Modifier.testTag("task_detail_${task.id}"),
        muted = task.completed,
        leading = {
            if (idle)
                CheckCircle(
                    modifier = Modifier
                        .testTag("complete_${task.id}")
                        // Selecting, the row itself is the checkbox.
                        .then(
                            if (selecting) Modifier
                            else Modifier.semantics { contentDescription = task.title },
                        ),
                    checked = if (selecting) selected else task.completed,
                    onCheckedChange = if (selecting) null else {
                        { onComplete(task) }
                    },
                    muted = false,
                )
            else
                // The same room as the circle, so nothing moves while it is being saved.
                Box(
                    modifier = Modifier.size(TaskLeadingSlot),
                    contentAlignment = Alignment.Center,
                ) {
                    ActionProgress(size = TaskProgressSize)
                }
        },
        trailing = {
            if (showsPeople)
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
        },
    )
}

/** The small print under a chore: when it reminds, how often it repeats and who it is for. */
@Composable
private fun taskDetailText(row: TaskRowUi, showsPeople: Boolean, showsDay: Boolean): String {
    val day = if (showsDay) {
        row.date?.let { planDayText(date = it.date, daysFromToday = it.daysFromToday) }
    } else {
        null
    }
    val people = if (showsPeople) taskPeopleText(row = row) else null
    return listOfNotNull(day, row.date?.time, taskRepeatText(row.task.recurrence), people)
        .joinToString()
        .replaceFirstChar { it.uppercase() }
}

/** What the picture at the end of the row does not say. */
@Composable
private fun taskPeopleText(row: TaskRowUi): String? =
    when {
        row.assigneeMissing -> stringResource(Res.string.task_former_member)
        row.assignee == null -> stringResource(Res.string.task_anyone_inline)
        row.next != null -> stringResource(Res.string.task_takes_turns)
        else -> null
    }

private val TaskProgressSize = 22.dp
private val TaskAvatarSize = 28.dp
