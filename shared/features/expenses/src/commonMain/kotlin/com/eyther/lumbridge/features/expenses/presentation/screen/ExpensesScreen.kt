package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ActionFab
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.components.layout.RootHeading
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.components.pagination.PaginatedLazyColumn
import com.eyther.lumbridge.core.presentation.components.pagination.PaginationUi
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.account_archive
import com.eyther.lumbridge.features.expenses.generated.resources.account_archived
import com.eyther.lumbridge.features.expenses.generated.resources.account_delete
import com.eyther.lumbridge.features.expenses.generated.resources.account_manage
import com.eyther.lumbridge.features.expenses.generated.resources.account_rename
import com.eyther.lumbridge.features.expenses.generated.resources.account_restore
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.generated.resources.balance_share_action
import com.eyther.lumbridge.features.expenses.generated.resources.history_empty
import com.eyther.lumbridge.features.expenses.generated.resources.money_add
import com.eyther.lumbridge.features.expenses.generated.resources.money_title
import com.eyther.lumbridge.features.expenses.generated.resources.ui_recurring_expenses
import com.eyther.lumbridge.features.expenses.presentation.components.ExpenseAccountChips
import com.eyther.lumbridge.features.expenses.presentation.components.ExpenseHistoryRow
import com.eyther.lumbridge.features.expenses.presentation.components.HandleBalanceShare
import com.eyther.lumbridge.features.expenses.presentation.components.HistoryDayTitle
import com.eyther.lumbridge.features.expenses.presentation.components.MoneySnackbar
import com.eyther.lumbridge.features.expenses.presentation.components.MoneySummaryCard
import com.eyther.lumbridge.features.expenses.presentation.components.RecurringBillsRow
import com.eyther.lumbridge.features.expenses.presentation.model.BalanceSummaryUi
import com.eyther.lumbridge.features.expenses.presentation.model.HistoryDayUi
import com.eyther.lumbridge.features.expenses.presentation.model.MonthSpendingUi
import com.eyther.lumbridge.features.expenses.presentation.model.RecurringSummaryUi
import com.eyther.lumbridge.features.expenses.presentation.model.SuggestedRepaymentUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpensesScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun ExpensesScreen(
    viewModel: ExpensesScreenViewModelContract,
    onAddExpense: () -> Unit,
    onOpenExpense: (expense: ExpenseDomain) -> Unit,
    onEditExpense: (expense: ExpenseDomain) -> Unit,
    onOpenPayment: (settlement: SettlementDomain) -> Unit,
    onEditPayment: (settlement: SettlementDomain) -> Unit,
    onSettleUp: () -> Unit,
    onBalances: () -> Unit,
    onRecurringExpenses: () -> Unit,
    onCreateAccount: () -> Unit,
    onEditAccount: (account: ExpenseAccountDomain) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val listState = rememberLazyListState()
    HandleBalanceShare(state = state, onHandled = viewModel::onShareHandled)
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            MoneySnackbar(
                message = state.successMessage,
                canUndo = state.undoPayment != null,
                busy = state.busy,
                onUndo = viewModel::onUndoSettle,
                onDismiss = viewModel::onDismissFeedback,
            )
        },
        floatingActionButton = {
            if (state.canCreateExpense)
                ActionFab(
                    modifier = Modifier.testTag("add_expense"),
                    text = stringResource(Res.string.money_add),
                    onClick = onAddExpense,
                )
        },
    ) {
        InnerExpensesScreen(
            listState = listState,
            account = state.account,
            accounts = state.activeAccounts,
            onSelectAccount = viewModel::onAccountSelected,
            onCreateAccount = onCreateAccount,
            historyDays = state.historyDays,
            today = state.today,
            historyPagination = state.historyPagination,
            onLoadMoreHistory = viewModel::onLoadMoreHistory,
            onRetryLoadMoreHistory = viewModel::onRetryLoadMoreHistory,
            recurringSummary = state.recurringSummary,
            ownBalance = state.ownBalance,
            ownRepayments = state.ownRepayments,
            canSettleUp = state.canSettleUp,
            month = state.monthSummary,
            onSettleUp = onSettleUp,
            onBalances = onBalances,
            onShareBalances = viewModel::onShareBalances,
            preparingShare = state.preparingShare,
            loading = state.loading,
            error = state.displayError,
            onOpenExpense = onOpenExpense,
            onEditExpense = onEditExpense,
            onDeleteExpense = viewModel::onDeleteExpenseRequested,
            onOpenPayment = onOpenPayment,
            onEditSettlement = onEditPayment,
            onDeleteSettlement = viewModel::onDeleteSettlementRequested,
            busy = state.busy,
            onManage = { viewModel.onAccountsVisibilityChanged(true) },
            canManageAccount = state.account?.id in state.manageableAccountIds,
            onEditAccount = onEditAccount,
            onArchiveAccount = viewModel::onArchiveAccount,
            onDeleteAccount = viewModel::onDeleteAccountRequested,
            onRecurringExpenses = onRecurringExpenses,
            onDismiss = viewModel::onDismissError,
            onRetry = viewModel::onRefresh,
        )
    }
    state.entryDeleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            error = state.entryDeleteError,
            confirmationTag = if (state.deletingExpense != null) {
                "confirm_delete_expense_entry"
            } else {
                "confirm_delete_payment"
            },
            onConfirm = viewModel::onEntryDeleteConfirmed,
            onDismiss = viewModel::onEntryDeleteCancelled,
        )
    }
}

@Composable
private fun InnerExpensesScreen(
    listState: LazyListState,
    account: ExpenseAccountDomain?,
    accounts: ImmutableList<ExpenseAccountDomain>,
    onSelectAccount: (accountId: String) -> Unit,
    onCreateAccount: () -> Unit,
    historyDays: ImmutableList<HistoryDayUi>,
    today: LocalDate?,
    historyPagination: PaginationUi,
    onLoadMoreHistory: () -> Unit,
    onRetryLoadMoreHistory: () -> Unit,
    ownBalance: BalanceSummaryUi,
    ownRepayments: ImmutableList<SuggestedRepaymentUi>,
    canSettleUp: Boolean,
    month: MonthSpendingUi?,
    onSettleUp: () -> Unit,
    onBalances: () -> Unit,
    onShareBalances: () -> Unit,
    preparingShare: Boolean,
    loading: Boolean,
    error: TextResource?,
    onOpenExpense: (expense: ExpenseDomain) -> Unit,
    onEditExpense: (expense: ExpenseDomain) -> Unit,
    onDeleteExpense: (expense: ExpenseDomain) -> Unit,
    onOpenPayment: (settlement: SettlementDomain) -> Unit,
    onEditSettlement: (settlement: SettlementDomain) -> Unit,
    onDeleteSettlement: (settlement: SettlementDomain) -> Unit,
    busy: Boolean,
    onManage: () -> Unit,
    canManageAccount: Boolean,
    onEditAccount: (account: ExpenseAccountDomain) -> Unit,
    onArchiveAccount: (account: ExpenseAccountDomain) -> Unit,
    onDeleteAccount: (account: ExpenseAccountDomain) -> Unit,
    onRecurringExpenses: () -> Unit,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    recurringSummary: RecurringSummaryUi? = null,
) {
    Box(Modifier.fillMaxSize()) {
        val managedAccount = if (canManageAccount) account else null
        PaginatedLazyColumn(
            modifier = Modifier.fillMaxSize().testTag("expenses_content"),
            listState = listState,
            pagination = historyPagination,
            onLoadMore = onLoadMoreHistory,
            onRetryLoadMore = onRetryLoadMoreHistory,
            contentPadding = rootContentPadding(bottom = FloatingActionContentPadding),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            item {
                RootHeading(title = stringResource(Res.string.money_title)) {
                    HeadingAction(
                        modifier = Modifier.testTag("share_balances"),
                        glyph = Glyph.SHARE,
                        label = stringResource(Res.string.balance_share_action),
                        onClick = onShareBalances,
                        enabled = account != null && !loading && !preparingShare,
                    )
                    // The menu acts on the chosen account; "All accounts" reaches archived ones.
                    ActionMenu(
                        modifier = Modifier.testTag("balances_actions"),
                        heading = true,
                        items = listOfNotNull(
                            ActionMenuItem(
                                text = TextResource.Resource(Res.string.ui_recurring_expenses),
                                onClick = onRecurringExpenses,
                            ),
                            managedAccount?.let {
                                ActionMenuItem(
                                    text = TextResource.Resource(Res.string.account_rename),
                                    onClick = { onEditAccount(it) },
                                    enabled = !busy,
                                )
                            },
                            managedAccount?.let {
                                ActionMenuItem(
                                    text = TextResource.Resource(
                                        if (it.archived) Res.string.account_restore
                                        else Res.string.account_archive,
                                    ),
                                    onClick = { onArchiveAccount(it) },
                                    enabled = !busy,
                                )
                            },
                            ActionMenuItem(
                                text = TextResource.Resource(Res.string.account_manage),
                                onClick = onManage,
                            ),
                            managedAccount?.let {
                                ActionMenuItem(
                                    text = TextResource.Resource(Res.string.account_delete),
                                    onClick = { onDeleteAccount(it) },
                                    enabled = !busy,
                                    destructive = true,
                                )
                            },
                        ),
                    )
                }
                ExpenseAccountChips(
                    accounts = accounts,
                    selected = account,
                    onSelect = onSelectAccount,
                    onCreate = onCreateAccount,
                )
                if (account?.archived == true)
                    Text(
                        stringResource(Res.string.account_archived),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
            }
            error?.let { message ->
                item {
                    RetryNotice(
                        message = message,
                        onRetry = onRetry,
                        onDismiss = onDismiss,
                        retryText = stringResource(Res.string.balance_retry),
                    )
                }
            }
            when {
                loading -> item { LoadingCard() }
                account != null -> {
                    item(key = "money_summary") {
                        MoneySummaryCard(
                            balance = ownBalance,
                            repayments = ownRepayments,
                            canSettleUp = canSettleUp,
                            month = month,
                            onSettleUp = onSettleUp,
                            onBalances = onBalances,
                        )
                    }
                    // An archived account with no bills has nothing to open.
                    val showsBills = recurringSummary != null &&
                        (!account.archived ||
                            recurringSummary.billCount > 0)
                    if (recurringSummary != null && showsBills)
                        item(key = "recurring_summary") {
                            RecurringBillsRow(
                                modifier = Modifier.padding(top = LoomSpacing.extraSmall),
                                summary = recurringSummary,
                                onClick = onRecurringExpenses,
                            )
                        }
                    if (historyDays.isEmpty())
                        item {
                            Text(
                                modifier = Modifier.padding(top = LoomSpacing.small),
                                text = stringResource(Res.string.history_empty),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    historyDays.forEach { group ->
                        item(key = "day-${group.day}") {
                            HistoryDayTitle(
                                modifier = Modifier.padding(top = LoomSpacing.small),
                                day = group.day,
                                today = today,
                            )
                        }
                        itemsIndexed(group.items, key = { _, item -> item.key }) { index, item ->
                            ExpenseHistoryRow(
                                item = item,
                                first = index == 0,
                                last = index == group.items.lastIndex,
                                day = group.day,
                                onOpen = onOpenExpense,
                                onOpenPayment = onOpenPayment,
                                enabled = !busy,
                                onEditExpense = onEditExpense,
                                onDeleteExpense = onDeleteExpense,
                                onEditSettlement = onEditSettlement,
                                onDeleteSettlement = onDeleteSettlement,
                            )
                        }
                    }
                }
            }
        }
    }
}
