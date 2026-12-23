package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenu
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.detail_account
import com.eyther.lumbridge.features.expenses.presentation.mapper.accountLabel
import com.eyther.lumbridge.features.expenses.presentation.mapper.glyph
import org.jetbrains.compose.resources.stringResource

/**
 * Names the account an expense goes to, so an expense started from Home never lands somewhere
 * unexpected. When [canChoose], tapping it lists the other accounts.
 */
@Composable
internal fun ExpenseAccountPickerRow(
    account: ExpenseAccountDomain,
    accounts: List<ExpenseAccountDomain>,
    canChoose: Boolean,
    onSelected: (accountId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    NavigationRow(
        modifier = modifier.testTag("expense_account_picker"),
        title = accountLabel(account),
        description = stringResource(Res.string.detail_account),
        glyph = account.glyph(),
        onClick = { expanded = true },
        enabled = canChoose,
        trailingContent = if (!canChoose) {
            ({})
        } else {
            {
                Box {
                    LoomIcon(glyph = Glyph.CHEVRON_DOWN, decorative = true)
                    LoomMenu(
                        expanded = expanded,
                        onDismiss = { expanded = false },
                    ) {
                        accounts.forEach { choice ->
                            LoomMenuItem(
                                modifier = Modifier.testTag("expense_account_${choice.name}"),
                                text = accountLabel(choice),
                                selected = choice.id == account.id,
                                onClick = {
                                    expanded = false
                                    onSelected(choice.id)
                                },
                            )
                        }
                    }
                }
            }
        },
    )
}
