package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.split_change
import com.eyther.lumbridge.features.expenses.generated.resources.split_each
import com.eyther.lumbridge.features.expenses.generated.resources.split_participant_count
import com.eyther.lumbridge.features.expenses.presentation.components.PersonChips
import com.eyther.lumbridge.features.expenses.presentation.mapper.splitMethodTitle
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * How the cost is shared. An equal split is right here: tapping a person adds or removes them.
 * Change opens the split sheet for uneven splits, kept apart from the people so it is easy to
 * find and hard to hit by accident.
 */
@Composable
internal fun ExpenseSplitSection(
    members: List<MemberDomain>,
    split: ExpenseSplitSelectionDomain,
    share: String?,
    enabled: Boolean,
    onToggle: (memberId: String) -> Unit,
    onChange: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEqual = split.method == ExpenseSplitMethodDomain.EQUAL
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = splitMethodTitle(split.method),
                    style = MaterialTheme.typography.titleSmall,
                )
                val detail = if (isEqual) {
                    share?.let { stringResource(Res.string.split_each, it) }
                } else {
                    pluralStringResource(
                        Res.plurals.split_participant_count,
                        split.participants.size,
                        split.participants.size,
                    )
                }
                detail?.let {
                    Text(
                        modifier = Modifier.testTag("split_each"),
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            LoomTonalButton(
                modifier = Modifier.testTag("split_method_pill"),
                text = stringResource(Res.string.split_change),
                onClick = onChange,
                enabled = enabled,
                compact = true,
            )
        }
        if (isEqual)
            PersonChips(
                members = members,
                selected = split.participants,
                enabled = { enabled },
                onToggle = onToggle,
            )
    }
}
