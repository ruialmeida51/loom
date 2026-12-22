package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.isGuest
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.form_split
import com.eyther.lumbridge.features.expenses.generated.resources.guest_tag
import com.eyther.lumbridge.features.expenses.generated.resources.split_each
import com.eyther.lumbridge.features.expenses.generated.resources.split_equally
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import org.jetbrains.compose.resources.stringResource

/**
 * The common split, right on the form: everyone selected pays the same, and tapping a person adds
 * or removes them. The "Equally" selector in the header opens the split sheet for uneven splits,
 * kept apart from the people so it is easy to find and hard to hit by accident.
 */
@Composable
internal fun SplitBetweenSection(
    members: List<MemberDomain>,
    selected: Set<String>,
    share: String?,
    enabled: Boolean,
    onToggle: (memberId: String) -> Unit,
    onChangeMethod: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LoomSpacing.content, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(Res.string.form_split),
                    style = MaterialTheme.typography.titleSmall,
                )
                share?.let {
                    Text(
                        modifier = Modifier.testTag("split_each"),
                        text = stringResource(Res.string.split_each, it),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            SplitMethodPill(enabled = enabled, onClick = onChangeMethod)
        }
        val guest = stringResource(Res.string.guest_tag)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        ) {
            members.forEach { member ->
                val isIn = member.id in selected
                FilterChip(
                    modifier = Modifier.testTag("split_person_${member.name}"),
                    selected = isIn,
                    onClick = { onToggle(member.id) },
                    enabled = enabled,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    // People left out fade, so who shares the cost reads at a glance.
                    leadingIcon = {
                        MemberAvatar(
                            modifier = Modifier.size(20.dp).alpha(if (isIn) 1f else 0.4f),
                            memberId = member.id,
                            name = member.name,
                            picturePath = member.avatarPath,
                        )
                    },
                    trailingIcon = if (isIn) {
                        {
                            LoomIcon(
                                modifier = Modifier.size(16.dp),
                                glyph = Glyph.CHECK,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                decorative = true,
                            )
                        }
                    } else {
                        null
                    },
                    label = {
                        Text(if (member.isGuest) "${member.name} · $guest" else member.name)
                    },
                )
            }
        }
    }
}

/** A tonal pill naming the current split, with a caret: tap it to split another way. */
@Composable
private fun SplitMethodPill(enabled: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.heightIn(min = 40.dp).testTag("split_method_pill"),
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                stringResource(Res.string.split_equally),
                style = MaterialTheme.typography.labelLarge,
            )
            LoomIcon(
                modifier = Modifier.size(16.dp),
                glyph = Glyph.CHEVRON_DOWN,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                decorative = true,
            )
        }
    }
}
