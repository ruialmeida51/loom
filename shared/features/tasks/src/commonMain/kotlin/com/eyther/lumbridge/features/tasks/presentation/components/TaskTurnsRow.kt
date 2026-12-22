package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_take_turns
import com.eyther.lumbridge.features.tasks.generated.resources.task_take_turns_needs_person
import com.eyther.lumbridge.features.tasks.generated.resources.task_take_turns_needs_repeat
import com.eyther.lumbridge.features.tasks.generated.resources.task_turn_separator
import com.eyther.lumbridge.features.tasks.generated.resources.task_you_inline
import org.jetbrains.compose.resources.stringResource

/**
 * Whether a repeating chore goes round everyone, with the order spelled out. [canTakeTurns] is
 * false until it repeats and someone is chosen to start.
 */
@Composable
internal fun TaskTurnsRow(
    members: List<MemberDomain>,
    userId: String,
    assigneeId: String?,
    takesTurns: Boolean,
    canTakeTurns: Boolean,
    repeats: Boolean,
    enabled: Boolean,
    onTakesTurns: (enabled: Boolean) -> Unit,
) {
    SwitchRow(
        modifier = Modifier.testTag("task_take_turns"),
        title = stringResource(Res.string.task_take_turns),
        description = when {
            !repeats -> stringResource(Res.string.task_take_turns_needs_repeat)
            assigneeId == null -> stringResource(Res.string.task_take_turns_needs_person)
            else -> turnOrderText(members = members, userId = userId, firstId = assigneeId)
        },
        checked = takesTurns && canTakeTurns,
        enabled = enabled && canTakeTurns,
        onCheckedChange = onTakesTurns,
    )
}

@Composable
private fun turnOrderText(members: List<MemberDomain>, userId: String, firstId: String): String {
    val you = stringResource(Res.string.task_you_inline)
    val order = TaskDomain.rotationFor(
        assigneeId = firstId,
        takesTurns = true,
        memberIds = members.map { it.id },
    )
    // The household keeps one order; whoever is chosen starts it.
    val start = order.indexOf(firstId).coerceAtLeast(0)
    return (order.drop(start) + order.take(start))
        .mapNotNull { id -> members.firstOrNull { it.id == id } }
        .joinToString(separator = stringResource(Res.string.task_turn_separator)) {
            if (it.id == userId) you else it.name
        }
        .replaceFirstChar { it.uppercase() }
}
