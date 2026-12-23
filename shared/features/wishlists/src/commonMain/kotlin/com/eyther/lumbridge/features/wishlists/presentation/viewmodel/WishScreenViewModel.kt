package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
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

private const val TAG = "WishScreenViewModel"

/** One wish: who is getting it, alone or together, and when they may know. */
@OptIn(ExperimentalCoroutinesApi::class)
class WishScreenViewModel(
    private val params: Params,
    private val getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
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
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        WishState(
            page = WishlistsPageState(
                userId = context.userId,
                currency = context.currency,
                today = today(context.timeZone),
            ),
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

    override fun onTakeWish() {
        logManager.debug(TAG, "📝 onTakeWish()")

        perform(message = Res.string.wish_claimed, action = WishActionUi.TAKE) {
            claimWishUseCase(wishId = params.wishId, amountMinor = null)
        }
    }

    override fun onReleaseWish() {
        logManager.debug(TAG, "📝 onReleaseWish()")

        perform(
            message = Res.string.wish_released,
            action = WishActionUi.RELEASE,
            onSaved = { partInput.value = null },
        ) {
            releaseWishUseCase(wishId = params.wishId)
        }
    }

    override fun onChipIn() {
        logManager.debug(TAG, "📝 onChipIn()")

        if (state.value.page.busy) return
        val mine = state.value.wish?.claimOf(userId = context.userId)?.amountMinor
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
            )
        }
        partInput.value = mine.toAmountInput(currency = context.currency)
    }

    override fun onPartChanged(amount: String) {
        logManager.debug(TAG, "📝 onPartChanged()")

        if (!state.value.page.busy) partInput.value = amount
    }

    override fun onSavePart() {
        logManager.debug(TAG, "📝 onSavePart()")

        val amount = partInput.value ?: return
        perform(message = Res.string.wish_part_saved, onSaved = { partInput.value = null }) {
            safeCall {
                val part = amount.toPriceMinor(currency = context.currency)
                    ?: throw WishlistsError.InvalidPrice()
                claimWishUseCase(wishId = params.wishId, amountMinor = part).getOrThrow()
            }
        }
    }

    override fun onClosePart() {
        logManager.debug(TAG, "📝 onClosePart()")

        if (state.value.page.busy) return
        partInput.value = null
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
            )
        }
    }

    override fun onBuyer(userId: String) {
        logManager.debug(TAG, "📝 onBuyer()")

        perform(message = null) {
            setWishBuyerUseCase(wishId = params.wishId, userId = userId)
        }
    }

    override fun onPaidBack(paidBack: Boolean) {
        logManager.debug(TAG, "📝 onPaidBack()")

        perform(message = null) {
            setWishPaidBackUseCase(wishId = params.wishId, paidBack = paidBack)
        }
    }

    override fun onRemindGivers() {
        logManager.debug(TAG, "📝 onRemindGivers()")

        perform(message = Res.string.wish_reminded, action = WishActionUi.REMIND) {
            remindWishGiversUseCase(wishId = params.wishId)
        }
    }

    override fun onReveal() {
        logManager.debug(TAG, "📝 onReveal()")

        if (state.value.page.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
                asksToReveal = true,
            )
        }
    }

    override fun onConfirmReveal() {
        logManager.debug(TAG, "📝 onConfirmReveal()")

        perform(message = Res.string.wish_shown, onSaved = ::closeQuestion) {
            revealWishUseCase(wishId = params.wishId)
        }
    }

    override fun onDismissReveal() {
        logManager.debug(TAG, "📝 onDismissReveal()")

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

    private fun closeQuestion() {
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
                asksToReveal = false,
            )
        }
    }

    /** Runs one write. A failure stays on the page to try again. */
    private fun perform(
        message: StringResource?,
        onSaved: () -> Unit = {},
        action: WishActionUi? = null,
        write: suspend () -> AppResult<Unit>,
    ) {
        if (state.value.page.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.saving(),
                acting = action,
            )
        }
        launch {
            val result = write()
            if (result is AppResult.Success) onSaved()
            mutableState.update { oldState ->
                oldState.copy(
                    page = oldState.page.saved(result = result),
                    acting = null,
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
