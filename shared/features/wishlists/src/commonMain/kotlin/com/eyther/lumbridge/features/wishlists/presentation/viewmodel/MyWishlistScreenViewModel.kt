package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.toAmountInput
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.DeleteWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishlistProfileUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishReceivedUseCase
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_deleted
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_saved
import com.eyther.lumbridge.features.wishlists.presentation.mapper.toPriceMinor
import com.eyther.lumbridge.features.wishlists.presentation.model.MyWishlistSheetUi
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.MyWishlistScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.MyWishlistState
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsPageState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

private const val TAG = "MyWishlistScreenViewModel"

/** Your own list: what is on it, what you got, and who may look. Never who takes what. */
@OptIn(ExperimentalCoroutinesApi::class)
class MyWishlistScreenViewModel(
    private val getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val saveWishUseCase: SaveWishUseCase,
    private val setWishReceivedUseCase: SetWishReceivedUseCase,
    private val deleteWishUseCase: DeleteWishUseCase,
    private val saveWishlistProfileUseCase: SaveWishlistProfileUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : MyWishlistScreenViewModelContract() {
    private val sheetInput = MutableStateFlow<MyWishlistSheetUi?>(null)
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        MyWishlistState(
            page = WishlistsPageState(
                userId = context.userId,
                currency = context.currency,
                today = today(context.timeZone),
            ),
        ),
    )
        .observeWith(viewModelScope) { state ->
            sheetInput.updateState(state) { input ->
                copy(
                    sheet = input,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getWishlistsStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.page.loading || state.value.page.refreshing,
                        )
                }
                // The page may stay open past midnight.
                .map { result -> result to today(context.timeZone) }
                .updateState(state) { (result, today) ->
                    copy(
                        page = page.withLists(result = result, today = today),
                    )
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getMembersStreamUseCase(householdId = context.id) }
                .updateState(state) { result ->
                    copy(
                        page = page.withMembers(result = result),
                    )
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.page.refreshing) return
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.refreshing(),
            )
        }
        refreshRequests.update { oldState -> oldState + 1 }
    }

    override fun onAddWish() {
        logManager.debug(TAG, "📝 onAddWish()")

        openSheet(
            sheet = MyWishlistSheetUi.Wish(
                wish = WishDomain(id = newId(), ownerId = context.userId, title = ""),
                price = "",
            ),
        )
    }

    override fun onEditWish(wish: WishDomain) {
        logManager.debug(TAG, "📝 onEditWish(wish(${wish.id}))")

        openSheet(
            sheet = MyWishlistSheetUi.Wish(
                wish = wish,
                price = wish.priceMinor.toAmountInput(currency = context.currency),
            ),
        )
    }

    override fun onSheet(sheet: MyWishlistSheetUi) {
        logManager.debug(TAG, "📝 onSheet()")

        openSheet(sheet = sheet)
    }

    override fun onWishChanged(form: MyWishlistSheetUi.Wish) {
        logManager.debug(TAG, "📝 onWishChanged()")

        if (state.value.page.busy) return
        val wish = form.wish.copy(
            title = form.wish.title.take(WishDomain.MAX_TITLE_LENGTH),
            detail = form.wish.detail.take(WishDomain.MAX_DETAIL_LENGTH),
            link = form.wish.link.take(WishDomain.MAX_LINK_LENGTH),
        )
        sheetInput.value = form.copy(wish = wish)
    }

    override fun onSaveWish() {
        logManager.debug(TAG, "📝 onSaveWish()")

        val form = state.value.sheet
        if (form !is MyWishlistSheetUi.Wish) return
        perform(message = Res.string.wish_saved, onSaved = { sheetInput.value = null }) {
            safeCall {
                val price = form.price.toPriceMinor(currency = context.currency)
                saveWishUseCase(wish = form.wish.copy(priceMinor = price)).getOrThrow()
            }
        }
    }

    override fun onCloseSheet() {
        logManager.debug(TAG, "📝 onCloseSheet()")

        if (state.value.page.busy) return
        sheetInput.value = null
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
            )
        }
    }

    override fun onReceived(wishId: String, received: Boolean) {
        logManager.debug(TAG, "📝 onReceived(received($received))")

        perform(message = null) {
            setWishReceivedUseCase(wishId = wishId, received = received)
        }
    }

    override fun onVisibleTo(memberId: String, visible: Boolean) {
        logManager.debug(TAG, "📝 onVisibleTo(visible($visible))")

        saveProfile { profile ->
            profile.copy(
                hiddenFrom = if (visible) profile.hiddenFrom - memberId
                else profile.hiddenFrom + memberId,
            )
        }
    }

    override fun onDeleteWish(wish: WishDomain) {
        logManager.debug(TAG, "📝 onDeleteWish(wish(${wish.id}))")

        if (state.value.page.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
                deleting = wish,
            )
        }
    }

    override fun onConfirmDelete() {
        logManager.debug(TAG, "📝 onConfirmDelete()")

        val wish = state.value.deleting ?: return
        perform(
            message = Res.string.wish_deleted,
            onSaved = {
                sheetInput.value = null
                closeQuestion()
            },
        ) {
            deleteWishUseCase(wishId = wish.id)
        }
    }

    override fun onDismissDelete() {
        logManager.debug(TAG, "📝 onDismissDelete()")

        if (!state.value.page.busy) closeQuestion()
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
            )
        }
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    private fun openSheet(sheet: MyWishlistSheetUi) {
        if (state.value.page.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
            )
        }
        sheetInput.value = sheet
    }

    private fun closeQuestion() {
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
                deleting = null,
            )
        }
    }

    private fun saveProfile(change: (profile: WishlistProfileDomain) -> WishlistProfileDomain) {
        // Before the lists came, the usual settings would replace the real ones.
        if (!state.value.page.loaded) return
        val profile = change(state.value.page.myProfile)
        perform(
            message = null,
            onSaved = {
                // The next change builds on this one, even before the lists have loaded again.
                mutableState.update { oldState ->
                    val lists = oldState.page.lists.withProfile(profile = profile)
                    oldState.copy(
                        page = oldState.page.withChangedLists(lists = lists),
                    )
                }
            },
        ) {
            saveWishlistProfileUseCase(profile = profile)
        }
    }

    /** Runs one write. A failure stays on the page to try again. */
    private fun perform(
        message: StringResource?,
        onSaved: () -> Unit = {},
        write: suspend () -> AppResult<Unit>,
    ) {
        if (state.value.page.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.saving(),
            )
        }
        launch {
            val result = write()
            if (result is AppResult.Success) onSaved()
            mutableState.update { oldState ->
                oldState.copy(
                    page = oldState.page.saved(result = result),
                )
            }
            if (result is AppResult.Success) message?.let(::showFeedback)
        }
    }

    private fun showFeedback(message: StringResource) {
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withFeedback(message = TextResource.Resource(message)),
            )
        }
        feedbackJob?.cancel()
        feedbackJob = launch {
            delay(DEFAULT_ALERT_DURATION)
            clearFeedback()
        }
    }

    private fun clearFeedback() {
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withFeedback(message = null),
            )
        }
    }
}
