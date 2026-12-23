package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.eyther.lumbridge.core.presentation.components.GroupLabel
import com.eyther.lumbridge.core.presentation.components.PillRow
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.PersonChip
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_anyone
import com.eyther.lumbridge.features.tasks.generated.resources.task_who
import com.eyther.lumbridge.features.tasks.generated.resources.task_you
import org.jetbrains.compose.resources.stringResource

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
        GroupLabel(text = stringResource(Res.string.task_who))
        PillRow {
            PersonChip(
                modifier = Modifier.testTag("task_assignee_anyone"),
                name = stringResource(Res.string.task_anyone),
                member = null,
                selected = assigneeId == null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = { onAssignee(null) },
            )
            members.forEach { member ->
                PersonChip(
                    modifier = Modifier.testTag("task_assignee_${member.name}"),
                    name = if (member.id == userId) stringResource(Res.string.task_you)
                    else member.name,
                    member = member,
                    selected = assigneeId == member.id,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = { onAssignee(member.id) },
                )
            }
        }
    }
}
