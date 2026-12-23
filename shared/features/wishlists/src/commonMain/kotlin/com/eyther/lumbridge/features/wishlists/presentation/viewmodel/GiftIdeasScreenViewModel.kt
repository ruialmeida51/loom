package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_idea_saved
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.GiftIdeasScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.GiftIdeasState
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

private const val TAG = "GiftIdeasScreenViewModel"

/** What to give somebody one day, kept for yourself unless you share it. */
@OptIn(ExperimentalCoroutinesApi::class)
class GiftIdeasScreenViewModel(
    private val params: Params,
    private val getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val saveGiftIdeaUseCase: SaveGiftIdeaUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : GiftIdeasScreenViewModelContract() {
    // Keeps its id while it is typed, so trying again never saves the idea twice.
    private val quickIdeaInput = MutableStateFlow<GiftIdeaDomain?>(null)
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        GiftIdeasState(
            page = WishlistsPageState(
                userId = context.userId,
                currency = context.currency,
                today = today(context.timeZone),
            ),
            personId = params.personId,
        ),
    )
        .observeWith(viewModelScope) { state ->
            quickIdeaInput.updateState(state) { input ->
                copy(
                    quickIdea = input,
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

    override fun onQuickIdeaChanged(title: String) {
        logManager.debug(TAG, "📝 onQuickIdeaChanged()")

        if (state.value.page.busy) return
        val short = title.take(WishDomain.MAX_TITLE_LENGTH)
        quickIdeaInput.update { oldState ->
            oldState?.copy(title = short) ?: GiftIdeaDomain(
                id = newId(),
                authorId = context.userId,
                forUserId = params.personId,
                title = short,
            )
        }
    }

    override fun onSaveQuickIdea() {
        logManager.debug(TAG, "📝 onSaveQuickIdea()")

        val idea = quickIdeaInput.value ?: return
        if (idea.title.isBlank()) return
        perform(
            message = Res.string.wish_idea_saved,
            onSaved = { quickIdeaInput.value = null },
        ) {
            saveGiftIdeaUseCase(idea = idea)
        }
    }

    override fun onSharing() {
        logManager.debug(TAG, "📝 onSharing()")

        if (state.value.page.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
                showsSharing = true,
            )
        }
    }

    override fun onIdeaShared(ideaId: String, shared: Boolean) {
        logManager.debug(TAG, "📝 onIdeaShared(shared($shared))")

        val idea = state.value.ideas.firstOrNull { it.id == ideaId } ?: return
        val changed = idea.copy(shared = shared)
        val saved = changed.copy(version = idea.version + 1)
        perform(
            message = null,
            // The next tick builds on this one, even before the lists have loaded again.
            onSaved = {
                mutableState.update { oldState ->
                    val lists = oldState.page.lists.withIdea(idea = saved)
                    oldState.copy(
                        page = oldState.page.withChangedLists(lists = lists),
                    )
                }
            },
        ) {
            saveGiftIdeaUseCase(idea = changed)
        }
    }

    override fun onCloseSharing() {
        logManager.debug(TAG, "📝 onCloseSharing()")

        if (state.value.page.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
                showsSharing = false,
            )
        }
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
