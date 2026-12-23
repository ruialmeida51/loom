package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.AddPill
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.components.bleedHorizontally
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.account_new_short
import com.eyther.lumbridge.features.expenses.presentation.mapper.accountLabel
import com.eyther.lumbridge.features.expenses.presentation.mapper.glyph
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** One pill per open account, scrolling edge to edge. "+ New" ends the row. */
@Composable
internal fun ExpenseAccountChips(
    accounts: ImmutableList<ExpenseAccountDomain>,
    selected: ExpenseAccountDomain?,
    onSelect: (accountId: String) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // An archived account being viewed keeps its pill so the selection stays visible.
    val shown = if (selected != null && accounts.none { it.id == selected.id }) {
        accounts + selected
    } else {
        accounts
    }
    Row(
        modifier = modifier
            .bleedHorizontally(LoomSpacing.content)
            .horizontalScroll(rememberScrollState())
            .padding(
                start = LoomSpacing.content,
                end = LoomSpacing.content,
                top = 6.dp,
                bottom = 4.dp,
            )
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        shown.forEach { account ->
            val isSelected = account.id == selected?.id
            val label = accountLabel(account)
            // A chip only selects; the page's ⋮ holds what can be done with the selection.
            PillChip(
                modifier = if (isSelected) {
                    Modifier.testTag("expense_accounts")
                } else {
                    Modifier.testTag("account_chip_${account.name}")
                },
                text = label,
                selected = isSelected,
                leadingGlyph = account.glyph(),
                onClick = { if (!isSelected) onSelect(account.id) },
            )
        }
        AddPill(
            modifier = Modifier.testTag("expense_new_account"),
            label = stringResource(Res.string.account_new_short),
            onClick = onCreate,
        )
    }
}