package com.eyther.lumbridge.features.feed.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.feed.domain.errors.FeedError
import com.eyther.lumbridge.features.feed.domain.model.FeedSubscriptionDomain
import com.eyther.lumbridge.features.feed.domain.usecase.FollowFeedUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.GetFeedSubscriptionsStreamUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.RefreshFeedSubscriptionUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.RemoveFeedSubscriptionUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.UpdateFeedSubscriptionUseCase
import com.eyther.lumbridge.features.feed.generated.resources.Res
import com.eyther.lumbridge.features.feed.generated.resources.feed_refreshed
import com.eyther.lumbridge.features.feed.generated.resources.feed_removed
import com.eyther.lumbridge.features.feed.generated.resources.feed_saved
import com.eyther.lumbridge.features.feed.generated.resources.feed_saved_pending
import com.eyther.lumbridge.features.feed.presentation.mapper.toFeedTextResource
import com.eyther.lumbridge.features.feed.presentation.viewmodel.contracts.FeedSubscriptionsScreenViewModelContract
import com.eyther.lumbridge.features.feed.presentation.viewmodel.contracts.FeedSubscriptionsState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update

private const val TAG = "FeedSubscriptionsScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class FeedSubscriptionsScreenViewModel(
    private val getFeedSubscriptionsStreamUseCase: GetFeedSubscriptionsStreamUseCase,
    private val followFeedUseCase: FollowFeedUseCase,
    private val refreshFeedSubscriptionUseCase: RefreshFeedSubscriptionUseCase,
    private val updateFeedSubscriptionUseCase: UpdateFeedSubscriptionUseCase,
    private val removeFeedSubscriptionUseCase: RemoveFeedSubscriptionUseCase,
    private val logManager: LogManager,
) : FeedSubscriptionsScreenViewModelContract() {
    private data class InnerInputState(val url: String = "")

    private val inputState = MutableStateFlow(InnerInputState())
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(FeedSubscriptionsState())
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    url = input.url,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getFeedSubscriptionsStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                items = result.value.toImmutableList(),
                                loading = false,
                                refreshing = false,
                                hasLoaded = true,
                                loadError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toFeedTextResource(),
                            )
                    }
                }
        }
    override val state = mutableState.asStateFlow()

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing) return
        val today = today()
        mutableState.update { oldState ->
            oldState.copy(
                today = today,
                refreshing = true,
                loadError = null,
            )
        }
        reload()
    }

    override fun onAddFeed() {
        logManager.debug(TAG, "📝 onAddFeed()")

        if (state.value.busy) return
        inputState.value = InnerInputState()
        mutableState.update { oldState ->
            oldState.copy(
                showForm = true,
                editing = null,
                formError = null,
            )
        }
    }

    override fun onEditFeed(subscription: FeedSubscriptionDomain) {
        logManager.debug(TAG, "📝 onEditFeed(subscription(${subscription.id}))")

        if (state.value.busy) return
        inputState.value = InnerInputState(url = subscription.url)
        mutableState.update { oldState ->
            oldState.copy(
                showForm = true,
                editing = subscription,
                formError = null,
            )
        }
    }

    override fun onUrlChanged(value: String) {
        logManager.debug(TAG, "📝 onUrlChanged()")

        if (state.value.busy) return
        inputState.value = InnerInputState(url = value)
        mutableState.update { oldState ->
            oldState.copy(
                formError = null,
            )
        }
    }

    override fun onSaveFeed() {
        logManager.debug(TAG, "📝 onSaveFeed()")

        if (!state.value.showForm || !state.value.canSave) return
        val target = state.value.editing
        val url = inputState.value.url
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                formError = null,
            )
        }
        launch {
            if (target == null) {
                when (val result = followFeedUseCase(url = url)) {
                    is AppResult.Success -> saved()
                    is AppResult.Failure ->
                        if (result.error is FeedError.RefreshFailed) {
                            saved()
                            mutableState.update { oldState ->
                                oldState.copy(
                                    error = TextResource.Resource(Res.string.feed_saved_pending),
                                    feedback = null,
                                )
                            }
                        } else formFailed(result)
                }
            } else {
                when (
                    val result = updateFeedSubscriptionUseCase(subscription = target, url = url)
                ) {
                    is AppResult.Success -> {
                        saved()
                        refresh(id = result.value)
                    }
                    is AppResult.Failure -> formFailed(result)
                }
            }
        }
    }

    override fun onRefreshFeed(subscription: FeedSubscriptionDomain) {
        logManager.debug(TAG, "📝 onRefreshFeed(subscription(${subscription.id}))")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                busyId = subscription.id,
                showForm = false,
            )
        }
        launch { refresh(id = subscription.id) }
    }

    private suspend fun refresh(id: String) {
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                busyId = id,
                error = null,
            )
        }
        val result = refreshFeedSubscriptionUseCase(id = id)
        mutableState.update { oldState ->
            when (result) {
                is AppResult.Success ->
                    oldState.copy(
                        busy = false,
                        busyId = null,
                        feedback = TextResource.Resource(Res.string.feed_refreshed),
                    )
                is AppResult.Failure ->
                    oldState.copy(
                        busy = false,
                        busyId = null,
                        error = result.error.toFeedTextResource(),
                    )
            }
        }
        reload()
        if (result is AppResult.Success) scheduleFeedbackDismissal()
    }

    override fun onRemoveFeed(subscription: FeedSubscriptionDomain) {
        logManager.debug(TAG, "📝 onRemoveFeed(subscription(${subscription.id}))")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                removing = subscription,
            )
        }
    }

    override fun onConfirmRemoval() {
        logManager.debug(TAG, "📝 onConfirmRemoval()")

        if (state.value.busy) return
        val target = state.value.removing ?: return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                busyId = target.id,
                error = null,
            )
        }
        launch {
            val result = removeFeedSubscriptionUseCase(id = target.id)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            busyId = null,
                            removing = null,
                            showForm = false,
                            feedback = TextResource.Resource(Res.string.feed_removed),
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            busyId = null,
                            removing = null,
                            // The source's sheet is still open, over the page's own messages.
                            formError = result.error.toFeedTextResource(),
                        )
                }
            }
            reload()
            if (result is AppResult.Success) scheduleFeedbackDismissal()
        }
    }

    override fun onDismissRemoval() {
        logManager.debug(TAG, "📝 onDismissRemoval()")

        if (!state.value.busy) mutableState.update { oldState ->
            oldState.copy(
                removing = null,
            )
        }
    }

    override fun onCloseForm() {
        logManager.debug(TAG, "📝 onCloseForm()")

        if (!state.value.busy)
            mutableState.update { oldState ->
                oldState.copy(
                    showForm = false,
                    formError = null,
                )
            }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
                loadError = null,
                formError = null,
            )
        }
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    private fun clearFeedback() {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = null,
            )
        }
    }

    private fun reload() {
        refreshRequests.update { oldState -> oldState + 1 }
    }

    private fun saved() {
        inputState.value = InnerInputState()
        mutableState.update { oldState ->
            oldState.copy(
                busy = false,
                showForm = false,
                formError = null,
                feedback = TextResource.Resource(Res.string.feed_saved),
            )
        }
        reload()
        scheduleFeedbackDismissal()
    }

    private fun formFailed(result: AppResult.Failure) {
        mutableState.update { oldState ->
            oldState.copy(
                busy = false,
                formError = result.error.toFeedTextResource(),
            )
        }
    }

    private fun scheduleFeedbackDismissal() {
        feedbackJob?.cancel()
        feedbackJob = launch {
            delay(DEFAULT_ALERT_DURATION)
            clearFeedback()
        }
    }
}
