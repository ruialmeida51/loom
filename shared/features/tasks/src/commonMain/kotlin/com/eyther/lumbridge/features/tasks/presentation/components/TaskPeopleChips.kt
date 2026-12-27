package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_anyone
import com.eyther.lumbridge.features.tasks.generated.resources.task_who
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
        GroupHeading(text = stringResource(Res.string.task_who))
        PersonPills(
            noPersonLabel = stringResource(Res.string.task_anyone),
            members = members,
            userId = userId,
            selectedId = assigneeId,
            tag = "task_assignee",
            enabled = enabled,
            onPerson = onAssignee,
        )
    }
}
