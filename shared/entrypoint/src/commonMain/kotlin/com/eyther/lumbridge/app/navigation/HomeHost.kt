package com.eyther.lumbridge.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterShoppingBottomSheets
import com.eyther.lumbridge.app.navigation.components.HostFeedback
import com.eyther.lumbridge.app.navigation.components.TaskSheetsLayout
import com.eyther.lumbridge.app.navigation.model.HomeDestination
import com.eyther.lumbridge.app.navigation.model.sheet.ShoppingSheets
import com.eyther.lumbridge.app.navigation.page.ExpenseFormPage
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.SavedExpenseViewModelContract
import com.eyther.lumbridge.features.home.presentation.screen.HomeScreen
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HomeScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts.ShoppingScreenViewModelContract
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksScreenViewModelContract
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun HomeHost(
    context: HouseholdContextDomain,
    portalToolbar: @Composable () -> Unit,
    onRootChanged: (isRoot: Boolean) -> Unit,
    onShopping: () -> Unit,
    onPlan: () -> Unit,
    onMoney: () -> Unit,
    onBills: () -> Unit,
    onDinner: () -> Unit,
    onSavedExpense: (accountId: String, expenseId: String, photoMayBeMissing: Boolean) -> Unit,
    onInvite: () -> Unit,
) {
    val state = rememberNavigationState(startRoot = HomeDestination.Home) {
        subclass(HomeDestination.Home::class)
        subclass(HomeDestination.Feed::class)
        subclass(HomeDestination.LegacyReminders::class)
        subclass(HomeDestination.ExpenseForm::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val quickTaskViewModel: TasksScreenViewModelContract = koinViewModel()
    var hostsItemSheet by rememberSaveable { mutableStateOf(false) }
    val itemRequests = remember { Channel<Unit>(capacity = Channel.CONFLATED) }
    val destination = state.getActiveBackStack()?.lastOrNull()
    LaunchedEffect(destination) { onRootChanged(destination == HomeDestination.Home) }
    val uriHandler = LocalUriHandler.current
    val savedExpenseViewModel: SavedExpenseViewModelContract = koinViewModel()
    val savedExpense by savedExpenseViewModel.state.platformCollectAsStateOnStart()
    HostFeedback(
        message = savedExpense.feedback,
        onDismiss = savedExpenseViewModel::onFeedbackDismissed,
        bottomPadding = FloatingActionContentPadding,
    ) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                HomeDestination.Home ->
                    Scaffold(topBar = portalToolbar) { padding ->
                        Box(Modifier.padding(padding).consumeWindowInsets(padding).fillMaxSize()) {
                            TaskSheetsLayout(
                                viewModel = quickTaskViewModel,
                                timeZone = context.timeZone,
                                snackbarBottomPadding = FloatingActionContentPadding,
                            ) {
                                HomeScreen(
                                    viewModel = koinViewModel<HomeScreenViewModelContract>(),
                                    onShopping = onShopping,
                                    onFeed = { navigator.navigateTo(HomeDestination.Feed) },
                                    onOpenStory = { link ->
                                        runCatching { uriHandler.openUri(link) }
                                    },
                                    onPlan = onPlan,
                                    onInvite = onInvite,
                                    onMoney = onMoney,
                                    onBills = onBills,
                                    onDinner = onDinner,
                                    onAddExpense = {
                                        navigator.navigateTo(
                                            HomeDestination.ExpenseForm(accountId = context.id),
                                        )
                                    },
                                    onAddChore = quickTaskViewModel::onAddRequested,
                                    onAddItem = {
                                        hostsItemSheet = true
                                        itemRequests.trySend(Unit)
                                    },
                                )
                            }
                            // Loads Shopping's own data only once someone adds an item from here.
                            if (hostsItemSheet) QuickItemSheet(requests = itemRequests)
                        }
                    }
                HomeDestination.Feed -> FeedHost(onBack = navigator::goBack)
                is HomeDestination.LegacyReminders ->
                    LaunchedEffect(key) {
                        navigator.resetTo(HomeDestination.Home)
                        if (key.compose) quickTaskViewModel.onAddRequested()
                        else onPlan()
                    }
                is HomeDestination.ExpenseForm ->
                    ExpenseFormPage(
                        accountId = key.accountId,
                        expenseId = null,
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

/** Shopping's add form over Home, writing to the list Shopping has selected. */
@Composable
private fun QuickItemSheet(requests: ReceiveChannel<Unit>) {
    val viewModel: ShoppingScreenViewModelContract = koinViewModel()
    val state by viewModel.state.platformCollectAsStateOnStart()
    // Each tap is received once, so coming back to Home does not open the sheet again.
    LaunchedEffect(requests) {
        for (request in requests) viewModel.onAddSheetVisibilityChanged(true)
    }
    val controller = rememberBottomSheetController()
    RegisterShoppingBottomSheets(controller = controller, viewModel = viewModel)
    HandleBottomSheet(
        controller = controller,
        sheet = if (state.showAdd) ShoppingSheets.ShoppingItem else null,
    )
    BottomSheetLayout(
        controller = controller,
        dismissEnabled = !state.busy,
        onDismissed = { viewModel.onAddSheetVisibilityChanged(false) },
    ) {
        Box(Modifier.fillMaxSize()) {
            SuccessSnackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = FloatingActionContentPadding),
                message = state.successMessage,
                onDismiss = viewModel::onFeedbackDismissed,
            )
        }
    }
}
