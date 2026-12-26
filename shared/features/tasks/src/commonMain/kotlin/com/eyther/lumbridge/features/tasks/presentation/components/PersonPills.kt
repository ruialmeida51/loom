package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.eyther.lumbridge.core.presentation.components.PillRow
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.PersonChip
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_you
import org.jetbrains.compose.resources.stringResource

/** One of [members], or no person, which [noPersonLabel] names: everyone, or anyone. */
@Composable
internal fun PersonPills(
    noPersonLabel: String,
    members: List<MemberDomain>,
    userId: String,
    selectedId: String?,
    tag: String,
    onPerson: (memberId: String?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    PillRow(modifier = modifier) {
        PersonChip(
            modifier = Modifier.testTag("${tag}_no_person"),
            name = noPersonLabel,
            member = null,
            selected = selectedId == null,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = { onPerson(null) },
        )
        members.forEach { member ->
            PersonChip(
                modifier = Modifier.testTag("${tag}_${member.name}"),
                name = if (member.id == userId) stringResource(Res.string.task_you)
                else member.name,
                member = member,
                selected = selectedId == member.id,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = { onPerson(member.id) },
            )
        }
    }
}
