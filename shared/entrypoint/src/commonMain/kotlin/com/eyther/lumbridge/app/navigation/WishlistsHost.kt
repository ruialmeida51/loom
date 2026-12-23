package com.eyther.lumbridge.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterGiftIdeaFormBottomSheets
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterGiftIdeasBottomSheets
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterMyWishlistBottomSheets
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterWishBottomSheets
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterWishlistsBottomSheets
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.HostFeedback
import com.eyther.lumbridge.app.navigation.model.WishlistsDestination
import com.eyther.lumbridge.app.navigation.model.sheet.WishlistsSheets
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.wishlists.presentation.model.MyWishlistSheetUi
import com.eyther.lumbridge.features.wishlists.presentation.screen.GiftIdeasScreen
import com.eyther.lumbridge.features.wishlists.presentation.screen.MyWishlistScreen
import com.eyther.lumbridge.features.wishlists.presentation.screen.PersonWishlistScreen
import com.eyther.lumbridge.features.wishlists.presentation.screen.WishScreen
import com.eyther.lumbridge.features.wishlists.presentation.screen.WishlistsScreen
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.GiftIdeasScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.MyWishlistScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.PersonWishlistScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsHostViewModelContract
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
import org.koin.core.parameter.parametersOf

/** Everyone's lists, one wish, and the ideas kept for somebody. */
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
    val ideaController = rememberBottomSheetController()
    val hostViewModel: WishlistsHostViewModelContract = koinViewModel()
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
    RegisterGiftIdeaFormBottomSheets(controller = ideaController, viewModel = hostViewModel)
    HandleBottomSheet(
        controller = ideaController,
        sheet = if (hostState.idea == null) null else WishlistsSheets.Idea,
    )
    BottomSheetLayout(
        controller = ideaController,
        dismissEnabled = !hostState.busy,
        onDismissed = hostViewModel::onCloseIdea,
    ) {
        HostFeedback(
            message = hostState.feedback,
            onDismiss = hostViewModel::onFeedbackDismissed,
        ) {
            HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
                when (key) {
                    WishlistsDestination.Overview -> {
                        val viewModel: WishlistsScreenViewModelContract = koinViewModel()
                        val listsState by viewModel.state.platformCollectAsStateOnStart()
                        val controller = rememberBottomSheetController()
                        RegisterWishlistsBottomSheets(
                            controller = controller,
                            viewModel = viewModel,
                        )
                        HandleBottomSheet(
                            controller = controller,
                            sheet = if (listsState.birthdayInput == null) null
                            else WishlistsSheets.Birthday,
                        )
                        BottomSheetLayout(
                            controller = controller,
                            dismissEnabled = !listsState.page.busy,
                            onDismissed = viewModel::onCloseBirthday,
                        ) {
                            FlowScaffold(
                                title = stringResource(Res.string.toolbar_wishlists),
                                onBack = onBack,
                                backEnabled = !listsState.page.busy,
                            ) {
                                WishlistsScreen(
                                    viewModel = viewModel,
                                    onPerson = {
                                        navigator.navigateTo(WishlistsDestination.Person(it))
                                    },
                                    onMine = { navigator.navigateTo(WishlistsDestination.Mine) },
                                    onIdeas = {
                                        navigator.navigateTo(WishlistsDestination.Ideas(it))
                                    },
                                )
                            }
                        }
                        BusyNavigationGuard(busy = listsState.page.busy)
                    }
                    WishlistsDestination.Mine -> {
                        val viewModel: MyWishlistScreenViewModelContract = koinViewModel()
                        val mineState by viewModel.state.platformCollectAsStateOnStart()
                        val controller = rememberBottomSheetController()
                        RegisterMyWishlistBottomSheets(
                            controller = controller,
                            viewModel = viewModel,
                        )
                        HandleBottomSheet(
                            controller = controller,
                            sheet = mineState.sheet?.toDestination(),
                        )
                        BottomSheetLayout(
                            controller = controller,
                            dismissEnabled = !mineState.page.busy,
                            onDismissed = viewModel::onCloseSheet,
                        ) {
                            FlowScaffold(
                                title = stringResource(Res.string.toolbar_my_wishlist),
                                onBack = navigator::goBack,
                                backEnabled = !mineState.page.busy,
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
                        }
                        BusyNavigationGuard(busy = mineState.page.busy)
                    }
                    is WishlistsDestination.Person -> {
                        val viewModel: PersonWishlistScreenViewModelContract = koinViewModel {
                            parametersOf(
                                PersonWishlistScreenViewModelContract.Params(
                                    personId = key.memberId,
                                ),
                            )
                        }
                        val theirState by viewModel.state.platformCollectAsStateOnStart()
                        FlowScaffold(
                            title = theirState.person
                                ?.let { stringResource(Res.string.toolbar_their_wishlist, it.name) }
                                .orEmpty(),
                            onBack = navigator::goBack,
                            backEnabled = !theirState.page.busy,
                        ) {
                            PersonWishlistScreen(
                                viewModel = viewModel,
                                onWish = { navigator.navigateTo(WishlistsDestination.Wish(it)) },
                                onIdea = { person ->
                                    hostViewModel.onAddIdea(
                                        person = person,
                                        coGivers = theirState.coGivers,
                                    )
                                },
                            )
                        }
                        BusyNavigationGuard(busy = theirState.page.busy)
                    }
                    is WishlistsDestination.Wish -> {
                        val viewModel: WishScreenViewModelContract = koinViewModel {
                            parametersOf(WishScreenViewModelContract.Params(wishId = key.wishId))
                        }
                        val wishState by viewModel.state.platformCollectAsStateOnStart()
                        val wish = wishState.wish
                        val owner = wishState.owner
                        val controller = rememberBottomSheetController()
                        RegisterWishBottomSheets(controller = controller, viewModel = viewModel)
                        HandleBottomSheet(
                            controller = controller,
                            sheet = if (wishState.partInput == null) null else WishlistsSheets.Part,
                        )
                        BottomSheetLayout(
                            controller = controller,
                            dismissEnabled = !wishState.page.busy,
                            onDismissed = viewModel::onClosePart,
                        ) {
                            FlowScaffold(
                                title = if (wish == null || owner == null) ""
                                else stringResource(
                                    Res.string.toolbar_wish,
                                    wish.title,
                                    owner.name,
                                ),
                                onBack = navigator::goBack,
                                backEnabled = !wishState.page.busy,
                            ) {
                                WishScreen(viewModel = viewModel)
                            }
                        }
                        BusyNavigationGuard(busy = wishState.page.busy)
                    }
                    is WishlistsDestination.Ideas -> {
                        val viewModel: GiftIdeasScreenViewModelContract = koinViewModel {
                            parametersOf(
                                GiftIdeasScreenViewModelContract.Params(personId = key.memberId),
                            )
                        }
                        val ideasState by viewModel.state.platformCollectAsStateOnStart()
                        val controller = rememberBottomSheetController()
                        RegisterGiftIdeasBottomSheets(
                            controller = controller,
                            viewModel = viewModel,
                        )
                        HandleBottomSheet(
                            controller = controller,
                            sheet = if (ideasState.showsSharing) WishlistsSheets.SharedIdeas
                            else null,
                        )
                        BottomSheetLayout(
                            controller = controller,
                            dismissEnabled = !ideasState.page.busy,
                            onDismissed = viewModel::onCloseSharing,
                        ) {
                            FlowScaffold(
                                title = ideasState.person
                                    ?.let { stringResource(Res.string.toolbar_ideas_for, it.name) }
                                    .orEmpty(),
                                onBack = navigator::goBack,
                                backEnabled = !ideasState.page.busy,
                                actions = {
                                    ideasState.person?.let { person ->
                                        HeadingAction(
                                            modifier = Modifier.testTag("add_idea"),
                                            glyph = Glyph.PLUS,
                                            label = stringResource(Res.string.toolbar_new_idea),
                                            onClick = {
                                                hostViewModel.onAddIdea(
                                                    person = person,
                                                    coGivers = ideasState.coGivers,
                                                )
                                            },
                                        )
                                    }
                                },
                            ) {
                                GiftIdeasScreen(
                                    viewModel = viewModel,
                                    onIdea = { idea, person ->
                                        hostViewModel.onEditIdea(
                                            idea = idea,
                                            person = person,
                                            coGivers = ideasState.coGivers,
                                        )
                                    },
                                )
                            }
                        }
                        BusyNavigationGuard(busy = ideasState.page.busy)
                    }
                }
            }
        }
    }
    hostState.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = hostState.busy,
            confirmationTag = "confirm_delete_idea",
            onConfirm = hostViewModel::onConfirmDelete,
            onDismiss = hostViewModel::onDismissDelete,
            error = hostState.error,
        )
    }
}

private fun MyWishlistSheetUi.toDestination(): WishlistsSheets =
    when (this) {
        is MyWishlistSheetUi.Wish -> WishlistsSheets.Wish
        MyWishlistSheetUi.Received -> WishlistsSheets.Received
        MyWishlistSheetUi.Visibility -> WishlistsSheets.Visibility
    }
