package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ActionFab
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.DrawnEmptyState
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseStatusDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.bill_add
import com.eyther.lumbridge.features.expenses.generated.resources.bills_explained
import com.eyther.lumbridge.features.expenses.generated.resources.bills_monthly_total
import com.eyther.lumbridge.features.expenses.generated.resources.detail_delete
import com.eyther.lumbridge.features.expenses.generated.resources.history_edit
import com.eyther.lumbridge.features.expenses.generated.resources.ui_cancelled
import com.eyther.lumbridge.features.expenses.generated.resources.ui_no_recurring_expenses_yet
import com.eyther.lumbridge.features.expenses.generated.resources.ui_pause
import com.eyther.lumbridge.features.expenses.generated.resources.ui_paused
import com.eyther.lumbridge.features.expenses.generated.resources.ui_refresh_and_retry
import com.eyther.lumbridge.features.expenses.generated.resources.ui_rent_internet_and_subscriptions_can_live_here
import com.eyther.lumbridge.features.expenses.generated.resources.ui_resume
import com.eyther.lumbridge.features.expenses.generated.resources.ui_resuming_schedules_the_next_future_entry_paused_months_are
import com.eyther.lumbridge.features.expenses.presentation.mapper.paysText
import com.eyther.lumbridge.features.expenses.presentation.mapper.toGlyph
import com.eyther.lumbridge.features.expenses.presentation.model.RecurringExpenseUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpensesScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private val BillTileSize = 44.dp

@Composable
fun RecurringExpensesScreen(
    viewModel: RecurringExpensesScreenViewModelContract,
    onEdit: (recurringExpense: RecurringExpenseDomain) -> Unit,
    onCreate: (accountId: String) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRetry,
        floatingActionButton = {
            state.newBillAccountId?.let { accountId ->
                ActionFab(
                    modifier = Modifier.testTag("new_recurring_bill"),
                    text = stringResource(Res.string.bill_add),
                    onClick = { onCreate(accountId) },
                )
            }
        },
    ) {
        InnerRecurringExpensesScreen(
            rules = state.rows,
            monthlyTotal = state.monthlyTotal,
            showEmpty = state.showEmpty,
            loading = state.loading,
            busy = state.busy,
            error = state.displayError,
            onEdit = onEdit,
            onDeleteRequested = viewModel::onDeleteRequested,
            onControl = viewModel::onControlSchedule,
            onRetry = viewModel::onRetry,
            onDismiss = viewModel::onDismissError,
        )
    }
    state.deletionConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            confirmationTag = "confirm_delete_recurring",
            error = state.error,
            onConfirm = viewModel::onDeleteConfirmed,
            onDismiss = viewModel::onDeleteDismissed,
        )
    }
}

@Composable
private fun InnerRecurringExpensesScreen(
    rules: ImmutableList<RecurringExpenseUi>,
    monthlyTotal: String?,
    showEmpty: Boolean,
    loading: Boolean,
    busy: Boolean,
    error: TextResource?,
    onEdit: (recurringExpense: RecurringExpenseDomain) -> Unit,
    onDeleteRequested: (recurringExpense: RecurringExpenseDomain) -> Unit,
    onControl: (
        recurringExpense: RecurringExpenseDomain,
        action: RecurringExpenseActionDomain,
    ) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().testTag("recurring_content"),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        contentPadding = rootContentPadding(bottom = FloatingActionContentPadding),
    ) {
        if (!loading && !showEmpty)
            item(key = "summary") { BillsSummaryCard(monthlyTotal = monthlyTotal) }
        error?.let { message ->
            item(key = "error") {
                RetryNotice(
                    message = message,
                    onRetry = onRetry,
                    onDismiss = onDismiss,
                    retryText = stringResource(Res.string.ui_refresh_and_retry),
                )
            }
        }
        if (loading) item { LoadingCard() }
        if (showEmpty && !loading)
            item {
                DrawnEmptyState(
                    drawing = LoomDrawing.PIGGY,
                    tone = LoomTone.SKY,
                    title = stringResource(Res.string.ui_no_recurring_expenses_yet),
                    description = stringResource(
                        Res.string.ui_rent_internet_and_subscriptions_can_live_here,
                    ),
                )
            }
        if (!loading)
            itemsIndexed(rules, key = { _, row -> row.rule.id }) { index, row ->
                RecurringBillRow(
                    row = row,
                    first = index == 0,
                    last = index == rules.lastIndex,
                    busy = busy,
                    onEdit = onEdit,
                    onDeleteRequested = onDeleteRequested,
                    onControl = onControl,
                )
            }
        if (!loading && rules.any { it.isPaused })
            item(key = "paused_hint") {
                Text(
                    modifier = Modifier.padding(LoomSpacing.small),
                    text = stringResource(
                        Res.string.ui_resuming_schedules_the_next_future_entry_paused_months_are,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
    }
}

@Composable
private fun BillsSummaryCard(monthlyTotal: String?) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(bottom = LoomSpacing.medium),
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.tone(LoomTone.SKY).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        ) {
            monthlyTotal?.let {
                Text(
                    modifier = Modifier.testTag("bills_monthly_total"),
                    text = stringResource(Res.string.bills_monthly_total, it),
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
            Text(
                text = stringResource(Res.string.bills_explained),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** One bill: who pays, what it costs and when it comes next. Tapping it edits it. */
@Composable
private fun RecurringBillRow(
    row: RecurringExpenseUi,
    first: Boolean,
    last: Boolean,
    busy: Boolean,
    onEdit: (recurringExpense: RecurringExpenseDomain) -> Unit,
    onDeleteRequested: (recurringExpense: RecurringExpenseDomain) -> Unit,
    onControl: (
        recurringExpense: RecurringExpenseDomain,
        action: RecurringExpenseActionDomain,
    ) -> Unit,
) {
    val rule = row.rule
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .cardSegment(first = first, last = last)
            .testTag("recurring_bill_${rule.title}")
            .clickable(enabled = row.canManage && !busy, onClick = { onEdit(rule) })
            .padding(
                start = LoomSpacing.content,
                end = if (row.canDelete) LoomSpacing.extraSmall else LoomSpacing.content,
                top = LoomSpacing.medium,
                bottom = LoomSpacing.medium,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        IconTile(glyph = rule.category.toGlyph(), size = BillTileSize, tone = LoomTone.SKY)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rule.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = when (rule.status) {
                    RecurringExpenseStatusDomain.ACTIVE ->
                        paysText(name = row.payerName, isYou = row.isPayerCurrentUser)
                    RecurringExpenseStatusDomain.PAUSED -> stringResource(Res.string.ui_paused)
                    RecurringExpenseStatusDomain.CANCELLED ->
                        stringResource(Res.string.ui_cancelled)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = row.amount, style = MaterialTheme.typography.titleMedium)
            if (rule.active)
                Text(
                    modifier = Modifier.testTag("recurring_next_${rule.title}"),
                    text = calendarDateText(day = row.nextOn.day, month = row.nextOn.month),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
        }
        if (row.canDelete)
            ActionMenu(
                modifier = Modifier.testTag("recurring_actions_${rule.title}"),
                items = buildList {
                    if (row.canManage) {
                        add(
                            ActionMenuItem(
                                text = TextResource.Resource(Res.string.history_edit),
                                onClick = { onEdit(rule) },
                                enabled = !busy,
                            ),
                        )
                        add(
                            ActionMenuItem(
                                text = TextResource.Resource(
                                    if (rule.active) Res.string.ui_pause
                                    else Res.string.ui_resume,
                                ),
                                onClick = { onControl(rule, row.toggleAction) },
                                enabled = !busy,
                            ),
                        )
                    }
                    add(
                        ActionMenuItem(
                            text = TextResource.Resource(Res.string.detail_delete),
                            onClick = { onDeleteRequested(rule) },
                            enabled = !busy,
                            destructive = true,
                        ),
                    )
                },
            )
    }
}
