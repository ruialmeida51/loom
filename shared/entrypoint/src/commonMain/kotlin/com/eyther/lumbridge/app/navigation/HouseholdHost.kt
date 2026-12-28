package com.eyther.lumbridge.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.eyther.lumbridge.app.navigation.model.HouseholdDestination
import com.eyther.lumbridge.app.navigation.model.HouseholdTab
import com.eyther.lumbridge.app.navigation.page.TasksPage
import com.eyther.lumbridge.core.navigation.composables.navigation3.DefaultNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.HouseholdHostViewModelContract
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.HouseholdHostViewModelContract.RedirectTo
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * The tabs of one household. [accountAction] is the way to the user's own page, at the end of every
 * tab's heading; [onAccount] opens the same page from their face in House.
 */
@Composable
fun HouseholdHost(
    context: HouseholdContextDomain,
    portalToolbar: @Composable () -> Unit,
    accountAction: @Composable () -> Unit,
    onAccount: () -> Unit,
    onSwitchHousehold: () -> Unit,
    onHouseholdExited: (householdId: String, explicit: Boolean) -> Unit,
) {
    val roots = HouseholdTab.entries.map { it.destination }.toSet()
    val state = rememberNavigationState(startRoot = HouseholdDestination.Home, roots = roots) {
        subclass(HouseholdDestination.Home::class)
        subclass(HouseholdDestination.Shopping::class)
        subclass(HouseholdDestination.Balances::class)
        subclass(HouseholdDestination.Tasks::class)
        subclass(HouseholdDestination.More::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val colors = MaterialTheme.colorScheme
    var showTabs by remember { mutableStateOf(true) }
    val hostViewModel: HouseholdHostViewModelContract = koinViewModel()
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
    val backState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
    NavigationBackHandler(
        state = backState,
        isBackEnabled = state.activeRoot != HouseholdDestination.Home && showTabs,
        onBackCompleted = { navigator.navigateTo(HouseholdDestination.Home) },
    )
    HandleRedirects(
        redirectTo = hostState.redirectTo,
        onOpenTab = navigator::navigateTo,
        onHandled = hostViewModel::onNavigationHandled,
    )
    Scaffold(
        bottomBar = {
            if (showTabs)
                BoxWithConstraints {
                    val tabWidth = maxWidth / roots.size
                    LoomDivider()
                    NavigationBar(
                        modifier = Modifier.padding(top = 1.dp),
                        containerColor = colors.surfaceContainerLow,
                        tonalElevation = 0.dp,
                    ) {
                        HouseholdTab.entries.forEach { tab ->
                            val selected = state.activeRoot == tab.destination
                            NavigationBarItem(
                                modifier = Modifier.testTag(
                                    "navigation_${tab.name.lowercase()}",
                                ),
                                selected = selected,
                                onClick = { navigator.navigateTo(tab.destination) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = colors.primaryContainer,
                                    selectedTextColor = colors.onPrimaryContainer,
                                    unselectedTextColor = colors.onSurfaceVariant,
                                ),
                                icon = {
                                    LoomIcon(
                                        glyph = tab.glyph,
                                        tint = if (selected) {
                                            colors.onPrimaryContainer
                                        } else {
                                            colors.onSurfaceVariant
                                        },
                                    )
                                },
                                label = {
                                    Text(
                                        // Use the full tab width before truncating accessible
                                        // larger text.
                                        modifier = Modifier
                                            .wrapContentWidth(unbounded = true)
                                            .widthIn(max = tabWidth),
                                        text = stringResource(tab.label),
                                        fontWeight = if (selected) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Medium
                                        },
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }
        },
    ) { padding ->
        // House draws its own sky up to the top edge; every other tab starts below the status bar.
        val direction = LocalLayoutDirection.current
        val top = PaddingValues(top = padding.calculateTopPadding())
        val sides = PaddingValues(
            start = padding.calculateStartPadding(direction),
            end = padding.calculateEndPadding(direction),
            bottom = padding.calculateBottomPadding(),
        )
        DefaultNavDisplay(
            modifier = Modifier.padding(sides).consumeWindowInsets(sides).fillMaxSize(),
            navigator = navigator,
            navigationState = state,
        ) { destination ->
            Box(
                if (destination == HouseholdDestination.More) {
                    Modifier
                } else {
                    Modifier.padding(top).consumeWindowInsets(top)
                },
            ) {
                when (destination) {
                    HouseholdDestination.Home ->
                        HomeHost(
                            context = context,
                            portalToolbar = portalToolbar,
                            onRootChanged = { showTabs = it },
                            onShopping = { navigator.navigateTo(HouseholdDestination.Shopping) },
                            onPlan = { navigator.navigateTo(HouseholdDestination.Tasks) },
                            onMoney = { navigator.navigateTo(HouseholdDestination.Balances) },
                            onBills = hostViewModel::onOpenBills,
                            onDinner = hostViewModel::onOpenDinner,
                            onSavedExpense = hostViewModel::onOpenSavedExpense,
                            onInvite = { navigator.navigateTo(HouseholdDestination.More) },
                        )
                    HouseholdDestination.Shopping ->
                        ShoppingHost(
                            context = context,
                            accountAction = accountAction,
                            onRootChanged = { showTabs = it },
                            onSavedExpense = hostViewModel::onOpenSavedExpense,
                        )
                    HouseholdDestination.Balances ->
                        BalancesHost(
                            accountAction = accountAction,
                            redirectTo = hostState.redirectTo,
                            onRedirectHandled = hostViewModel::onNavigationHandled,
                            onRootChanged = { showTabs = it },
                        )
                    HouseholdDestination.Tasks ->
                        TasksPage(
                            context = context,
                            accountAction = accountAction,
                            onShown = { showTabs = true },
                            onDinner = hostViewModel::onOpenDinner,
                            onBills = hostViewModel::onOpenBills,
                        )
                    HouseholdDestination.More ->
                        MoreHost(
                            onHouseholdExited = { explicit ->
                                onHouseholdExited(context.id, explicit)
                            },
                            context = context,
                            onSwitchHousehold = onSwitchHousehold,
                            onAccount = onAccount,
                            onRootChanged = { showTabs = it },
                            onTasks = { navigator.navigateTo(HouseholdDestination.Tasks) },
                            redirectTo = hostState.redirectTo,
                            onRedirectHandled = hostViewModel::onNavigationHandled,
                        )
                }
            }
        }
    }
}

/**
 * Shows the tab a redirect belongs to. Money and House open the page inside it themselves and
 * report it as handled then; Plan has nothing further to open.
 */
@Composable
private fun HandleRedirects(
    redirectTo: RedirectTo?,
    onOpenTab: (tab: HouseholdDestination) -> Unit,
    onHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        when (redirectTo) {
            is RedirectTo.Tasks -> {
                onOpenTab(HouseholdDestination.Tasks)
                onHandled()
            }
            is RedirectTo.Money,
            is RedirectTo.Balances,
            is RedirectTo.Bills,
            is RedirectTo.SavedExpense,
            -> onOpenTab(HouseholdDestination.Balances)
            is RedirectTo.Dinner,
            is RedirectTo.Savings,
            is RedirectTo.Wishlists,
            -> onOpenTab(HouseholdDestination.More)
            null -> Unit
        }
    }
}
