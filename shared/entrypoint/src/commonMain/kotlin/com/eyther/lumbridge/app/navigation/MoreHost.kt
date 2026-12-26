package com.eyther.lumbridge.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterNotesBottomSheets
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.model.MoreDestination
import com.eyther.lumbridge.app.navigation.model.sheet.NotesSheets
import com.eyther.lumbridge.app.navigation.sheet.HouseholdDetailsSheetHost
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
import com.eyther.lumbridge.features.home.presentation.screen.HouseScreen
import com.eyther.lumbridge.features.home.presentation.screen.MemberProfileScreen
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HouseScreenViewModelContract
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.MemberProfileScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.presentation.screen.HouseholdDetailsScreen
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdDetailsScreenViewModelContract
import com.eyther.lumbridge.features.notes.presentation.screen.NotesScreen
import com.eyther.lumbridge.features.notes.presentation.viewmodel.contracts.NotesScreenViewModelContract
import com.eyther.lumbridge.games.hub.presentation.navigation.GamesHost
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.HouseholdHostViewModelContract.RedirectTo
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.household_details
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_new_note
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_notes
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun MoreHost(
    context: HouseholdContextDomain,
    onSwitchHousehold: () -> Unit,
    onRootChanged: (isRoot: Boolean) -> Unit,
    onTasks: () -> Unit,
    redirectTo: RedirectTo?,
    onRedirectHandled: () -> Unit,
    onHouseholdExited: (explicit: Boolean) -> Unit,
) {
    val state = rememberNavigationState(startRoot = MoreDestination.Overview) {
        subclass(MoreDestination.Overview::class)
        subclass(MoreDestination.LegacyReminders::class)
        subclass(MoreDestination.Feed::class)
        subclass(MoreDestination.Dinner::class)
        subclass(MoreDestination.Savings::class)
        subclass(MoreDestination.Wishlists::class)
        subclass(MoreDestination.Notes::class)
        subclass(MoreDestination.Games::class)
        subclass(MoreDestination.HouseholdDetails::class)
        subclass(MoreDestination.MemberProfile::class)
    }
    // The invitation opens from House and from the details, over one shared state. It belongs to
    // the tab, so rotating the phone or changing tab does not cut off a change being saved.
    val detailsOwner = checkNotNull(LocalViewModelStoreOwner.current)
    val navigator = remember(state) { Navigator(state = state) }
    val destination = state.getActiveBackStack()?.lastOrNull()
    LaunchedEffect(destination) { onRootChanged(destination == MoreDestination.Overview) }
    HandleRedirects(
        redirectTo = redirectTo,
        navigator = navigator,
        onRedirectHandled = onRedirectHandled,
    )
    ScreenAnalyticsEffect(
        screen = when (destination) {
            MoreDestination.Overview -> AnalyticsScreenDomain.MORE
            MoreDestination.HouseholdDetails -> AnalyticsScreenDomain.HOUSEHOLD_DETAILS
            MoreDestination.LegacyReminders -> AnalyticsScreenDomain.TASKS
            MoreDestination.Feed -> AnalyticsScreenDomain.FEED
            MoreDestination.Dinner -> AnalyticsScreenDomain.DINNER
            MoreDestination.Savings -> AnalyticsScreenDomain.SAVINGS
            MoreDestination.Wishlists -> AnalyticsScreenDomain.WISHLISTS
            is MoreDestination.Notes -> AnalyticsScreenDomain.HOUSE_NOTES
            is MoreDestination.MemberProfile -> AnalyticsScreenDomain.MEMBER_PROFILE
            else -> null
        },
    )
    HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
        when (key) {
            MoreDestination.Overview -> {
                val viewModel: HouseScreenViewModelContract = koinViewModel()
                val detailsViewModel: HouseholdDetailsScreenViewModelContract = koinViewModel(
                    viewModelStoreOwner = detailsOwner,
                )
                val detailsState by detailsViewModel.state.platformCollectAsStateOnStart()
                HouseholdDetailsSheetHost(
                    viewModel = detailsViewModel,
                    onExited = onHouseholdExited,
                ) {
                    HouseScreen(
                        viewModel = viewModel,
                        householdName = context.name,
                        successMessage = detailsState.successMessage,
                        onSwitch = onSwitchHousehold,
                        onPerson = { memberId ->
                            navigator.navigateTo(MoreDestination.MemberProfile(memberId))
                        },
                        onInvite = detailsViewModel::onInviteOpened,
                        onGames = { navigator.navigateTo(MoreDestination.Games) },
                        onDetails = { navigator.navigateTo(MoreDestination.HouseholdDetails) },
                        onDinner = { navigator.navigateTo(MoreDestination.Dinner) },
                        onSavings = { navigator.navigateTo(MoreDestination.Savings) },
                        onWishlists = { navigator.navigateTo(MoreDestination.Wishlists) },
                        onNotes = { navigator.navigateTo(MoreDestination.Notes()) },
                        onNews = { navigator.navigateTo(MoreDestination.Notes(news = true)) },
                    )
                }
            }
            MoreDestination.HouseholdDetails -> {
                val viewModel: HouseholdDetailsScreenViewModelContract = koinViewModel(
                    viewModelStoreOwner = detailsOwner,
                )
                val detailsState by viewModel.state.platformCollectAsStateOnStart()
                FlowScaffold(
                    title = stringResource(Res.string.household_details),
                    onBack = navigator::goBack,
                    backEnabled = !detailsState.busy,
                ) {
                    HouseholdDetailsSheetHost(
                        viewModel = viewModel,
                        onExited = onHouseholdExited,
                    ) {
                        HouseholdDetailsScreen(
                            viewModel = viewModel,
                            context = context,
                            onMember = { memberId ->
                                navigator.navigateTo(MoreDestination.MemberProfile(memberId))
                            },
                        )
                    }
                }
                BusyNavigationGuard(busy = detailsState.busy)
            }
            MoreDestination.Dinner -> DinnerHost(onBack = navigator::goBack)
            MoreDestination.Savings -> SavingsHost(onBack = navigator::goBack)
            MoreDestination.Wishlists -> WishlistsHost(onBack = navigator::goBack)
            is MoreDestination.Notes -> {
                val viewModel: NotesScreenViewModelContract = koinViewModel()
                val notesState by viewModel.state.platformCollectAsStateOnStart()
                val controller = rememberBottomSheetController()
                RegisterNotesBottomSheets(controller = controller, viewModel = viewModel)
                HandleBottomSheet(
                    controller = controller,
                    sheet = if (notesState.form == null) null else NotesSheets.Form,
                )
                BottomSheetLayout(
                    controller = controller,
                    dismissEnabled = !notesState.busy,
                    onDismissed = viewModel::onCloseForm,
                ) {
                    FlowScaffold(
                        title = stringResource(Res.string.toolbar_notes),
                        onBack = navigator::goBack,
                        actions = {
                            HeadingAction(
                                modifier = Modifier.testTag("add_note"),
                                glyph = Glyph.PLUS,
                                label = stringResource(Res.string.toolbar_new_note),
                                onClick = viewModel::onAddNote,
                            )
                        },
                    ) {
                        NotesScreen(viewModel = viewModel, startOnNews = key.news)
                    }
                }
            }
            MoreDestination.Feed -> FeedHost(onBack = navigator::goBack)
            MoreDestination.Games -> GamesHost(onBack = navigator::goBack)
            MoreDestination.LegacyReminders ->
                LaunchedEffect(Unit) {
                    navigator.resetTo(MoreDestination.Overview)
                    onTasks()
                }
            is MoreDestination.MemberProfile -> {
                val viewModel: MemberProfileScreenViewModelContract = koinViewModel(
                    key = key.memberId,
                ) {
                    parametersOf(MemberProfileScreenViewModelContract.Params(key.memberId))
                }
                FlowScaffold(
                    title = "",
                    onBack = navigator::goBack,
                ) {
                    MemberProfileScreen(viewModel = viewModel, onTasks = onTasks)
                }
            }
        }
    }
}

/** Null for what another tab opens. */
private fun RedirectTo.toHousePage(): MoreDestination? =
    when (this) {
        is RedirectTo.Dinner -> MoreDestination.Dinner
        is RedirectTo.Savings -> MoreDestination.Savings
        is RedirectTo.Wishlists -> MoreDestination.Wishlists
        is RedirectTo.Tasks,
        is RedirectTo.Money,
        is RedirectTo.Balances,
        is RedirectTo.Bills,
        is RedirectTo.SavedExpense,
        -> null
    }

@Composable
private fun HandleRedirects(
    redirectTo: RedirectTo?,
    navigator: Navigator,
    onRedirectHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        val page = redirectTo?.toHousePage()
        if (page != null) {
            navigator.resetTo(MoreDestination.Overview)
            navigator.navigateTo(page)
            onRedirectHandled()
        }
    }
}
