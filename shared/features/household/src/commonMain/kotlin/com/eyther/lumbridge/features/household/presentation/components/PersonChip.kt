package com.eyther.lumbridge.features.household.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.MemberDomain

private val ChipHeight = 44.dp
private val ChipAvatarSize = 30.dp
private val ChipOutline = 2.dp

/**
 * One person to pick or leave out, with their picture. [role] says whether picking one drops the
 * others. A null [member] is a choice that names nobody, such as Anyone.
 */
@Composable
fun PersonChip(
    name: String,
    member: MemberDomain?,
    selected: Boolean,
    role: Role,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .heightIn(min = ChipHeight)
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerLow,
            )
            .border(
                width = ChipOutline,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = CircleShape,
            )
            .selectable(selected = selected, enabled = enabled, role = role, onClick = onClick)
            .padding(start = if (member == null) 14.dp else 7.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        member?.let {
            MemberAvatar(
                memberId = it.id,
                name = it.name,
                picturePath = it.avatarPath,
                size = ChipAvatarSize,
            )
        }
        Text(text = name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}
