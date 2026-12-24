package com.eyther.lumbridge.features.expenses.presentation.components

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
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.bills_explained
import com.eyther.lumbridge.features.expenses.generated.resources.bills_monthly_total
import com.eyther.lumbridge.features.expenses.generated.resources.ui_no_recurring_expenses_yet
import com.eyther.lumbridge.features.expenses.generated.resources.ui_rent_internet_and_subscriptions_can_live_here
import com.eyther.lumbridge.features.expenses.generated.resources.ui_resuming_schedules_the_next_future_entry_paused_months_are
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpensesState
import org.jetbrains.compose.resources.stringResource

/** The bills of the account on Money, the next one first, for the page's own list. */
internal fun LazyListScope.billsSection(
    bills: RecurringExpensesState,
    onEdit: (recurringExpense: RecurringExpenseDomain) -> Unit,
    onDeleteRequested: (recurringExpense: RecurringExpenseDomain) -> Unit,
    onControl: (
        recurringExpense: RecurringExpenseDomain,
        action: RecurringExpenseActionDomain,
    ) -> Unit,
) {
    if (bills.loading) {
        item(key = "bills_loading") { LoadingCard() }
        return
    }
    if (bills.showEmpty)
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
    if (bills.monthlyTotal != null)
        item(key = "bills_total") {
            QuietText(
                modifier = Modifier.testTag("bills_monthly_total"),
                text = stringResource(
                    Res.string.bills_monthly_total,
                    bills.monthlyTotal,
                    bills.monthlyPart,
                ),
            )
        }
    itemsIndexed(bills.rows, key = { _, row -> "bill-${row.rule.id}" }) { index, row ->
        BillRow(
            row = row,
            first = index == 0,
            last = index == bills.rows.lastIndex,
            busy = bills.busy,
            onEdit = onEdit,
            onDeleteRequested = onDeleteRequested,
            onControl = onControl,
        )
    }
    if (bills.rows.isNotEmpty())
        item(key = "bills_explained") {
            QuietText(text = stringResource(Res.string.bills_explained))
        }
    if (bills.rows.any { it.isPaused })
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
