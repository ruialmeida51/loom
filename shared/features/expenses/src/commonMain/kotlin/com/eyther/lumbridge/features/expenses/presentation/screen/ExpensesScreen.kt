package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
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
import com.eyther.lumbridge.core.presentation.components.SegmentedTab
import com.eyther.lumbridge.core.presentation.components.SegmentedTabs
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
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
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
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
import com.eyther.lumbridge.features.expenses.generated.resources.bill_add
import com.eyther.lumbridge.features.expenses.generated.resources.history_empty
import com.eyther.lumbridge.features.expenses.generated.resources.money_add
import com.eyther.lumbridge.features.expenses.generated.resources.money_section_bills
import com.eyther.lumbridge.features.expenses.generated.resources.money_section_expenses
import com.eyther.lumbridge.features.expenses.generated.resources.money_title
import com.eyther.lumbridge.features.expenses.presentation.components.ExpenseAccountChips
import com.eyther.lumbridge.features.expenses.presentation.components.ExpenseHistoryRow
import com.eyther.lumbridge.features.expenses.presentation.components.HandleBalanceShare
import com.eyther.lumbridge.features.expenses.presentation.components.HistoryDayTitle
import com.eyther.lumbridge.features.expenses.presentation.components.MoneySnackbar
import com.eyther.lumbridge.features.expenses.presentation.components.MoneySummaryCard
import com.eyther.lumbridge.features.expenses.presentation.components.billsSection
import com.eyther.lumbridge.features.expenses.presentation.model.BalanceSummaryUi
import com.eyther.lumbridge.features.expenses.presentation.model.HistoryDayUi
import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi
import com.eyther.lumbridge.features.expenses.presentation.model.RecurringExpenseUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpensesScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpensesViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun ExpensesScreen(
    viewModel: ExpensesScreenViewModelContract,
    hostViewModel: BalancesHostViewModelContract,
    billsViewModel: RecurringExpensesViewModelContract,
    onSelectAccount: (accountId: String) -> Unit,
    onAddExpense: () -> Unit,
    onOpenExpense: (expense: ExpenseDomain) -> Unit,
    onOpenPayment: (settlement: SettlementDomain) -> Unit,
    onSettleUp: () -> Unit,
    onBalances: () -> Unit,
    onAddBill: (accountId: String) -> Unit,
    onEditBill: (bill: RecurringExpenseDomain) -> Unit,
    onCreateAccount: () -> Unit,
    onEditAccount: (account: ExpenseAccountDomain) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
    val billsState by billsViewModel.state.platformCollectAsStateOnStart()
    val onRefresh = {
        hostViewModel.onRefresh()
        billsViewModel.onRetry()
    }
    val listState = rememberLazyListState()
    HandleBalanceShare(state = hostState, onHandled = hostViewModel::onShareHandled)
    PullToRefreshContentContainer(
        isRefreshing = hostState.refreshing || billsState.showsRefresh,
        onRefresh = onRefresh,
        snackbarHost = {
            MoneySnackbar(
                message = hostState.successMessage,
                canUndo = hostState.undoPayment != null,
                busy = hostState.busy,
                onUndo = hostViewModel::onUndoSettle,
                onDismiss = hostViewModel::onDismissFeedback,
            )
        },
        floatingActionButton = {
            MoneyFab(
                section = state.section,
                canAddExpense = hostState.canCreateExpense,
                billAccountId = billsState.newBillAccountId,
                onAddExpense = onAddExpense,
                onAddBill = onAddBill,
            )
        },
    ) {
        InnerExpensesScreen(
            listState = listState,
            account = hostState.account,
            accounts = hostState.activeAccounts,
            onSelectAccount = onSelectAccount,
            onReorderAccounts = hostViewModel::onReorderAccounts,
            onCreateAccount = onCreateAccount,
            section = state.section,
            onSection = viewModel::onSectionSelected,
            bills = billsState.rows,
            billsLoading = billsState.loading,
            showsNoBills = billsState.showsEmpty,
            showsBillsFailed = billsState.showsLoadFailed,
            monthlyTotal = billsState.monthlyTotal,
            ownShare = billsState.ownShare,
            hasPausedBills = billsState.hasPausedBills,
            billsBusy = billsState.busy,
            onEditBill = onEditBill,
            onDeleteBill = billsViewModel::onDeleteRequested,
            onControlBill = billsViewModel::onControlSchedule,
            historyDays = hostState.historyDays,
            today = hostState.today,
            historyPagination = hostState.paginationFor(section = state.section),
            onLoadMoreHistory = hostViewModel::onLoadMoreHistory,
            onRetryLoadMoreHistory = hostViewModel::onRetryLoadMoreHistory,
            ownBalance = hostState.ownBalance,
            canSettleUp = hostState.canSettleUp,
            onSettleUp = onSettleUp,
            onBalances = onBalances,
            onShareBalances = hostViewModel::onShareBalances,
            preparingShare = hostState.preparingShare,
            loading = hostState.loading,
            error = hostState.displayError ?: billsState.displayError,
            onOpenExpense = onOpenExpense,
            onOpenPayment = onOpenPayment,
            busy = hostState.busy,
            onManage = {
                if (hostState.canManageAccounts) viewModel.onAccountsVisibilityChanged(true)
            },
            canManageAccount = hostState.account?.id in hostState.manageableAccountIds,
            onEditAccount = onEditAccount,
            onArchiveAccount = hostViewModel::onArchiveAccount,
            onDeleteAccount = hostViewModel::onDeleteAccountRequested,
            onDismiss = {
                hostViewModel.onDismissError()
                billsViewModel.onDismissError()
            },
            onRetry = onRefresh,
        )
    }
    hostState.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = hostState.busy,
            confirmationTag = "confirm_delete_account",
            error = hostState.error,
            onConfirm = hostViewModel::onConfirmDeleteAccount,
            onDismiss = hostViewModel::onCancelDeleteAccount,
        )
    }
    billsState.deletionConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = billsState.busy,
            confirmationTag = "confirm_delete_recurring",
            error = billsState.error,
            onConfirm = billsViewModel::onDeleteConfirmed,
            onDismiss = billsViewModel::onDeleteDismissed,
        )
    }
}

/** Adds to whichever of the two lists is open. */
@Composable
private fun MoneyFab(
    section: MoneySectionUi,
    canAddExpense: Boolean,
    billAccountId: String?,
    onAddExpense: () -> Unit,
    onAddBill: (accountId: String) -> Unit,
) {
    when (section) {
        MoneySectionUi.EXPENSES ->
            if (canAddExpense)
                ActionFab(
                    modifier = Modifier.testTag("add_expense"),
                    text = stringResource(Res.string.money_add),
                    onClick = onAddExpense,
                )
        MoneySectionUi.BILLS ->
            if (billAccountId != null)
                ActionFab(
                    modifier = Modifier.testTag("new_recurring_bill"),
                    text = stringResource(Res.string.bill_add),
                    onClick = { onAddBill(billAccountId) },
                )
    }
}

@Composable
private fun InnerExpensesScreen(
    listState: LazyListState,
    account: ExpenseAccountDomain?,
    accounts: ImmutableList<ExpenseAccountDomain>,
    onSelectAccount: (accountId: String) -> Unit,
    onReorderAccounts: (accountIds: List<String>) -> Unit,
    onCreateAccount: () -> Unit,
    section: MoneySectionUi,
    onSection: (section: MoneySectionUi) -> Unit,
    bills: ImmutableList<RecurringExpenseUi>,
    billsLoading: Boolean,
    showsNoBills: Boolean,
    showsBillsFailed: Boolean,
    monthlyTotal: String?,
    ownShare: String,
    hasPausedBills: Boolean,
    billsBusy: Boolean,
    onEditBill: (bill: RecurringExpenseDomain) -> Unit,
    onDeleteBill: (bill: RecurringExpenseDomain) -> Unit,
    onControlBill: (bill: RecurringExpenseDomain, action: RecurringExpenseActionDomain) -> Unit,
    historyDays: ImmutableList<HistoryDayUi>,
    today: LocalDate?,
    historyPagination: PaginationUi,
    onLoadMoreHistory: () -> Unit,
    onRetryLoadMoreHistory: () -> Unit,
    ownBalance: BalanceSummaryUi,
    canSettleUp: Boolean,
    onSettleUp: () -> Unit,
    onBalances: () -> Unit,
    onShareBalances: () -> Unit,
    preparingShare: Boolean,
    loading: Boolean,
    error: TextResource?,
    onOpenExpense: (expense: ExpenseDomain) -> Unit,
    onOpenPayment: (settlement: SettlementDomain) -> Unit,
    busy: Boolean,
    onManage: () -> Unit,
    canManageAccount: Boolean,
    onEditAccount: (account: ExpenseAccountDomain) -> Unit,
    onArchiveAccount: (account: ExpenseAccountDomain) -> Unit,
    onDeleteAccount: (account: ExpenseAccountDomain) -> Unit,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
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
                    // The menu acts on the chosen account; "All accounts" reaches archived ones.
                    ActionMenu(
                        modifier = Modifier.testTag("balances_actions"),
                        heading = true,
                        items = listOfNotNull(
                            ActionMenuItem(
                                text = TextResource.Resource(Res.string.balance_share_action),
                                onClick = onShareBalances,
                                enabled = account != null && !loading && !preparingShare,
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
                    onReorder = onReorderAccounts,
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
                            canSettleUp = canSettleUp,
                            onSettleUp = onSettleUp,
                            onBalances = onBalances,
                        )
                    }
                    item(key = "money_sections") {
                        MoneySections(selected = section, onSelect = onSection)
                    }
                    when (section) {
                        MoneySectionUi.EXPENSES ->
                            historySection(
                                days = historyDays,
                                today = today,
                                busy = busy,
                                onOpen = onOpenExpense,
                                onOpenPayment = onOpenPayment,
                            )
                        MoneySectionUi.BILLS ->
                            billsSection(
                                rows = bills,
                                loading = billsLoading,
                                showsEmpty = showsNoBills,
                                showsLoadFailed = showsBillsFailed,
                                monthlyTotal = monthlyTotal,
                                ownShare = ownShare,
                                hasPausedBills = hasPausedBills,
                                busy = billsBusy,
                                onRetry = onRetry,
                                onEdit = onEditBill,
                                onDeleteRequested = onDeleteBill,
                                onControl = onControlBill,
                            )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoneySections(
    selected: MoneySectionUi,
    onSelect: (section: MoneySectionUi) -> Unit,
) {
    SegmentedTabs(
        modifier = Modifier.padding(top = LoomSpacing.small),
        tabs = MoneySectionUi.entries.map { section ->
            when (section) {
                MoneySectionUi.EXPENSES ->
                    SegmentedTab(
                        label = stringResource(Res.string.money_section_expenses),
                        tag = "money_expenses",
                    )
                MoneySectionUi.BILLS ->
                    SegmentedTab(
                        label = stringResource(Res.string.money_section_bills),
                        tag = "money_bills",
                    )
            }
        },
        selectedIndex = selected.ordinal,
        onSelect = { index -> onSelect(MoneySectionUi.entries[index]) },
    )
}

private fun LazyListScope.historySection(
    days: ImmutableList<HistoryDayUi>,
    today: LocalDate?,
    busy: Boolean,
    onOpen: (expense: ExpenseDomain) -> Unit,
    onOpenPayment: (settlement: SettlementDomain) -> Unit,
) {
    if (days.isEmpty())
        item {
            Text(
                modifier = Modifier.padding(top = LoomSpacing.small),
                text = stringResource(Res.string.history_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    days.forEach { group ->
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
                today = today,
                onOpen = onOpen,
                onOpenPayment = onOpenPayment,
                enabled = !busy,
            )
        }
    }
}
