package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.ClaimWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.ReleaseWishUseCase
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_claimed
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_released
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.PersonWishlistScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.PersonWishlistState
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

private const val TAG = "PersonWishlistScreenViewModel"

/** What somebody else would like. What happens here stays a secret from them. */
@OptIn(ExperimentalCoroutinesApi::class)
class PersonWishlistScreenViewModel(
    private val params: Params,
    private val getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val claimWishUseCase: ClaimWishUseCase,
    private val releaseWishUseCase: ReleaseWishUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : PersonWishlistScreenViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        PersonWishlistState(
            page = WishlistsPageState(
                userId = context.userId,
                currency = context.currency,
                today = today(context.timeZone),
            ),
            personId = params.personId,
        ),
    )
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

    override fun onTakeWish(wish: WishDomain) {
        logManager.debug(TAG, "📝 onTakeWish()")

        perform(message = Res.string.wish_claimed) {
            claimWishUseCase(wishId = wish.id, amountMinor = null)
        }
    }

    override fun onReleaseWish(wish: WishDomain) {
        logManager.debug(TAG, "📝 onReleaseWish()")

        perform(message = Res.string.wish_released) { releaseWishUseCase(wishId = wish.id) }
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

    /** Runs one write. A failure stays on the page to try again. */
    private fun perform(
        message: StringResource,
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
            mutableState.update { oldState ->
                oldState.copy(
                    page = oldState.page.saved(result = result),
                )
            }
            if (result is AppResult.Success) showFeedback(message)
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
