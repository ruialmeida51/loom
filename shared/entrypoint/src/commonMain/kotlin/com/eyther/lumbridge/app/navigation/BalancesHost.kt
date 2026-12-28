package com.eyther.lumbridge.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterExpensesBottomSheets
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.HostFeedback
import com.eyther.lumbridge.app.navigation.components.RecordMenu
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.model.BalancesDestination
import com.eyther.lumbridge.app.navigation.model.sheet.ExpensesSheets
import com.eyther.lumbridge.app.navigation.page.ExpenseAccountFormPage
import com.eyther.lumbridge.app.navigation.page.ExpenseDetailsPage
import com.eyther.lumbridge.app.navigation.page.ExpenseFormPage
import com.eyther.lumbridge.app.navigation.page.ExpenseSearchPage
import com.eyther.lumbridge.app.navigation.page.PaymentDetailsPage
import com.eyther.lumbridge.app.navigation.page.PaymentFormPage
import com.eyther.lumbridge.app.navigation.page.ReceiptViewerPage
import com.eyther.lumbridge.app.navigation.page.RecurringExpenseFormPage
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsScreenDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.domain.model.SuggestedSettlementDomain
import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi
import com.eyther.lumbridge.features.expenses.presentation.screen.BalancesScreen
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpensesScreen
import com.eyther.lumbridge.features.expenses.presentation.screen.SettleUpScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpensesScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpensesViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.SavedExpenseViewModelContract
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.HouseholdHostViewModelContract.RedirectTo
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_balances
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_settle_up
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_share
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun BalancesHost(
    accountAction: @Composable () -> Unit,
    redirectTo: RedirectTo?,
    onRedirectHandled: () -> Unit,
    onRootChanged: (isRoot: Boolean) -> Unit,
) {
    val state = rememberNavigationState(startRoot = BalancesDestination.Overview) {
        subclass(BalancesDestination.Overview::class)
        subclass(BalancesDestination.Balances::class)
        subclass(BalancesDestination.SettleUp::class)
        subclass(BalancesDestination.Recurring::class)
        subclass(BalancesDestination.RecurringForm::class)
        subclass(BalancesDestination.Insights::class)
        subclass(BalancesDestination.Expense::class)
        subclass(BalancesDestination.Form::class)
        subclass(BalancesDestination.Payment::class)
        subclass(BalancesDestination.PaymentForm::class)
        subclass(BalancesDestination.Receipt::class)
        subclass(BalancesDestination.AccountForm::class)
        subclass(BalancesDestination.Search::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val destination = state.getActiveBackStack()?.lastOrNull()
    var contentRevision by remember { mutableIntStateOf(0) }
    val hostViewModel: BalancesHostViewModelContract = koinViewModel()
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
    val savedExpenseViewModel: SavedExpenseViewModelContract = koinViewModel()
    val savedExpense by savedExpenseViewModel.state.platformCollectAsStateOnStart()
    val overviewViewModel: ExpensesScreenViewModelContract = koinViewModel()
    val billsViewModel: RecurringExpensesViewModelContract = koinViewModel()
    val overviewState by overviewViewModel.state.platformCollectAsStateOnStart()
    LaunchedEffect(billsViewModel, hostState.account, overviewState.section) {
        billsViewModel.onPageShown(
            account = hostState.account,
            section = overviewState.section,
        )
    }
    ScreenAnalyticsEffect(
        screen = when (destination) {
            BalancesDestination.Overview ->
                when (overviewState.section) {
                    MoneySectionUi.EXPENSES -> AnalyticsScreenDomain.EXPENSES
                    MoneySectionUi.BILLS -> AnalyticsScreenDomain.RECURRING_EXPENSES
                }
            BalancesDestination.Insights -> AnalyticsScreenDomain.INSIGHTS
            is BalancesDestination.Expense -> AnalyticsScreenDomain.EXPENSE_DETAILS
            is BalancesDestination.AccountForm -> AnalyticsScreenDomain.EXPENSE_ACCOUNT_FORM
            else -> null
        },
    )
    LaunchedEffect(destination) { onRootChanged(destination == BalancesDestination.Overview) }
    HandleRedirects(
        redirectTo = redirectTo,
        navigator = navigator,
        onAccountRequested = { accountId ->
            hostViewModel.onAccountRequested(accountId)
            overviewViewModel.onAccountsVisibilityChanged(false)
        },
        onSectionSelected = overviewViewModel::onSectionSelected,
        onRedirectHandled = onRedirectHandled,
    )
    // A suggested repayment opened as a payment, for part of it or for another day.
    val onOpenSuggestion: (suggestion: SuggestedSettlementDomain) -> Unit = { suggestion ->
        hostViewModel.state.value.account?.let { account ->
            navigator.navigateTo(
                BalancesDestination.PaymentForm(
                    accountId = account.id,
                    suggestedFrom = suggestion.from,
                    suggestedTo = suggestion.to,
                    suggestedAmountMinor = suggestion.amountMinor,
                ),
            )
        }
    }
    val onOpenExpense: (expense: ExpenseDomain) -> Unit = { expense ->
        navigator.navigateTo(
            BalancesDestination.Expense(accountId = expense.accountId, expenseId = expense.id),
        )
    }
    val onOpenPayment: (payment: SettlementDomain) -> Unit = { payment ->
        navigator.navigateTo(
            BalancesDestination.Payment(accountId = payment.accountId, paymentId = payment.id),
        )
    }
    HostFeedback(
        message = savedExpense.feedback,
        onDismiss = savedExpenseViewModel::onFeedbackDismissed,
        bottomPadding = FloatingActionContentPadding,
    ) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                BalancesDestination.Overview -> {
                    LaunchedEffect(destination, contentRevision) {
                        if (destination == key) billsViewModel.onContentChanged()
                    }
                    val onCreateAccount: () -> Unit = {
                        navigator.navigateTo(BalancesDestination.AccountForm())
                    }
                    val onEditAccount: (account: ExpenseAccountDomain) -> Unit = { account ->
                        navigator.navigateTo(
                            BalancesDestination.AccountForm(accountId = account.id),
                        )
                    }
                    val controller = rememberBottomSheetController()
                    RegisterExpensesBottomSheets(
                        controller = controller,
                        viewModel = overviewViewModel,
                        hostViewModel = hostViewModel,
                        onSelectAccount = hostViewModel::onAccountSelected,
                        onCreateAccount = onCreateAccount,
                    )
                    HandleBottomSheet(
                        controller = controller,
                        sheet = if (overviewState.showAccounts) ExpensesSheets.Accounts else null,
                    )
                    Scaffold { padding ->
                        Box(Modifier.padding(padding).consumeWindowInsets(padding)) {
                            BottomSheetLayout(
                                controller = controller,
                                dismissEnabled = !hostState.busy,
                                onDismissed = {
                                    overviewViewModel.onAccountsVisibilityChanged(false)
                                },
                            ) {
                                ExpensesScreen(
                                    viewModel = overviewViewModel,
                                    hostViewModel = hostViewModel,
                                    billsViewModel = billsViewModel,
                                    accountAction = accountAction,
                                    onSelectAccount = hostViewModel::onAccountSelected,
                                    onCreateAccount = onCreateAccount,
                                    onEditAccount = onEditAccount,
                                    onAddExpense = {
                                        hostViewModel.state.value.account?.let {
                                            navigator.navigateTo(
                                                BalancesDestination.Form(accountId = it.id),
                                            )
                                        }
                                    },
                                    onOpenExpense = onOpenExpense,
                                    onOpenPayment = onOpenPayment,
                                    onSearch = {
                                        hostViewModel.state.value.account?.let {
                                            navigator.navigateTo(
                                                BalancesDestination.Search(accountId = it.id),
                                            )
                                        }
                                    },
                                    onSettleUp = {
                                        navigator.navigateTo(BalancesDestination.SettleUp)
                                    },
                                    onBalances = {
                                        navigator.navigateTo(BalancesDestination.Balances)
                                    },
                                    onAddBill = { accountId ->
                                        navigator.navigateTo(
                                            BalancesDestination.Form(
                                                accountId = accountId,
                                                recurring = true,
                                            ),
                                        )
                                    },
                                    onOpenBill = { bill ->
                                        navigator.navigateTo(
                                            BalancesDestination.RecurringForm(
                                                accountId = bill.accountId,
                                                ruleId = bill.id,
                                            ),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
                is BalancesDestination.Search ->
                    ExpenseSearchPage(
                        accountId = key.accountId,
                        hostViewModel = hostViewModel,
                        contentRevision = contentRevision,
                        active = destination == key,
                        onBack = navigator::goBack,
                        onOpenExpense = onOpenExpense,
                        onOpenPayment = onOpenPayment,
                    )
                is BalancesDestination.Receipt ->
                    ReceiptViewerPage(
                        accountId = key.accountId,
                        expenseId = key.expenseId,
                        onBack = navigator::goBack,
                    )
                is BalancesDestination.Form ->
                    ExpenseFormPage(
                        accountId = key.accountId,
                        expenseId = key.expenseId,
                        recurring = key.recurring,
                        onBack = navigator::goBack,
                        contentRevision = contentRevision,
                        onViewBill = { billId ->
                            navigator.navigateTo(
                                BalancesDestination.RecurringForm(
                                    accountId = key.accountId,
                                    ruleId = billId,
                                ),
                            )
                        },
                        onViewReceipt = {
                            key.expenseId?.let {
                                navigator.navigateTo(
                                    BalancesDestination.Receipt(
                                        accountId = key.accountId,
                                        expenseId = it,
                                    ),
                                )
                            }
                        },
                        onSaved = { amount, ticked ->
                            savedExpenseViewModel.onExpenseSaved(amount = amount, ticked = ticked)
                            contentRevision++
                            hostViewModel.onContentChanged()
                            navigator.goBack()
                        },
                        onAlreadySaved = { accountId, expenseId, photoMayBeMissing ->
                            navigator.goBack()
                            navigator.navigateTo(
                                BalancesDestination.Expense(
                                    accountId = accountId,
                                    expenseId = expenseId,
                                    savedWhileAway = true,
                                    photoMayBeMissing = photoMayBeMissing,
                                ),
                            )
                        },
                    )
                is BalancesDestination.PaymentForm ->
                    PaymentFormPage(
                        accountId = key.accountId,
                        paymentId = key.paymentId,
                        suggestion = if (
                            key.suggestedFrom != null &&
                                key.suggestedTo != null &&
                                key.suggestedAmountMinor != null
                        ) {
                            SuggestedSettlementDomain(
                                from = key.suggestedFrom,
                                to = key.suggestedTo,
                                amountMinor = key.suggestedAmountMinor,
                            )
                        } else {
                            null
                        },
                        onBack = navigator::goBack,
                        onSaved = {
                            contentRevision++
                            hostViewModel.onContentChanged()
                            navigator.goBack()
                        },
                        onAlreadySaved = { accountId, paymentId ->
                            navigator.goBack()
                            navigator.navigateTo(
                                BalancesDestination.Payment(
                                    accountId = accountId,
                                    paymentId = paymentId,
                                    savedWhileAway = true,
                                ),
                            )
                        },
                    )
                is BalancesDestination.Payment ->
                    PaymentDetailsPage(
                        accountId = key.accountId,
                        paymentId = key.paymentId,
                        contentRevision = contentRevision,
                        active = destination == key,
                        savedWhileAway = key.savedWhileAway,
                        onBack = navigator::goBack,
                        onEdit = {
                            navigator.navigateTo(
                                BalancesDestination.PaymentForm(
                                    accountId = key.accountId,
                                    paymentId = key.paymentId,
                                ),
                            )
                        },
                        onDeleted = {
                            hostViewModel.onPaymentDeleted()
                            navigator.goBack()
                        },
                    )
                is BalancesDestination.Expense ->
                    ExpenseDetailsPage(
                        accountId = key.accountId,
                        expenseId = key.expenseId,
                        contentRevision = contentRevision,
                        active = destination == key,
                        savedWhileAway = key.savedWhileAway,
                        photoMayBeMissing = key.photoMayBeMissing,
                        onBack = navigator::goBack,
                        onEdit = {
                            navigator.navigateTo(
                                BalancesDestination.Form(
                                    accountId = key.accountId,
                                    expenseId = key.expenseId,
                                ),
                            )
                        },
                        onViewReceipt = {
                            navigator.navigateTo(
                                BalancesDestination.Receipt(
                                    accountId = key.accountId,
                                    expenseId = key.expenseId,
                                ),
                            )
                        },
                        onDeleted = {
                            hostViewModel.onExpenseDeleted()
                            navigator.goBack()
                        },
                    )
                is BalancesDestination.AccountForm ->
                    ExpenseAccountFormPage(
                        accountId = key.accountId,
                        savedWhileAway = key.savedWhileAway,
                        onBack = navigator::goBack,
                        onSaved = { id ->
                            hostViewModel.onAccountSelected(id)
                            hostViewModel.onContentChanged()
                            navigator.goBack()
                        },
                        onAlreadySaved = { id ->
                            hostViewModel.onAccountSelected(id)
                            navigator.goBack()
                            navigator.navigateTo(
                                BalancesDestination.AccountForm(
                                    accountId = id,
                                    savedWhileAway = true,
                                ),
                            )
                        },
                    )
                is BalancesDestination.RecurringForm ->
                    RecurringExpenseFormPage(
                        accountId = key.accountId,
                        ruleId = key.ruleId,
                        onBack = navigator::goBack,
                        onSaved = {
                            contentRevision++
                            hostViewModel.onContentChanged()
                            navigator.goBack()
                        },
                        onDeleted = {
                            contentRevision++
                            navigator.goBack()
                        },
                    )
                BalancesDestination.SettleUp -> MoneyFlow(
                    title = stringResource(Res.string.toolbar_settle_up),
                    viewModel = hostViewModel,
                    onBack = navigator::goBack,
                ) {
                    SettleUpScreen(viewModel = hostViewModel, onOpen = onOpenSuggestion)
                }
                BalancesDestination.Balances -> MoneyFlow(
                    title = stringResource(Res.string.toolbar_balances),
                    viewModel = hostViewModel,
                    onBack = navigator::goBack,
                ) {
                    BalancesScreen(viewModel = hostViewModel, onOpen = onOpenSuggestion)
                }
                // Old saved routes open what they used to lead to.
                BalancesDestination.Recurring ->
                    LaunchedEffect(Unit) {
                        overviewViewModel.onSectionSelected(MoneySectionUi.BILLS)
                        navigator.resetTo(BalancesDestination.Overview)
                    }
                BalancesDestination.Insights ->
                    LaunchedEffect(Unit) {
                        navigator.resetTo(BalancesDestination.Overview)
                        navigator.navigateTo(BalancesDestination.Balances)
                    }
            }
        }
    }
}

/** A screen over the chosen account's balances; it stays open while a repayment is saved. */
@Composable
private fun MoneyFlow(
    title: String,
    viewModel: BalancesHostViewModelContract,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    // Undo belongs to the screen the repayment was recorded on.
    DisposableEffect(viewModel) { onDispose { viewModel.onDismissFeedback() } }
    FlowScaffold(
        title = title,
        onBack = onBack,
        backEnabled = !state.busy,
        actions = {
            RecordMenu(
                enabled = !state.busy,
                onEdit = null,
                onDelete = null,
                others = listOf(
                    ActionMenuItem(
                        text = TextResource.Resource(Res.string.toolbar_share),
                        onClick = viewModel::onShareBalances,
                        enabled = !state.loading && !state.preparingShare,
                    ),
                ),
            )
        },
        content = content,
    )
    BusyNavigationGuard(busy = state.busy)
}

@Composable
private fun HandleRedirects(
    redirectTo: RedirectTo?,
    navigator: Navigator,
    onAccountRequested: (accountId: String) -> Unit,
    onSectionSelected: (section: MoneySectionUi) -> Unit,
    onRedirectHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        when (redirectTo) {
            is RedirectTo.Money -> {
                onAccountRequested(redirectTo.accountId)
                onSectionSelected(MoneySectionUi.EXPENSES)
                navigator.resetTo(BalancesDestination.Overview)
                onRedirectHandled()
            }
            is RedirectTo.Balances -> {
                onAccountRequested(redirectTo.accountId)
                navigator.resetTo(BalancesDestination.Overview)
                navigator.navigateTo(BalancesDestination.Balances)
                onRedirectHandled()
            }
            is RedirectTo.Bills -> {
                onAccountRequested(redirectTo.accountId)
                onSectionSelected(MoneySectionUi.BILLS)
                navigator.resetTo(BalancesDestination.Overview)
                onRedirectHandled()
            }
            is RedirectTo.SavedExpense -> {
                onAccountRequested(redirectTo.accountId)
                onSectionSelected(MoneySectionUi.EXPENSES)
                navigator.resetTo(BalancesDestination.Overview)
                navigator.navigateTo(
                    BalancesDestination.Expense(
                        accountId = redirectTo.accountId,
                        expenseId = redirectTo.expenseId,
                        savedWhileAway = true,
                        photoMayBeMissing = redirectTo.photoMayBeMissing,
                    ),
                )
                onRedirectHandled()
            }
            is RedirectTo.Tasks,
            is RedirectTo.Dinner,
            is RedirectTo.Savings,
            is RedirectTo.Wishlists,
            null,
            -> Unit
        }
    }
}
