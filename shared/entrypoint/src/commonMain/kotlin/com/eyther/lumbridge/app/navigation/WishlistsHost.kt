package com.eyther.lumbridge.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.model.WishlistsDestination
import com.eyther.lumbridge.app.navigation.sheet.WishlistsSheetHost
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.observeCurrentRoute
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.wishlists.presentation.screen.GiftIdeasScreen
import com.eyther.lumbridge.features.wishlists.presentation.screen.MyWishlistScreen
import com.eyther.lumbridge.features.wishlists.presentation.screen.PersonWishlistScreen
import com.eyther.lumbridge.features.wishlists.presentation.screen.WishScreen
import com.eyther.lumbridge.features.wishlists.presentation.screen.WishlistsScreen
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_add_wish
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_ideas_for
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_my_wishlist
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_new_idea
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_their_wishlist
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_wish
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_wishlists
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Everyone's lists and the ideas for them, over one shared state. */
@Composable
internal fun WishlistsHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = WishlistsDestination.Overview) {
        subclass(WishlistsDestination.Overview::class)
        subclass(WishlistsDestination.Mine::class)
        subclass(WishlistsDestination.Person::class)
        subclass(WishlistsDestination.Wish::class)
        subclass(WishlistsDestination.Ideas::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: WishlistsScreenViewModelContract = koinViewModel()
    val lists by viewModel.state.platformCollectAsStateOnStart()
    // A failure belongs to the page it happened on.
    navigator.observeCurrentRoute { viewModel.onDismissError() }
    WishlistsSheetHost(viewModel = viewModel) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                WishlistsDestination.Overview ->
                    FlowScaffold(
                        title = stringResource(Res.string.toolbar_wishlists),
                        onBack = onBack,
                    ) {
                        WishlistsScreen(
                            viewModel = viewModel,
                            onPerson = { navigator.navigateTo(WishlistsDestination.Person(it)) },
                            onMine = { navigator.navigateTo(WishlistsDestination.Mine) },
                            onIdeas = { navigator.navigateTo(WishlistsDestination.Ideas(it)) },
                        )
                    }
                WishlistsDestination.Mine ->
                    FlowScaffold(
                        title = stringResource(Res.string.toolbar_my_wishlist),
                        onBack = navigator::goBack,
                        actions = {
                            HeadingAction(
                                glyph = Glyph.PLUS,
                                label = stringResource(Res.string.toolbar_add_wish),
                                onClick = viewModel::onAddWish,
                            )
                        },
                    ) {
                        MyWishlistScreen(viewModel = viewModel)
                    }
                is WishlistsDestination.Person ->
                    FlowScaffold(
                        title = stringResource(
                            Res.string.toolbar_their_wishlist,
                            lists.member(id = key.memberId)?.name.orEmpty(),
                        ),
                        onBack = navigator::goBack,
                    ) {
                        PersonWishlistScreen(
                            viewModel = viewModel,
                            personId = key.memberId,
                            onWish = { navigator.navigateTo(WishlistsDestination.Wish(it)) },
                        )
                    }
                is WishlistsDestination.Wish -> {
                    val wish = lists.lists.wish(id = key.wishId)
                    val owner = wish?.let { lists.member(id = it.ownerId) }
                    FlowScaffold(
                        title = if (wish == null || owner == null) ""
                        else stringResource(Res.string.toolbar_wish, wish.title, owner.name),
                        onBack = navigator::goBack,
                    ) {
                        WishScreen(viewModel = viewModel, wishId = key.wishId)
                    }
                }
                is WishlistsDestination.Ideas ->
                    FlowScaffold(
                        title = stringResource(
                            Res.string.toolbar_ideas_for,
                            lists.member(id = key.memberId)?.name.orEmpty(),
                        ),
                        onBack = navigator::goBack,
                        actions = {
                            HeadingAction(
                                modifier = Modifier.testTag("add_idea"),
                                glyph = Glyph.PLUS,
                                label = stringResource(Res.string.toolbar_new_idea),
                                onClick = { viewModel.onAddIdea(forUserId = key.memberId) },
                            )
                        },
                    ) {
                        GiftIdeasScreen(viewModel = viewModel, personId = key.memberId)
                    }
            }
        }
    }
}
