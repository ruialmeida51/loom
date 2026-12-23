package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.isGuest
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.guest_tag
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import org.jetbrains.compose.resources.stringResource

private val ChipAvatarSize = 24.dp

/** People to tap in or out. Those in are outlined and coloured; those left out fade. */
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
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        members.forEach { member ->
            val isIn = member.id in selected
            FilterChip(
                modifier = Modifier.testTag("split_person_${member.name}"),
                selected = isIn,
                onClick = { onToggle(member.id) },
                enabled = enabled(member),
                shape = CircleShape,
                border = BorderStroke(
                    width = if (isIn) 1.5.dp else 1.dp,
                    color = if (isIn) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                ),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    disabledSelectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                leadingIcon = {
                    MemberAvatar(
                        modifier = Modifier.alpha(if (isIn) 1f else 0.4f),
                        memberId = member.id,
                        name = member.name,
                        picturePath = member.avatarPath,
                        size = ChipAvatarSize,
                    )
                },
                label = {
                    Text(if (member.isGuest) "${member.name} · $guest" else member.name)
                },
            )
        }
    }
}
