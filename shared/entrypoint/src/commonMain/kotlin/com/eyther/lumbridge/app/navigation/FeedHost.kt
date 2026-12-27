package com.eyther.lumbridge.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterFeedBottomSheets
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterFeedSubscriptionsBottomSheets
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.model.FeedDestination
import com.eyther.lumbridge.app.navigation.model.sheet.FeedSheets
import com.eyther.lumbridge.app.navigation.model.sheet.FeedSubscriptionSheets
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.feed.presentation.screen.FeedScreen
import com.eyther.lumbridge.features.feed.presentation.screen.FeedSubscriptionsScreen
import com.eyther.lumbridge.features.feed.presentation.viewmodel.contracts.FeedScreenViewModelContract
import com.eyther.lumbridge.features.feed.presentation.viewmodel.contracts.FeedSubscriptionsScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_feed
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_feed_subscriptions
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_refresh
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Both Home and More open the same feed workflow, returning to their own parent. */
@Composable
internal fun FeedHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = FeedDestination.Articles) {
        subclass(FeedDestination.Articles::class)
        subclass(FeedDestination.Subscriptions::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val feedViewModel: FeedScreenViewModelContract = koinViewModel()
    val destination = state.getActiveBackStack()?.lastOrNull()
    var wasManaging by remember { mutableStateOf(false) }
    LaunchedEffect(destination) {
        if (destination == FeedDestination.Articles && wasManaging) feedViewModel.onSourcesChanged()
        wasManaging = destination == FeedDestination.Subscriptions
    }
    val uriHandler = LocalUriHandler.current
    HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { destination ->
        when (destination) {
            FeedDestination.Articles -> {
                val feedState by feedViewModel.state.platformCollectAsStateOnStart()
                val controller = rememberBottomSheetController()
                RegisterFeedBottomSheets(controller = controller, viewModel = feedViewModel)
                HandleBottomSheet(
                    controller = controller,
                    sheet = if (feedState.showFollow) FeedSheets.FollowFeed else null,
                )
                FlowScaffold(
                    title = stringResource(Res.string.toolbar_feed),
                    onBack = onBack,
                    actions = {
                        ActionMenu(
                            modifier = Modifier.testTag("feed_menu"),
                            heading = true,
                            items = listOf(
                                ActionMenuItem(
                                    text = TextResource.Resource(
                                        Res.string.toolbar_feed_subscriptions,
                                    ),
                                    onClick = {
                                        navigator.navigateTo(FeedDestination.Subscriptions)
                                    },
                                ),
                                ActionMenuItem(
                                    text = TextResource.Resource(Res.string.toolbar_refresh),
                                    enabled = !feedState.refreshing,
                                    onClick = feedViewModel::onRetry,
                                ),
                            ),
                        )
                    },
                ) {
                    BottomSheetLayout(
                        controller = controller,
                        dismissEnabled = !feedState.busy,
                        onDismissed = { feedViewModel.onFollowSheetVisibilityChanged(false) },
                    ) {
                        FeedScreen(
                            viewModel = feedViewModel,
                            onOpen = { link -> runCatching { uriHandler.openUri(link) } },
                        )
                    }
                }
            }
            FeedDestination.Subscriptions -> {
                val viewModel: FeedSubscriptionsScreenViewModelContract = koinViewModel()
                val subscriptionsState by viewModel.state.platformCollectAsStateOnStart()
                val controller = rememberBottomSheetController()
                RegisterFeedSubscriptionsBottomSheets(
                    controller = controller,
                    viewModel = viewModel,
                )
                HandleBottomSheet(
                    controller = controller,
                    sheet = if (subscriptionsState.showForm) FeedSubscriptionSheets.Form else null,
                )
                FlowScaffold(
                    title = stringResource(
                        Res.string.toolbar_feed_subscriptions,
                    ),
                    onBack = navigator::goBack,
                ) {
                    BottomSheetLayout(
                        controller = controller,
                        dismissEnabled = !subscriptionsState.busy,
                        onDismissed = viewModel::onCloseForm,
                    ) {
                        FeedSubscriptionsScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
