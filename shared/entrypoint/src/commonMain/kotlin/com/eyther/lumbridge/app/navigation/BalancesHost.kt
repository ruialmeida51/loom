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
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterExpensesBottomSheets
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.model.BalancesDestination
import com.eyther.lumbridge.app.navigation.model.sheet.ExpensesSheets
import com.eyther.lumbridge.app.navigation.page.ExpenseFormPage
import com.eyther.lumbridge.app.navigation.page.PaymentDetailsPage
import com.eyther.lumbridge.app.navigation.page.PaymentFormPage
import com.eyther.lumbridge.app.navigation.page.ReceiptViewerPage
import com.eyther.lumbridge.app.navigation.page.RecurringExpenseFormPage
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsScreenDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.SuggestedSettlementDomain
import com.eyther.lumbridge.features.expenses.presentation.components.FinancialRecordActions
import com.eyther.lumbridge.features.expenses.presentation.components.rememberShareExpense
import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi
import com.eyther.lumbridge.features.expenses.presentation.screen.BalancesScreen
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpenseAccountFormScreen
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpenseDetailsScreen
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpensesScreen
import com.eyther.lumbridge.features.expenses.presentation.screen.SettleUpScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseAccountFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseDetailsScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpensesScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpensesViewModelContract
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.HouseholdHostViewModelContract.RedirectTo
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.flow_edit_account
import com.eyther.lumbridge.shared.entrypoint.generated.resources.flow_new_account
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_balances
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_settle_up
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_share
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun BalancesHost(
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
    }
    val navigator = remember(state) { Navigator(state = state) }
    val destination = state.getActiveBackStack()?.lastOrNull()
    var contentRevision by remember { mutableIntStateOf(0) }
    val hostViewModel: BalancesHostViewModelContract = koinViewModel()
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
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
    val onSelectAccount: (accountId: String) -> Unit = { accountId ->
        hostViewModel.onAccountSelected(accountId)
        overviewViewModel.onAccountsVisibilityChanged(false)
    }
    HandleRedirects(
        redirectTo = redirectTo,
        navigator = navigator,
        onAccountSelected = onSelectAccount,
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
    HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
        when (key) {
            BalancesDestination.Overview -> {
                val billsState by billsViewModel.state.platformCollectAsStateOnStart()
                LaunchedEffect(destination, contentRevision) {
                    if (destination == key) billsViewModel.onContentChanged()
                }
                val onCreateAccount: () -> Unit = {
                    navigator.navigateTo(BalancesDestination.AccountForm())
                }
                val onEditAccount: (account: ExpenseAccountDomain) -> Unit = { account ->
                    navigator.navigateTo(BalancesDestination.AccountForm(accountId = account.id))
                }
                val controller = rememberBottomSheetController()
                RegisterExpensesBottomSheets(
                    controller = controller,
                    viewModel = overviewViewModel,
                    hostViewModel = hostViewModel,
                    onSelectAccount = onSelectAccount,
                    onCreateAccount = onCreateAccount,
                    onEditAccount = onEditAccount,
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
                            onDismissed = { overviewViewModel.onAccountsVisibilityChanged(false) },
                        ) {
                            ExpensesScreen(
                                viewModel = overviewViewModel,
                                hostViewModel = hostViewModel,
                                billsViewModel = billsViewModel,
                                onSelectAccount = onSelectAccount,
                                onCreateAccount = onCreateAccount,
                                onEditAccount = onEditAccount,
                                onAddExpense = {
                                    hostViewModel.state.value.account?.let {
                                        navigator.navigateTo(
                                            BalancesDestination.Form(accountId = it.id),
                                        )
                                    }
                                },
                                onOpenExpense = { expense ->
                                    navigator.navigateTo(
                                        BalancesDestination.Expense(
                                            accountId = expense.accountId,
                                            expenseId = expense.id,
                                        ),
                                    )
                                },
                                onOpenPayment = { payment ->
                                    navigator.navigateTo(
                                        BalancesDestination.Payment(
                                            accountId = payment.accountId,
                                            paymentId = payment.id,
                                        ),
                                    )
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
                                onEditBill = { bill ->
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
                BusyNavigationGuard(busy = billsState.busy)
            }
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
                    onSaved = {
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
            is BalancesDestination.Expense -> {
                val viewModel: ExpenseDetailsScreenViewModelContract = koinViewModel {
                    parametersOf(
                        ExpenseDetailsScreenViewModelContract.Params(
                            accountId = key.accountId,
                            expenseId = key.expenseId,
                        ),
                    )
                }
                val detailsState by viewModel.state.platformCollectAsStateOnStart()
                LaunchedEffect(destination, contentRevision) {
                    if (destination == key) viewModel.onContentChanged()
                }
                FlowScaffold(
                    title = null,
                    onBack = navigator::goBack,
                    backEnabled = !detailsState.busy,
                    actions = {
                        FinancialRecordActions(
                            testTag = "expense_actions",
                            canEdit = detailsState.canEdit,
                            busy = detailsState.busy,
                            onShare = rememberShareExpense(details = detailsState.details),
                            onEdit = {
                                navigator.navigateTo(
                                    BalancesDestination.Form(
                                        accountId = key.accountId,
                                        expenseId = key.expenseId,
                                    ),
                                )
                            },
                            onDelete = viewModel::onDeleteRequested,
                        )
                    },
                ) {
                    ExpenseDetailsScreen(
                        viewModel = viewModel,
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
                        savedWhileAway = key.savedWhileAway,
                        photoMayBeMissing = key.photoMayBeMissing,
                    )
                }
                BusyNavigationGuard(busy = detailsState.busy)
            }
            is BalancesDestination.AccountForm -> {
                val viewModel: ExpenseAccountFormScreenViewModelContract = koinViewModel {
                    parametersOf(
                        ExpenseAccountFormScreenViewModelContract.Params(accountId = key.accountId),
                    )
                }
                val accountState by viewModel.state.platformCollectAsStateOnStart()
                FlowScaffold(
                    title = stringResource(
                        if (key.accountId == null) Res.string.flow_new_account
                        else Res.string.flow_edit_account,
                    ),
                    onBack = navigator::goBack,
                    backEnabled = !accountState.busy,
                ) {
                    ExpenseAccountFormScreen(
                        viewModel = viewModel,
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
                        savedWhileAway = key.savedWhileAway,
                    )
                }
                BusyNavigationGuard(busy = accountState.busy)
            }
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
            HeadingAction(
                modifier = Modifier.testTag("share_balances"),
                glyph = Glyph.SHARE,
                label = stringResource(Res.string.toolbar_share),
                onClick = viewModel::onShareBalances,
                enabled = !state.loading && !state.preparingShare,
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
    onAccountSelected: (accountId: String) -> Unit,
    onSectionSelected: (section: MoneySectionUi) -> Unit,
    onRedirectHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        when (redirectTo) {
            is RedirectTo.Money -> {
                onAccountSelected(redirectTo.accountId)
                onSectionSelected(MoneySectionUi.EXPENSES)
                navigator.resetTo(BalancesDestination.Overview)
                onRedirectHandled()
            }
            is RedirectTo.Balances -> {
                onAccountSelected(redirectTo.accountId)
                navigator.resetTo(BalancesDestination.Overview)
                navigator.navigateTo(BalancesDestination.Balances)
                onRedirectHandled()
            }
            is RedirectTo.Bills -> {
                onAccountSelected(redirectTo.accountId)
                onSectionSelected(MoneySectionUi.BILLS)
                navigator.resetTo(BalancesDestination.Overview)
                onRedirectHandled()
            }
            is RedirectTo.SavedExpense -> {
                onAccountSelected(redirectTo.accountId)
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
