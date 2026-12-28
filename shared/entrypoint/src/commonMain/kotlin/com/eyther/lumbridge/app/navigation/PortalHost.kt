package com.eyther.lumbridge.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterHouseholdsBottomSheets
import com.eyther.lumbridge.app.navigation.components.AccountAvatarButton
import com.eyther.lumbridge.app.navigation.components.HandlePortalRedirects
import com.eyther.lumbridge.app.navigation.components.PortalToolbar
import com.eyther.lumbridge.app.navigation.model.PortalDestination
import com.eyther.lumbridge.app.navigation.model.sheet.HouseholdsSheets
import com.eyther.lumbridge.app.navigation.page.AccountPage
import com.eyther.lumbridge.app.navigation.page.AdminPage
import com.eyther.lumbridge.app.navigation.page.PaymentOptionsPage
import com.eyther.lumbridge.core.data.network.SupabaseAccess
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
import com.eyther.lumbridge.di.accountModules
import com.eyther.lumbridge.di.householdModules
import com.eyther.lumbridge.features.account.domain.datasource.ProfileDataSource
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.AccountScreenViewModelContract
import com.eyther.lumbridge.features.analytics.domain.datasource.AnalyticsDataSource
import com.eyther.lumbridge.features.diagnostics.domain.datasource.DiagnosticsDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExchangeRateDataSource
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.presentation.screen.CreateHouseholdScreen
import com.eyther.lumbridge.features.household.presentation.screen.JoinHouseholdScreen
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdScreenViewModelContract
import com.eyther.lumbridge.features.settings.domain.datasource.SettingsDataSource
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.PortalHostViewModelContract
import kotlinx.serialization.modules.subclass
import org.koin.compose.KoinIsolatedContext
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication

/** The user graph outlives household routes, including users who have not joined a household. */
@Composable
internal fun PortalHost(
    userId: String,
    email: String,
    context: HouseholdContextDomain?,
    access: SupabaseAccess,
    householdDataSource: HouseholdDataSource,
    profileDataSource: ProfileDataSource,
    analyticsDataSource: AnalyticsDataSource,
    diagnosticsDataSource: DiagnosticsDataSource,
    exchangeRateDataSource: ExchangeRateDataSource,
    onSelect: (household: HouseholdDomain) -> Unit,
    onSignOut: () -> Unit,
    onHouseholdExited: (householdId: String, explicit: Boolean) -> Unit,
    signingOut: Boolean = false,
    signOutError: TextResource? = null,
    onSignOutDismissed: () -> Unit = {},
) {
    val accountGraph = remember(userId) {
        koinApplication {
            modules(
                accountModules(
                    userId = userId,
                    access = access,
                    profileDataSource = profileDataSource,
                    householdDataSource = householdDataSource,
                    analyticsDataSource = analyticsDataSource,
                    diagnosticsDataSource = diagnosticsDataSource,
                ),
            )
        }
    }
    DisposableEffect(accountGraph) { onDispose { accountGraph.close() } }
    val householdGraph = remember(context) {
        context?.let { selected ->
            koinApplication {
                modules(
                    householdModules(
                        context = selected,
                        access = access,
                        householdDataSource = householdDataSource,
                        analyticsDataSource = analyticsDataSource,
                        settingsDataSource = accountGraph.koin.get<SettingsDataSource>(),
                        exchangeRateDataSource = exchangeRateDataSource,
                    ),
                )
            }
        }
    }
    DisposableEffect(householdGraph) { onDispose { householdGraph?.close() } }
    val accountViewModelScope = rememberHostViewModelStoreOwner()
    KoinIsolatedContext(context = accountGraph) {
        val accountViewModel: AccountScreenViewModelContract = koinViewModel(
            key = "account-$userId",
            viewModelStoreOwner = accountViewModelScope,
        ) {
            parametersOf(AccountScreenViewModelContract.Params(userId = userId))
        }
        // The toolbar renders inside the household graph, so its household list is resolved here.
        val householdsViewModel: HouseholdScreenViewModelContract = koinViewModel(
            key = "toolbar-households-$userId",
            viewModelStoreOwner = accountViewModelScope,
        ) {
            parametersOf(HouseholdScreenViewModelContract.Params(userId = userId))
        }
        val state = rememberNavigationState(startRoot = PortalDestination.Household) {
            subclass(PortalDestination.Household::class)
            subclass(PortalDestination.CreateHousehold::class)
            subclass(PortalDestination.JoinHousehold::class)
            subclass(PortalDestination.Account::class)
            subclass(PortalDestination.PaymentOptions::class)
            subclass(PortalDestination.Admin::class)
        }
        val navigator = remember(state) { Navigator(state = state) }
        val hostViewModel: PortalHostViewModelContract = koinViewModel(
            viewModelStoreOwner = accountViewModelScope,
        )
        val hostState by hostViewModel.state.platformCollectAsStateOnStart()
        LaunchedEffect(hostViewModel, context?.id) {
            hostViewModel.onHouseholdOpened(householdId = context?.id)
        }
        HandlePortalRedirects(
            redirectTo = hostState.redirectTo,
            navigator = navigator,
            onRedirectHandled = hostViewModel::onNavigationHandled,
        )
        val openAccount = { navigator.navigateTo(PortalDestination.Account) }
        val accountAction: @Composable () -> Unit = {
            val accountState by accountViewModel.state.collectAsState()
            AccountAvatarButton(
                userId = userId,
                avatarPath = accountState.profile?.avatarPath,
                nickname = accountState.profile?.nickname.orEmpty(),
                loadingProfile = accountState.loading,
                onAccount = openAccount,
            )
        }
        val openChooser = householdsViewModel::onChooserOpened
        val portalToolbar: @Composable () -> Unit = {
            val householdsState by householdsViewModel.state.collectAsState()
            PortalToolbar(
                householdId = context?.id,
                householdPicturePath = householdsState.items.firstOrNull {
                    it.id == context?.id
                }?.imagePath,
                householdName = context?.name,
                onHousehold = openChooser,
                accountAction = accountAction,
            )
        }
        val chooserState by householdsViewModel.state.collectAsState()
        val controller = rememberBottomSheetController()
        RegisterHouseholdsBottomSheets(
            controller = controller,
            choices = chooserState.choices,
            currentHouseholdId = context?.id,
            loading = chooserState.loading || chooserState.refreshing,
            error = chooserState.error,
            onSelect = { household ->
                householdsViewModel.onChooserClosed()
                onSelect(household)
            },
            onCreate = {
                householdsViewModel.onChooserClosed()
                navigator.navigateTo(PortalDestination.CreateHousehold)
            },
            onJoin = {
                householdsViewModel.onChooserClosed()
                navigator.navigateTo(PortalDestination.JoinHousehold)
            },
            onRetry = householdsViewModel::onRefresh,
            onDismissError = householdsViewModel::onDismissError,
        )
        HandleBottomSheet(
            controller = controller,
            sheet = if (chooserState.showChooser) HouseholdsSheets.Chooser else null,
        )
        BottomSheetLayout(
            controller = controller,
            onDismissed = householdsViewModel::onChooserClosed,
        ) {
            DefaultNavDisplay(navigator = navigator, navigationState = state) { destination ->
                when (destination) {
                    PortalDestination.Household -> {
                        if (context == null || householdGraph == null) {
                            HouseholdSetupHost(
                                userId = userId,
                                onSelect = onSelect,
                                accountAction = accountAction,
                            )
                        } else {
                            // Another household, or this one's details changed, starts every screen
                            // afresh with its own ViewModels, so no screen keeps reading the
                            // previous graph while the ones opened next read the new. The details
                            // are the key because, unlike the graph, they are the same after the
                            // app was closed, which is how a page finds what it had saved.
                            key(context) {
                                CompositionLocalProvider(
                                    LocalViewModelStoreOwner provides
                                        rememberScopedViewModelStoreOwner(scope = householdGraph),
                                ) {
                                    KoinIsolatedContext(context = householdGraph) {
                                        HouseholdHost(
                                            context = context,
                                            portalToolbar = portalToolbar,
                                            accountAction = accountAction,
                                            onAccount = openAccount,
                                            onSwitchHousehold = openChooser,
                                            onHouseholdExited = onHouseholdExited,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    PortalDestination.CreateHousehold ->
                        CreateHouseholdScreen(
                            viewModel = koinViewModel(),
                            onCreated = { household ->
                                onSelect(household)
                                navigator.goBack()
                            },
                            onBack = navigator::goBack,
                        )
                    PortalDestination.JoinHousehold ->
                        JoinHouseholdScreen(
                            viewModel = koinViewModel(),
                            onJoined = {
                                householdsViewModel.onRefresh()
                                navigator.goBack()
                                // The new home is one tap away, next to the one they came from.
                                openChooser()
                            },
                            onBack = navigator::goBack,
                        )
                    PortalDestination.PaymentOptions ->
                        PaymentOptionsPage(userId = userId, onBack = navigator::goBack)
                    PortalDestination.Admin -> AdminPage(onBack = navigator::goBack)
                    PortalDestination.Account ->
                        AccountPage(
                            viewModel = accountViewModel,
                            email = email,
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
                }
            }
        }
    }
}
