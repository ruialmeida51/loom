package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_who_loves
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_you
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.MemberTickRow
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import org.jetbrains.compose.resources.stringResource

/** Everyone at home, ticked for whoever loves the meal. */
@Composable
internal fun LovedByRows(
    members: ImmutableList<MemberDomain>,
    userId: String,
    lovedBy: ImmutableSet<String>,
    enabled: Boolean,
    onToggle: (memberId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    TitledGroup(modifier = modifier, title = stringResource(Res.string.dinner_who_loves)) {
        GroupedSurface {
            members.forEachIndexed { index, member ->
                if (index > 0) LoomDivider()
                MemberTickRow(
                    modifier = Modifier.testTag("loves_${member.name}"),
                    member = member,
                    name = if (member.id == userId) stringResource(Res.string.dinner_you)
                    else member.name,
                    checked = member.id in lovedBy,
                    enabled = enabled,
                    onToggle = { onToggle(member.id) },
                )
            }
        }
    }
}
