package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.MenuRow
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
    if (canChoose)
        MenuRow(
            modifier = modifier,
            title = accountLabel(account),
            tag = "expense_account_picker",
            description = stringResource(Res.string.detail_account),
            glyph = account.glyph(),
        ) { onDismiss ->
            accounts.forEach { choice ->
                LoomMenuItem(
                    modifier = Modifier.testTag("expense_account_${choice.name}"),
                    text = accountLabel(choice),
                    selected = choice.id == account.id,
                    onClick = {
                        onDismiss()
                        onSelected(choice.id)
                    },
                )
            }
        }
    else
        DetailRow(
            modifier = modifier.testTag("expense_account_picker"),
            title = accountLabel(account),
            description = stringResource(Res.string.detail_account),
            leading = { IconTile(glyph = account.glyph()) },
        )
}
