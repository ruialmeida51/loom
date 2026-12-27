package com.eyther.lumbridge.features.household.presentation.components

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.MemberDomain

private val PersonAvatarSize = 40.dp

/**
 * Somebody to tick in or out, for a grouped card; `MemberPickerRow` picks just one. The whole row
 * is the control. [tag] follows the name, such as Guest for people outside the household.
 */
@Composable
fun MemberTickRow(
    member: MemberDomain,
    checked: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    name: String = member.name,
    tag: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            // The circle's own touch target brings it to the card's inner edge.
            .padding(
                start = LoomSpacing.extraSmall,
                top = LoomSpacing.extraSmall,
                end = LoomSpacing.content,
                bottom = LoomSpacing.extraSmall,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        CheckCircle(checked = checked, onCheckedChange = null, enabled = enabled, muted = false)
        MemberAvatar(
            memberId = member.id,
            name = member.name,
            picturePath = member.avatarPath,
            size = PersonAvatarSize,
        )
        Text(
            modifier = Modifier.weight(1f, fill = false),
            text = name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        tag()
    }
}
