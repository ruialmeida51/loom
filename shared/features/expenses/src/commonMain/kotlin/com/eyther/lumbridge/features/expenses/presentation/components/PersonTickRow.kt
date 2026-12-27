package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.isGuest
import com.eyther.lumbridge.features.household.domain.model.MemberDomain

/** Somebody to tick in or out, for a grouped card. The whole row is the control. */
@Composable
internal fun PersonTickRow(
    member: MemberDomain,
    checked: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("split_person_${member.name}")
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .padding(
                end = LoomSpacing.content,
                top = LoomSpacing.extraSmall,
                bottom = LoomSpacing.extraSmall,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        CheckCircle(checked = checked, onCheckedChange = null, muted = !enabled)
        MemberAvatar(
            memberId = member.id,
            name = member.name,
            picturePath = member.avatarPath,
        )
        NameWithGuestTag(
            modifier = Modifier.weight(1f),
            name = member.name,
            isGuest = member.isGuest,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
