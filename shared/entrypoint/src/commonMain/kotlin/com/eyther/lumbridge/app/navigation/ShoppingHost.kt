package com.eyther.lumbridge.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.eyther.lumbridge.app.navigation.components.HostFeedback
import com.eyther.lumbridge.app.navigation.model.ShoppingDestination
import com.eyther.lumbridge.app.navigation.page.ExpenseFormPage
import com.eyther.lumbridge.app.navigation.page.ShoppingPage
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.SavedExpenseViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

/** The lists, and the expense a receipt becomes when it is scanned from them. */
@Composable
internal fun ShoppingHost(
    context: HouseholdContextDomain,
    accountAction: @Composable () -> Unit,
    onRootChanged: (isRoot: Boolean) -> Unit,
    onSavedExpense: (accountId: String, expenseId: String, photoMayBeMissing: Boolean) -> Unit,
) {
    val state = rememberNavigationState(startRoot = ShoppingDestination.Lists) {
        subclass(ShoppingDestination.Lists::class)
        subclass(ShoppingDestination.ScanReceipt::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val savedExpenseViewModel: SavedExpenseViewModelContract = koinViewModel()
    val savedExpense by savedExpenseViewModel.state.platformCollectAsStateOnStart()
    val destination = state.getActiveBackStack()?.lastOrNull()
    LaunchedEffect(destination) { onRootChanged(destination == ShoppingDestination.Lists) }
    HostFeedback(
        message = savedExpense.feedback,
        onDismiss = savedExpenseViewModel::onFeedbackDismissed,
        bottomPadding = FloatingActionContentPadding,
    ) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                ShoppingDestination.Lists ->
                    ShoppingPage(
                        accountAction = accountAction,
                        onScanReceipt = {
                            // The everyday account goes by the household's own id.
                            navigator.navigateTo(
                                ShoppingDestination.ScanReceipt(accountId = context.id),
                            )
                        },
                    )
                is ShoppingDestination.ScanReceipt ->
                    ExpenseFormPage(
                        accountId = key.accountId,
                        expenseId = null,
                        scans = true,
                        onBack = navigator::goBack,
                        onSaved = { amount, ticked ->
                            savedExpenseViewModel.onExpenseSaved(amount = amount, ticked = ticked)
                            navigator.goBack()
                        },
                        onAlreadySaved = { accountId, expenseId, photoMayBeMissing ->
                            navigator.goBack()
                            onSavedExpense(accountId, expenseId, photoMayBeMissing)
                        },
                    )
            }
        }
    }
}
