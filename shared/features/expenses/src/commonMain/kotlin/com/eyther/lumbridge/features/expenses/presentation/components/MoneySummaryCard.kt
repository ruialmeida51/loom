package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSoftButton
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.drawing.Drawing
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.resources.calendarMonthText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_you_settled
import com.eyther.lumbridge.features.expenses.generated.resources.former_member
import com.eyther.lumbridge.features.expenses.generated.resources.money_month_spent
import com.eyther.lumbridge.features.expenses.generated.resources.people_more
import com.eyther.lumbridge.features.expenses.generated.resources.people_two
import com.eyther.lumbridge.features.expenses.generated.resources.see_balances
import com.eyther.lumbridge.features.expenses.generated.resources.settle_up
import com.eyther.lumbridge.features.expenses.generated.resources.ui_you_owe
import com.eyther.lumbridge.features.expenses.generated.resources.ui_you_re_owed
import com.eyther.lumbridge.features.expenses.presentation.model.BalanceSummaryUi
import com.eyther.lumbridge.features.expenses.presentation.model.MonthSpendingUi
import com.eyther.lumbridge.features.expenses.presentation.model.SuggestedRepaymentUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private val PiggyWidth = 96.dp
private val SmallAvatarSize = 24.dp
private const val NAMED_PEOPLE = 2

/** Where the reader stands in the chosen account, with whom, and the two ways on from there. */
@Composable
internal fun MoneySummaryCard(
    balance: BalanceSummaryUi,
    repayments: ImmutableList<SuggestedRepaymentUi>,
    canSettleUp: Boolean,
    month: MonthSpendingUi?,
    onSettleUp: () -> Unit,
    onBalances: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().testTag("money_summary"),
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.tone(LoomTone.MINT).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
                ) {
                    OwnBalance(balance = balance)
                    if (repayments.isNotEmpty()) Counterparties(repayments = repayments)
                }
                Drawing(modifier = Modifier.width(PiggyWidth), drawing = LoomDrawing.PIGGY)
            }
            month?.let {
                Text(
                    modifier = Modifier.testTag("month_spending"),
                    text = stringResource(
                        Res.string.money_month_spent,
                        it.total,
                        calendarMonthText(it.month),
                        it.ownShare,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Row(
                modifier = Modifier.padding(top = LoomSpacing.extraSmall),
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                if (canSettleUp)
                    LoomButton(
                        modifier = Modifier.weight(1f).testTag("settle_up"),
                        text = stringResource(Res.string.settle_up),
                        onClick = onSettleUp,
                        compact = true,
                    )
                LoomSoftButton(
                    modifier = Modifier.weight(1f).testTag("see_balances"),
                    text = stringResource(Res.string.see_balances),
                    onClick = onBalances,
                    compact = true,
                )
            }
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

@Composable
private fun Counterparties(repayments: ImmutableList<SuggestedRepaymentUi>) {
    val former = stringResource(Res.string.former_member)
    val names = repayments.map { it.counterpartyName ?: former }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        repayments.take(NAMED_PEOPLE).forEach { repayment ->
            MemberAvatar(
                memberId = repayment.counterpartyId,
                name = repayment.counterpartyName.orEmpty(),
                picturePath = repayment.counterpartyAvatarPath,
                size = SmallAvatarSize,
            )
        }
        Text(
            modifier = Modifier.padding(start = LoomSpacing.extraSmall),
            text = when (names.size) {
                1 -> names[0]
                2 -> stringResource(Res.string.people_two, names[0], names[1])
                else -> stringResource(
                    Res.string.people_more,
                    names[0],
                    names[1],
                    names.size - NAMED_PEOPLE,
                )
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
