package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.expenses.domain.model.toAmountInput
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.errors.WishlistsError
import com.eyther.lumbridge.features.wishlists.domain.usecase.ClaimWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.ReleaseWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.RemindWishGiversUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.RevealWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishBuyerUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishPaidBackUseCase
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_claimed
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_part_saved
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_released
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_reminded
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_shown
import com.eyther.lumbridge.features.wishlists.presentation.mapper.toPriceMinor
import com.eyther.lumbridge.features.wishlists.presentation.model.WishActionUi
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.jetbrains.compose.resources.StringResource

private const val TAG = "WishScreenViewModel"

/** One wish: who is getting it, alone or together, and when they may know. */
class WishScreenViewModel(
    private val params: Params,
    getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    getMembersStreamUseCase: GetMembersStreamUseCase,
    private val claimWishUseCase: ClaimWishUseCase,
    private val releaseWishUseCase: ReleaseWishUseCase,
    private val setWishBuyerUseCase: SetWishBuyerUseCase,
    private val setWishPaidBackUseCase: SetWishPaidBackUseCase,
    private val remindWishGiversUseCase: RemindWishGiversUseCase,
    private val revealWishUseCase: RevealWishUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : WishScreenViewModelContract() {
    private val partInput = MutableStateFlow<String?>(null)
    private val page = WishlistsPageLogic(
        scope = viewModelScope,
        getWishlistsStreamUseCase = getWishlistsStreamUseCase,
        getMembersStreamUseCase = getMembersStreamUseCase,
        context = context,
    )
    private val mutableState = MutableStateFlow(
        WishState(
            page = page.state.value,
            wishId = params.wishId,
        ),
    )
        .observeWith(viewModelScope) { state ->
            partInput.updateState(state) { input ->
                copy(
                    partInput = input,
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

    override fun onTakeWish() {
        logManager.debug(TAG, "📝 onTakeWish()")

        save(message = Res.string.wish_claimed, action = WishActionUi.TAKE) {
            claimWishUseCase(wishId = params.wishId, amountMinor = null)
        }
    }

    override fun onReleaseWish() {
        logManager.debug(TAG, "📝 onReleaseWish()")

        save(
            message = Res.string.wish_released,
            action = WishActionUi.RELEASE,
            onSaved = { partInput.value = null },
        ) {
            releaseWishUseCase(wishId = params.wishId)
        }
    }

    override fun onChipIn() {
        logManager.debug(TAG, "📝 onChipIn()")

        if (page.state.value.busy) return
        val mine = state.value.wish?.claimOf(userId = context.userId)?.amountMinor
        page.clearError()
        partInput.value = mine.toAmountInput(currency = context.currency)
    }

    override fun onPartChanged(amount: String) {
        logManager.debug(TAG, "📝 onPartChanged()")

        if (!page.state.value.busy) partInput.value = amount
    }

    override fun onSavePart() {
        logManager.debug(TAG, "📝 onSavePart()")

        val amount = partInput.value ?: return
        save(message = Res.string.wish_part_saved, onSaved = { partInput.value = null }) {
            safeCall {
                val part = amount.toPriceMinor(currency = context.currency)
                    ?: throw WishlistsError.InvalidPrice()
                claimWishUseCase(wishId = params.wishId, amountMinor = part).getOrThrow()
            }
        }
    }

    override fun onClosePart() {
        logManager.debug(TAG, "📝 onClosePart()")

        if (page.state.value.busy) return
        partInput.value = null
        page.clearError()
    }

    override fun onBuyer(userId: String) {
        logManager.debug(TAG, "📝 onBuyer()")

        save(message = null) {
            setWishBuyerUseCase(wishId = params.wishId, userId = userId)
        }
    }

    override fun onPaidBack(paidBack: Boolean) {
        logManager.debug(TAG, "📝 onPaidBack()")

        save(message = null) {
            setWishPaidBackUseCase(wishId = params.wishId, paidBack = paidBack)
        }
    }

    override fun onRemindGivers() {
        logManager.debug(TAG, "📝 onRemindGivers()")

        save(message = Res.string.wish_reminded, action = WishActionUi.REMIND) {
            remindWishGiversUseCase(wishId = params.wishId)
        }
    }

    override fun onReveal() {
        logManager.debug(TAG, "📝 onReveal()")

        if (page.state.value.busy) return
        page.clearError()
        mutableState.update { oldState ->
            oldState.copy(
                asksToReveal = true,
            )
        }
    }

    override fun onConfirmReveal() {
        logManager.debug(TAG, "📝 onConfirmReveal()")

        save(message = Res.string.wish_shown, onSaved = ::closeQuestion) {
            revealWishUseCase(wishId = params.wishId)
        }
    }

    override fun onDismissReveal() {
        logManager.debug(TAG, "📝 onDismissReveal()")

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

    private fun closeQuestion() {
        page.clearError()
        mutableState.update { oldState ->
            oldState.copy(
                asksToReveal = false,
            )
        }
    }

    private fun save(
        message: StringResource?,
        onSaved: () -> Unit = {},
        action: WishActionUi? = null,
        write: suspend () -> AppResult<Unit>,
    ) {
        if (page.state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                lastAction = action,
            )
        }
        page.save(message = message, onSaved = onSaved, write = write)
    }
}
