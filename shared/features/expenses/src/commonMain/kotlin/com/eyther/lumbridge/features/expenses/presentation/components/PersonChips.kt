package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.isGuest
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.guest_tag
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.PersonChip
import org.jetbrains.compose.resources.stringResource

/** People to tap in or out. Those in are outlined and coloured. */
@Composable
internal fun PersonChips(
    members: List<MemberDomain>,
    selected: Set<String>,
    enabled: (member: MemberDomain) -> Boolean,
    onToggle: (memberId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val guest = stringResource(Res.string.guest_tag)
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        members.forEach { member ->
            PersonChip(
                modifier = Modifier.testTag("split_person_${member.name}"),
                name = if (member.isGuest) "${member.name}, $guest" else member.name,
                member = member,
                selected = member.id in selected,
                role = Role.Checkbox,
                enabled = enabled(member),
                onClick = { onToggle(member.id) },
            )
        }
    }
}
