package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.DrawnEmptyState
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.generated.resources.bills_explained
import com.eyther.lumbridge.features.expenses.generated.resources.bills_monthly_total
import com.eyther.lumbridge.features.expenses.generated.resources.bills_not_loaded
import com.eyther.lumbridge.features.expenses.generated.resources.ui_no_recurring_expenses_yet
import com.eyther.lumbridge.features.expenses.generated.resources.ui_rent_internet_and_subscriptions_can_live_here
import com.eyther.lumbridge.features.expenses.generated.resources.ui_resuming_schedules_the_next_future_entry_paused_months_are
import com.eyther.lumbridge.features.expenses.presentation.model.RecurringExpenseUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** The bills of the account on Money, the next one first, for the page's own list. */
internal fun LazyListScope.billsSection(
    rows: ImmutableList<RecurringExpenseUi>,
    loading: Boolean,
    showsEmpty: Boolean,
    showsLoadFailed: Boolean,
    monthlyTotal: String?,
    ownShare: String,
    hasPausedBills: Boolean,
    busy: Boolean,
    onRetry: () -> Unit,
    onEdit: (bill: RecurringExpenseDomain) -> Unit,
    onDeleteRequested: (bill: RecurringExpenseDomain) -> Unit,
    onControl: (
        bill: RecurringExpenseDomain,
        action: RecurringExpenseActionDomain,
    ) -> Unit,
) {
    if (loading) {
        item(key = "bills_loading") { LoadingCard() }
        return
    }
    if (showsLoadFailed)
        item(key = "bills_failed") {
            Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
                QuietText(text = stringResource(Res.string.bills_not_loaded))
                LoomSecondaryButton(
                    modifier = Modifier.testTag("bills_retry"),
                    text = stringResource(Res.string.balance_retry),
                    onClick = onRetry,
                )
            }
        }
    if (showsEmpty)
        item(key = "bills_empty") {
            DrawnEmptyState(
                drawing = LoomDrawing.PIGGY,
                tone = LoomTone.SKY,
                title = stringResource(Res.string.ui_no_recurring_expenses_yet),
                description = stringResource(
                    Res.string.ui_rent_internet_and_subscriptions_can_live_here,
                ),
            )
        }
    if (monthlyTotal != null)
        item(key = "bills_total") {
            QuietText(
                modifier = Modifier.testTag("bills_monthly_total"),
                text = stringResource(
                    Res.string.bills_monthly_total,
                    monthlyTotal,
                    ownShare,
                ),
            )
        }
    itemsIndexed(rows, key = { _, row -> "bill-${row.bill.id}" }) { index, row ->
        BillRow(
            row = row,
            first = index == 0,
            last = index == rows.lastIndex,
            busy = busy,
            onEdit = onEdit,
            onDeleteRequested = onDeleteRequested,
            onControl = onControl,
        )
    }
    if (rows.isNotEmpty())
        item(key = "bills_explained") {
            QuietText(text = stringResource(Res.string.bills_explained))
        }
    if (hasPausedBills)
        item(key = "bills_paused") {
            QuietText(
                text = stringResource(
                    Res.string.ui_resuming_schedules_the_next_future_entry_paused_months_are,
                ),
            )
        }
}

@Composable
private fun QuietText(text: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier.padding(horizontal = LoomSpacing.small),
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
