package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_who_loves
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_you
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import org.jetbrains.compose.resources.stringResource

private val PersonAvatarSize = 40.dp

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
                LovedByRow(
                    member = member,
                    name = if (member.id == userId) stringResource(Res.string.dinner_you)
                    else member.name,
                    loves = member.id in lovedBy,
                    enabled = enabled,
                    onToggle = { onToggle(member.id) },
                )
            }
        }
    }
}

@Composable
private fun LovedByRow(
    member: MemberDomain,
    name: String,
    loves: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = loves,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .testTag("loves_${member.name}")
            // The circle brings its own room at the end.
            .padding(
                start = LoomSpacing.content,
                top = LoomSpacing.extraSmall,
                end = LoomSpacing.extraSmall,
                bottom = LoomSpacing.extraSmall,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        MemberAvatar(
            memberId = member.id,
            name = member.name,
            picturePath = member.avatarPath,
            size = PersonAvatarSize,
        )
        Text(
            modifier = Modifier.weight(1f),
            text = name,
            style = MaterialTheme.typography.titleMedium,
        )
        CheckCircle(checked = loves, onCheckedChange = null, enabled = enabled, muted = false)
    }
}
