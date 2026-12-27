package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.MenuRow
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_anyone
import com.eyther.lumbridge.features.tasks.generated.resources.task_take_turns
import com.eyther.lumbridge.features.tasks.generated.resources.task_turn_separator
import com.eyther.lumbridge.features.tasks.generated.resources.task_turns_first
import com.eyther.lumbridge.features.tasks.generated.resources.task_turns_next
import com.eyther.lumbridge.features.tasks.generated.resources.task_turns_you_first
import com.eyther.lumbridge.features.tasks.generated.resources.task_turns_you_next
import com.eyther.lumbridge.features.tasks.generated.resources.task_who
import com.eyther.lumbridge.features.tasks.generated.resources.task_you
import com.eyther.lumbridge.features.tasks.generated.resources.task_you_inline
import org.jetbrains.compose.resources.stringResource

private val TurnAvatarSize = 28.dp
private val TurnAvatarRing = 2.dp
private val TurnAvatarOverlap = 8.dp
private const val MOST_AVATARS = 3

/** Who does a chore: anyone, one person or, when it [repeats], everybody in turns. */
@Composable
internal fun TaskWhoRow(
    members: List<MemberDomain>,
    userId: String,
    assigneeId: String?,
    takesTurns: Boolean,
    repeats: Boolean,
    editing: Boolean,
    enabled: Boolean,
    onAssignee: (memberId: String?) -> Unit,
    onTakesTurns: (enabled: Boolean) -> Unit,
) {
    val anyone = stringResource(Res.string.task_anyone)
    val assignee = members.firstOrNull { it.id == assigneeId }
    MenuRow(
        title = stringResource(Res.string.task_who),
        tag = "task_who",
        glyph = Glyph.PERSON,
        value = when {
            takesTurns -> null
            assignee == null -> anyone
            else -> nameOf(member = assignee, userId = userId)
        },
        description = if (takesTurns && assignee != null) {
            turnsText(assignee = assignee, userId = userId, editing = editing)
        } else {
            null
        },
        trailing = if (takesTurns && assignee != null) {
            {
                TurnAvatars(
                    order = turnOrder(members = members, firstId = assignee.id),
                    userId = userId,
                )
            }
        } else {
            null
        },
        enabled = enabled,
    ) { onDismiss ->
        LoomMenuItem(
            modifier = Modifier.testTag("task_assignee_no_person"),
            text = anyone,
            selected = assignee == null,
            onClick = {
                onDismiss()
                onAssignee(null)
            },
        )
        members.forEach { member ->
            LoomMenuItem(
                modifier = Modifier.testTag("task_assignee_${member.name}"),
                text = nameOf(member = member, userId = userId),
                selected = member.id == assigneeId,
                onClick = {
                    onDismiss()
                    onAssignee(member.id)
                },
            )
        }
        if (repeats) {
            LoomDivider()
            LoomMenuItem(
                modifier = Modifier.testTag("task_take_turns"),
                text = stringResource(Res.string.task_take_turns),
                selected = takesTurns,
                onClick = {
                    onDismiss()
                    onTakesTurns(!takesTurns)
                },
            )
        }
    }
}

/** The people of a chore that goes round, whoever is first in front. */
@Composable
private fun TurnAvatars(order: List<MemberDomain>, userId: String) {
    val you = stringResource(Res.string.task_you_inline)
    val spoken = order.joinToString(stringResource(Res.string.task_turn_separator)) {
        if (it.id == userId) you else it.name
    }
    Row(
        modifier = Modifier.semantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(-TurnAvatarOverlap),
    ) {
        order.take(MOST_AVATARS).forEachIndexed { index, member ->
            Box(
                modifier = Modifier
                    .zIndex(-index.toFloat())
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, CircleShape)
                    .padding(TurnAvatarRing),
            ) {
                MemberAvatar(
                    memberId = member.id,
                    name = member.name,
                    picturePath = member.avatarPath,
                    size = TurnAvatarSize,
                )
            }
        }
    }
}

@Composable
private fun turnsText(assignee: MemberDomain, userId: String, editing: Boolean): String {
    val mine = assignee.id == userId
    return when {
        editing && mine -> stringResource(Res.string.task_turns_you_next)
        editing -> stringResource(Res.string.task_turns_next, assignee.name)
        mine -> stringResource(Res.string.task_turns_you_first)
        else -> stringResource(Res.string.task_turns_first, assignee.name)
    }
}

/** The household keeps one order; whoever is chosen starts it. */
private fun turnOrder(members: List<MemberDomain>, firstId: String): List<MemberDomain> {
    val order = TaskDomain.rotationFor(
        assigneeId = firstId,
        takesTurns = true,
        memberIds = members.map { it.id },
    )
    val start = order.indexOf(firstId)
    return (order.drop(start) + order.take(start))
        .mapNotNull { id -> members.firstOrNull { it.id == id } }
}

@Composable
internal fun nameOf(member: MemberDomain, userId: String): String =
    if (member.id == userId) stringResource(Res.string.task_you) else member.name
