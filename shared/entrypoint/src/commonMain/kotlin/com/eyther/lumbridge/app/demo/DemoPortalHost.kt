package com.eyther.lumbridge.app.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.eyther.lumbridge.app.demo.data.DemoAdminDataSource
import com.eyther.lumbridge.app.demo.data.DemoAnalyticsDataSource
import com.eyther.lumbridge.app.demo.data.DemoDiagnosticsDataSource
import com.eyther.lumbridge.app.demo.data.DemoDinnerDataSource
import com.eyther.lumbridge.app.demo.data.DemoExchangeRateDataSource
import com.eyther.lumbridge.app.demo.data.DemoExpenseAccountDataSource
import com.eyther.lumbridge.app.demo.data.DemoExpenseAccountOrderDataSource
import com.eyther.lumbridge.app.demo.data.DemoExpenseDataSource
import com.eyther.lumbridge.app.demo.data.DemoExpenseReceiptDataSource
import com.eyther.lumbridge.app.demo.data.DemoFeedDataSource
import com.eyther.lumbridge.app.demo.data.DemoFeedSubscriptionDataSource
import com.eyther.lumbridge.app.demo.data.DemoGameScoresDataSource
import com.eyther.lumbridge.app.demo.data.DemoHouseActivityDataSource
import com.eyther.lumbridge.app.demo.data.DemoHouseNotesDataSource
import com.eyther.lumbridge.app.demo.data.DemoHouseholdDataSource
import com.eyther.lumbridge.app.demo.data.DemoHouseholdManagementDataSource
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.demo.data.DemoMemberAccountPositionDataSource
import com.eyther.lumbridge.app.demo.data.DemoPaymentHandlesDataSource
import com.eyther.lumbridge.app.demo.data.DemoProfileDataSource
import com.eyther.lumbridge.app.demo.data.DemoReceiptReaderDataSource
import com.eyther.lumbridge.app.demo.data.DemoRecurringExpenseDataSource
import com.eyther.lumbridge.app.demo.data.DemoSavingsDataSource
import com.eyther.lumbridge.app.demo.data.DemoSettingsDataSource
import com.eyther.lumbridge.app.demo.data.DemoShoppingDataSource
import com.eyther.lumbridge.app.demo.data.DemoShoppingListOrderDataSource
import com.eyther.lumbridge.app.demo.data.DemoShoppingSelectionDataSource
import com.eyther.lumbridge.app.demo.data.DemoStarterMealsDataSource
import com.eyther.lumbridge.app.demo.data.DemoTaskDataSource
import com.eyther.lumbridge.app.demo.data.DemoWishlistsDataSource
import com.eyther.lumbridge.app.navigation.HouseholdHost
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterHouseholdsBottomSheets
import com.eyther.lumbridge.app.navigation.components.AccountAvatarButton
import com.eyther.lumbridge.app.navigation.components.HandlePortalRedirects
import com.eyther.lumbridge.app.navigation.components.PortalToolbar
import com.eyther.lumbridge.app.navigation.model.PortalDestination
import com.eyther.lumbridge.app.navigation.model.sheet.HouseholdsSheets
import com.eyther.lumbridge.app.navigation.page.AccountPage
import com.eyther.lumbridge.app.navigation.page.AdminPage
import com.eyther.lumbridge.app.navigation.page.PaymentOptionsPage
import com.eyther.lumbridge.core.navigation.composables.navigation3.DefaultNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.viewmodel.rememberHostViewModelStoreOwner
import com.eyther.lumbridge.core.viewmodel.rememberScopedViewModelStoreOwner
import com.eyther.lumbridge.di.providedAccountModules
import com.eyther.lumbridge.di.providedHouseholdModules
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.AccountScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.presentation.model.HouseholdChoiceUi
import com.eyther.lumbridge.features.household.presentation.screen.CreateHouseholdScreen
import com.eyther.lumbridge.features.household.presentation.screen.JoinHouseholdScreen
import com.eyther.lumbridge.features.insights.data.export.CommonStatementExportDataSource
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.PortalHostViewModelContract
import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.modules.subclass
import org.koin.compose.KoinIsolatedContext
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication

private const val DEMO_EMAIL = "you@example.com"

@Composable
internal fun DemoPortalHost(
    stores: Map<String, DemoHouseholdStore>,
    selectedId: String,
    onSelect: (householdId: String) -> Unit,
    onSignOut: () -> Unit,
    signingOut: Boolean = false,
    signOutError: TextResource? = null,
    onSignOutDismissed: () -> Unit = {},
) {
    val settings = remember { DemoSettingsDataSource() }
    val analytics = remember { DemoAnalyticsDataSource() }
    val diagnostics = remember { DemoDiagnosticsDataSource() }
    val profile = remember(stores) { DemoProfileDataSource(stores = stores.values) }
    val paymentHandles = remember { DemoPaymentHandlesDataSource() }
    val admin = remember { DemoAdminDataSource() }
    val accountGraph = remember {
        koinApplication {
            modules(
                providedAccountModules(
                    profileDataSource = profile,
                    householdDataSource = DemoHouseholdDataSource(store = stores.values.first()),
                    analyticsDataSource = analytics,
                    diagnosticsDataSource = diagnostics,
                    settingsDataSource = settings,
                    paymentHandlesDataSource = paymentHandles,
                    adminDataSource = admin,
                ),
            )
        }
    }
    DisposableEffect(accountGraph) { onDispose { accountGraph.close() } }
    val store = stores.getValue(selectedId)
    val householdGraph = remember(store) {
        koinApplication {
            modules(
                providedHouseholdModules(
                    context = store.context,
                    householdDataSource = DemoHouseholdDataSource(store = store),
                    householdManagementDataSource = DemoHouseholdManagementDataSource(
                        store = store,
                    ),
                    memberAccountPositionDataSource = DemoMemberAccountPositionDataSource(
                        store = store,
                    ),
                    analyticsDataSource = analytics,
                    shoppingDataSource = DemoShoppingDataSource(store = store),
                    receiptReaderDataSource = DemoReceiptReaderDataSource(),
                    shoppingSelectionDataSource = DemoShoppingSelectionDataSource(store = store),
                    shoppingListOrderDataSource = DemoShoppingListOrderDataSource(store = store),
                    taskDataSource = DemoTaskDataSource(store = store),
                    expenseAccountDataSource = DemoExpenseAccountDataSource(store = store),
                    expenseAccountOrderDataSource = DemoExpenseAccountOrderDataSource(
                        store = store,
                    ),
                    expenseDataSource = DemoExpenseDataSource(store = store),
                    expenseReceiptDataSource = DemoExpenseReceiptDataSource(store = store),
                    recurringExpenseDataSource = DemoRecurringExpenseDataSource(store = store),
                    feedDataSource = DemoFeedDataSource(store = store),
                    feedSubscriptionDataSource = DemoFeedSubscriptionDataSource(store = store),
                    statementExportDataSource = CommonStatementExportDataSource(),
                    settingsDataSource = settings,
                    paymentHandlesDataSource = paymentHandles,
                    exchangeRateDataSource = DemoExchangeRateDataSource(),
                    gameScoresDataSource = DemoGameScoresDataSource(store = store),
                    houseNotesDataSource = DemoHouseNotesDataSource(store = store),
                    houseActivityDataSource = DemoHouseActivityDataSource(
                        context = store.context,
                    ),
                    savingsDataSource = DemoSavingsDataSource(store = store),
                    dinnerDataSource = DemoDinnerDataSource(store = store),
                    wishlistsDataSource = DemoWishlistsDataSource(store = store),
                    starterMealsDataSource = DemoStarterMealsDataSource(),
                ),
            )
        }
    }
    DisposableEffect(householdGraph) { onDispose { householdGraph.close() } }
    val accountViewModelScope = rememberHostViewModelStoreOwner()
    KoinIsolatedContext(context = accountGraph) {
        val accountViewModel: AccountScreenViewModelContract = koinViewModel(
            key = "preview-account",
            viewModelStoreOwner = accountViewModelScope,
        ) {
            parametersOf(
                AccountScreenViewModelContract.Params(userId = DemoHouseholdStore.USER),
            )
        }
        val navigationState = rememberNavigationState(startRoot = PortalDestination.Household) {
            subclass(PortalDestination.Household::class)
            subclass(PortalDestination.CreateHousehold::class)
            subclass(PortalDestination.JoinHousehold::class)
            subclass(PortalDestination.Account::class)
            subclass(PortalDestination.PaymentOptions::class)
            subclass(PortalDestination.Admin::class)
        }
        val navigator = remember(navigationState) { Navigator(state = navigationState) }
        val hostViewModel: PortalHostViewModelContract = koinViewModel(
            viewModelStoreOwner = accountViewModelScope,
        )
        val hostState by hostViewModel.state.platformCollectAsStateOnStart()
        LaunchedEffect(hostViewModel, store.context.id) {
            hostViewModel.onHouseholdOpened(householdId = store.context.id)
        }
        HandlePortalRedirects(
            redirectTo = hostState.redirectTo,
            navigator = navigator,
            onRedirectHandled = hostViewModel::onNavigationHandled,
        )
        var showHomes by remember { mutableStateOf(false) }
        val openAccount = { navigator.navigateTo(PortalDestination.Account) }
        val accountAction: @Composable () -> Unit = {
            val accountState by accountViewModel.state.collectAsState()
            AccountAvatarButton(
                userId = store.context.userId,
                avatarPath = accountState.profile?.avatarPath,
                nickname = accountState.profile?.nickname.orEmpty(),
                loadingProfile = accountState.loading,
                onAccount = openAccount,
            )
        }
        val portalToolbar: @Composable () -> Unit = {
            val householdPicture by store.picturePath.collectAsState()
            PortalToolbar(
                householdId = store.context.id,
                householdPicturePath = householdPicture,
                householdName = store.context.name,
                onHousehold = { showHomes = true },
                accountAction = accountAction,
            )
        }
        val controller = rememberBottomSheetController()
        RegisterHouseholdsBottomSheets(
            controller = controller,
            choices = stores.values.filter { it.isMine() }.map { it.toChoice() }.toImmutableList(),
            currentHouseholdId = store.context.id,
            loading = false,
            error = null,
            onSelect = { household ->
                showHomes = false
                onSelect(household.id)
            },
            onCreate = {
                showHomes = false
                navigator.navigateTo(PortalDestination.CreateHousehold)
            },
            onJoin = {
                showHomes = false
                navigator.navigateTo(PortalDestination.JoinHousehold)
            },
            onRetry = {},
            onDismissError = {},
        )
        HandleBottomSheet(
            controller = controller,
            sheet = if (showHomes) HouseholdsSheets.Chooser else null,
        )
        BottomSheetLayout(controller = controller, onDismissed = { showHomes = false }) {
            DefaultNavDisplay(
                navigator = navigator,
                navigationState = navigationState,
            ) { destination ->
                when (destination) {
                    PortalDestination.Household ->
                        // Mirrors PortalHost: other details get fresh screens and ViewModels.
                        key(store.context) {
                            CompositionLocalProvider(
                                LocalViewModelStoreOwner provides
                                    rememberScopedViewModelStoreOwner(scope = householdGraph),
                            ) {
                                KoinIsolatedContext(context = householdGraph) {
                                    HouseholdHost(
                                        context = store.context,
                                        portalToolbar = portalToolbar,
                                        accountAction = accountAction,
                                        onAccount = openAccount,
                                        onSwitchHousehold = { showHomes = true },
                                        onHouseholdExited = { _, _ ->
                                            val next = stores.values.firstOrNull { it.isMine() }
                                            if (next == null) onSignOut()
                                            else onSelect(next.context.id)
                                        },
                                    )
                                }
                            }
                        }
                    PortalDestination.PaymentOptions ->
                        PaymentOptionsPage(
                            userId = DemoHouseholdStore.USER,
                            onBack = navigator::goBack,
                        )
                    PortalDestination.Admin -> AdminPage(onBack = navigator::goBack)
                    PortalDestination.Account ->
                        AccountPage(
                            viewModel = accountViewModel,
                            email = DEMO_EMAIL,
                            onBack = navigator::goBack,
                            onSignOut = onSignOut,
                            onAdmin = { navigator.navigateTo(PortalDestination.Admin) },
                            onPaymentOptions = {
                                navigator.navigateTo(PortalDestination.PaymentOptions)
                            },
                            signingOut = signingOut,
                            signOutError = signOutError,
                            onSignOutDismissed = onSignOutDismissed,
                        )
                    PortalDestination.CreateHousehold ->
                        CreateHouseholdScreen(
                            viewModel = koinViewModel(),
                            onCreated = { navigator.goBack() },
                            onBack = navigator::goBack,
                        )
                    PortalDestination.JoinHousehold ->
                        JoinHouseholdScreen(
                            viewModel = koinViewModel(),
                            onJoined = navigator::goBack,
                            onBack = navigator::goBack,
                        )
                }
            }
        }
    }
}

private fun DemoHouseholdStore.isMine(): Boolean =
    !deleted.value && members.any { it.id == context.userId && it.active }

private fun DemoHouseholdStore.toChoice(): HouseholdChoiceUi =
    HouseholdChoiceUi(
        household = HouseholdDomain(
            id = context.id,
            name = context.name,
            currency = context.currency,
            timeZone = context.timeZone,
            imagePath = picturePath.value,
        ),
        others = members
            .filter { it.active && it.id != context.userId }
            .map { it.name }
            .toImmutableList(),
    )
