package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_you_settled
import com.eyther.lumbridge.features.expenses.generated.resources.see_balances
import com.eyther.lumbridge.features.expenses.generated.resources.settle_up
import com.eyther.lumbridge.features.expenses.generated.resources.ui_you_owe
import com.eyther.lumbridge.features.expenses.generated.resources.ui_you_re_owed
import com.eyther.lumbridge.features.expenses.presentation.model.BalanceSummaryUi
import org.jetbrains.compose.resources.stringResource

/**
 * Where the reader stands in the chosen account. The card opens everyone's balances, and Settle up
 * drops below the amount when both do not fit side by side.
 */
@Composable
internal fun MoneySummaryCard(
    balance: BalanceSummaryUi,
    canSettleUp: Boolean,
    onSettleUp: () -> Unit,
    onBalances: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.tone(LoomTone.MINT).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        FlowRow(
            modifier = Modifier
                .testTag("see_balances")
                .clickable(
                    onClickLabel = stringResource(Res.string.see_balances),
                    role = Role.Button,
                    onClick = onBalances,
                )
                .padding(LoomSpacing.content),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            OwnBalance(modifier = Modifier.padding(end = LoomSpacing.medium), balance = balance)
            if (canSettleUp)
                LoomButton(
                    modifier = Modifier.testTag("settle_up"),
                    text = stringResource(Res.string.settle_up),
                    onClick = onSettleUp,
                )
        }
    }
}

/** The reader's own balance in words and money; the words carry what the colour means. */
@Composable
internal fun OwnBalance(balance: BalanceSummaryUi, modifier: Modifier = Modifier) {
    if (balance.isSettled)
        Text(
            modifier = modifier.testTag("own_balance"),
            text = stringResource(Res.string.balance_you_settled),
            style = MaterialTheme.typography.headlineSmall,
        )
    else
        Column(modifier = modifier) {
            Text(
                text = stringResource(
                    if (balance.isOwed) Res.string.ui_you_re_owed else Res.string.ui_you_owe,
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                modifier = Modifier.testTag("own_balance"),
                text = balance.amount,
                style = MaterialTheme.typography.displayMedium,
                color = if (balance.isOwed) {
                    LoomColors.positive
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
        }
}
