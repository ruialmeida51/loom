package com.eyther.lumbridge.features.tasks.presentation.components.bottomsheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_anyone
import com.eyther.lumbridge.features.tasks.generated.resources.task_assign_title
import com.eyther.lumbridge.features.tasks.generated.resources.task_you
import com.eyther.lumbridge.features.tasks.presentation.components.TaskTurnsRow
import org.jetbrains.compose.resources.stringResource

private val PersonRowMinimumHeight = 56.dp
private val PersonAvatarSize = 32.dp

/** Changes who does an existing task, and whether everyone takes turns at it. */
@Composable
fun TaskAssignBottomSheet(
    task: TaskDomain,
    members: List<MemberDomain>,
    userId: String,
    assigneeId: String?,
    takesTurns: Boolean,
    canTakeTurns: Boolean,
    busy: Boolean,
    onAssignee: (memberId: String?) -> Unit,
    onTakesTurns: (enabled: Boolean) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    FormBottomSheet(
        title = stringResource(Res.string.task_assign_title),
        onAction = onSave,
        onDismiss = onDismiss,
        busy = busy,
        actionModifier = Modifier.testTag("save_task_assignee"),
    ) {
        Text(
            text = task.title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GroupedSurface {
            PersonRow(
                tag = "task_assignee_anyone",
                name = stringResource(Res.string.task_anyone),
                selected = assigneeId == null,
                enabled = !busy,
                onClick = { onAssignee(null) },
            ) {
                Box(
                    Modifier
                        .size(PersonAvatarSize)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                )
            }
            members.forEach { member ->
                LoomDivider()
                PersonRow(
                    tag = "task_assignee_${member.name}",
                    name = if (member.id == userId) stringResource(Res.string.task_you)
                    else member.name,
                    selected = assigneeId == member.id,
                    enabled = !busy,
                    onClick = { onAssignee(member.id) },
                ) {
                    MemberAvatar(
                        memberId = member.id,
                        name = member.name,
                        picturePath = member.avatarPath,
                        size = PersonAvatarSize,
                    )
                }
            }
        }
        GroupedSurface {
            TaskTurnsRow(
                members = members,
                userId = userId,
                assigneeId = assigneeId,
                takesTurns = takesTurns,
                canTakeTurns = canTakeTurns,
                repeats = task.recurrence != TaskRecurrenceDomain.NONE,
                enabled = !busy,
                onTakesTurns = onTakesTurns,
            )
        }
    }
}

@Composable
private fun PersonRow(
    tag: String,
    name: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    avatar: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .heightIn(min = PersonRowMinimumHeight)
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        avatar()
        Text(
            modifier = Modifier.weight(1f),
            text = name,
            style = MaterialTheme.typography.bodyLarge,
        )
        if (selected)
            LoomIcon(
                glyph = Glyph.CHECK,
                tint = MaterialTheme.colorScheme.primary,
                decorative = true,
            )
    }
}
