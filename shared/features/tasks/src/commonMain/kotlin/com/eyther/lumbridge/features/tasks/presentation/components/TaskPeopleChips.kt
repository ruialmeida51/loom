package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_anyone
import com.eyther.lumbridge.features.tasks.generated.resources.task_who
import com.eyther.lumbridge.features.tasks.generated.resources.task_you
import org.jetbrains.compose.resources.stringResource

private val ChipAvatarSize = 28.dp

/** Who does a new chore: anyone, or one person. */
@Composable
internal fun TaskPeopleChips(
    members: List<MemberDomain>,
    userId: String,
    assigneeId: String?,
    enabled: Boolean,
    onAssignee: (memberId: String?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        TaskFieldLabel(stringResource(Res.string.task_who))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            PillChip(
                modifier = Modifier.testTag("task_assignee_anyone"),
                text = stringResource(Res.string.task_anyone),
                selected = assigneeId == null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = { onAssignee(null) },
            )
            members.forEach { member ->
                PillChip(
                    modifier = Modifier.testTag("task_assignee_${member.name}"),
                    text = if (member.id == userId) stringResource(Res.string.task_you)
                    else member.name,
                    leading = {
                        MemberAvatar(
                            memberId = member.id,
                            name = member.name,
                            picturePath = member.avatarPath,
                            size = ChipAvatarSize,
                        )
                    },
                    selected = assigneeId == member.id,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = { onAssignee(member.id) },
                )
            }
        }
    }
}
