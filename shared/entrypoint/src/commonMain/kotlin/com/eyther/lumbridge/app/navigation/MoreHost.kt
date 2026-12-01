package com.eyther.lumbridge.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.model.MoreDestination
import com.eyther.lumbridge.app.navigation.sheet.HouseholdDetailsSheetHost
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsScreenDomain
import com.eyther.lumbridge.features.home.presentation.screen.MemberProfileScreen
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.MemberProfileScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.presentation.screen.HouseholdDetailsScreen
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdDetailsScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.member_profile
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun MoreHost(
    context: HouseholdContextDomain,
    portalToolbar: @Composable () -> Unit,
    onRootChanged: (Boolean) -> Unit,
    onTasks: () -> Unit,
    onHouseholdExited: (Boolean) -> Unit,
) {
    val state =
        rememberNavigationState(startRoot = MoreDestination.Overview) {
            subclass(MoreDestination.Overview::class)
            subclass(MoreDestination.LegacyReminders::class)
            subclass(MoreDestination.Feed::class)
            subclass(MoreDestination.HouseholdDetails::class)
            subclass(MoreDestination.MemberProfile::class)
        }
    val navigator = remember(state) { Navigator(state = state) }
    val destination = state.getActiveBackStack()?.lastOrNull()
    LaunchedEffect(destination) { onRootChanged(destination == MoreDestination.Overview) }
    ScreenAnalyticsEffect(
        screen =
            when (destination) {
                MoreDestination.Overview -> AnalyticsScreenDomain.HOUSEHOLD_DETAILS
                MoreDestination.LegacyReminders -> AnalyticsScreenDomain.TASKS
                MoreDestination.Feed -> AnalyticsScreenDomain.FEED
                is MoreDestination.MemberProfile -> AnalyticsScreenDomain.MEMBER_PROFILE
                else -> null
            },
    )
    HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
        when (key) {
            // House opens straight onto the household: its picture, members, invitation and
            // actions. The feed lives on Home.
            MoreDestination.Overview -> {
                val viewModel: HouseholdDetailsScreenViewModelContract = koinViewModel()
                val detailsState by viewModel.state.platformCollectAsStateOnStart()
                Scaffold(topBar = portalToolbar) { padding ->
                    Box(Modifier.padding(padding).consumeWindowInsets(padding)) {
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
                }
                BusyNavigationGuard(busy = detailsState.busy)
            }
            MoreDestination.Feed -> FeedHost(onBack = navigator::goBack)
            MoreDestination.LegacyReminders ->
                LaunchedEffect(Unit) {
                    navigator.resetTo(MoreDestination.Overview)
                    onTasks()
                }
            // Older saved stacks: details are the House root now.
            MoreDestination.HouseholdDetails ->
                LaunchedEffect(Unit) { navigator.resetTo(MoreDestination.Overview) }
            is MoreDestination.MemberProfile -> {
                val viewModel: MemberProfileScreenViewModelContract =
                    koinViewModel(key = key.memberId) {
                        parametersOf(MemberProfileScreenViewModelContract.Params(key.memberId))
                    }
                val profileState by viewModel.state.platformCollectAsStateOnStart()
                FlowScaffold(
                    title =
                        profileState.profile?.member?.name
                            ?: stringResource(Res.string.member_profile),
                    onBack = navigator::goBack,
                ) {
                    MemberProfileScreen(viewModel = viewModel, onTasks = onTasks)
                }
            }
        }
    }
}
