package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.expenses.domain.model.toAmountInput
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "MyWishlistScreenViewModel"

/** Your own list: what is on it, what you got, and who may look. Never who takes what. */
class MyWishlistScreenViewModel(
    getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    getMembersStreamUseCase: GetMembersStreamUseCase,
    private val saveWishUseCase: SaveWishUseCase,
    private val setWishReceivedUseCase: SetWishReceivedUseCase,
    private val deleteWishUseCase: DeleteWishUseCase,
    private val saveWishlistProfileUseCase: SaveWishlistProfileUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : MyWishlistScreenViewModelContract() {
    private val sheetInput = MutableStateFlow<MyWishlistSheetUi?>(null)
    private val page = WishlistsPageLogic(
        scope = viewModelScope,
        getWishlistsStreamUseCase = getWishlistsStreamUseCase,
        getMembersStreamUseCase = getMembersStreamUseCase,
        context = context,
    )
    private val mutableState = MutableStateFlow(
        MyWishlistState(
            page = page.state.value,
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
            page.state.updateState(state) { latest ->
                copy(
                    page = latest,
                )
            }
        }

    override val state = mutableState.asStateFlow()

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        page.refresh()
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

        if (page.state.value.busy) return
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
        page.save(message = Res.string.wish_saved, onSaved = { sheetInput.value = null }) {
            safeCall {
                val price = form.price.toPriceMinor(currency = context.currency)
                saveWishUseCase(wish = form.wish.copy(priceMinor = price)).getOrThrow()
            }
        }
    }

    override fun onCloseSheet() {
        logManager.debug(TAG, "📝 onCloseSheet()")

        if (page.state.value.busy) return
        sheetInput.value = null
        page.clearError()
    }

    override fun onReceived(wishId: String, received: Boolean) {
        logManager.debug(TAG, "📝 onReceived(received($received))")

        page.save(message = null) {
            setWishReceivedUseCase(wishId = wishId, received = received)
        }
    }

    override fun onVisibleTo(memberId: String, visible: Boolean) {
        logManager.debug(TAG, "📝 onVisibleTo(visible($visible))")

        page.saveProfile(
            message = null,
            change = { profile ->
                profile.copy(
                    hiddenFrom = if (visible) profile.hiddenFrom - memberId
                    else profile.hiddenFrom + memberId,
                )
            },
        ) { profile ->
            saveWishlistProfileUseCase(profile = profile)
        }
    }

    override fun onDeleteWish(wish: WishDomain) {
        logManager.debug(TAG, "📝 onDeleteWish(wish(${wish.id}))")

        if (page.state.value.busy) return
        page.clearError()
        mutableState.update { oldState ->
            oldState.copy(
                deleting = wish,
            )
        }
    }

    override fun onConfirmDelete() {
        logManager.debug(TAG, "📝 onConfirmDelete()")

        val wish = state.value.deleting ?: return
        page.save(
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

        if (!page.state.value.busy) closeQuestion()
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        page.clearError()
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        page.dismissFeedback()
    }

    private fun openSheet(sheet: MyWishlistSheetUi) {
        if (page.state.value.busy) return
        page.clearError()
        sheetInput.value = sheet
    }

    private fun closeQuestion() {
        page.clearError()
        mutableState.update { oldState ->
            oldState.copy(
                deleting = null,
            )
        }
    }
}
