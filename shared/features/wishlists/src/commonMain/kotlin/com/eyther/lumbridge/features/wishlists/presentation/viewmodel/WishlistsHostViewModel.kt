package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.DeleteGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_idea_deleted
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_idea_saved
import com.eyther.lumbridge.features.wishlists.presentation.mapper.toWishlistsTextResource
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsHostState
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsHostViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

private const val TAG = "WishlistsHostViewModel"

/** Writing down a gift idea, which starts from somebody's list as well as from their ideas. */
class WishlistsHostViewModel(
    private val saveGiftIdeaUseCase: SaveGiftIdeaUseCase,
    private val deleteGiftIdeaUseCase: DeleteGiftIdeaUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : WishlistsHostViewModelContract() {
    private val ideaInput = MutableStateFlow<GiftIdeaDomain?>(null)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        WishlistsHostState(today = today(context.timeZone)),
    )
        .observeWith(viewModelScope) { state ->
            ideaInput.updateState(state) { input ->
                copy(
                    idea = input,
                )
            }
        }

    override val state = mutableState.asStateFlow()

    override fun onAddIdea(person: MemberDomain, coGivers: ImmutableList<MemberDomain>) {
        logManager.debug(TAG, "📝 onAddIdea()")

        openIdea(
            idea = GiftIdeaDomain(
                id = newId(),
                authorId = context.userId,
                forUserId = person.id,
                title = "",
            ),
            person = person,
            coGivers = coGivers,
        )
    }

    override fun onEditIdea(
        idea: GiftIdeaDomain,
        person: MemberDomain,
        coGivers: ImmutableList<MemberDomain>,
    ) {
        logManager.debug(TAG, "📝 onEditIdea(idea(${idea.id}))")

        openIdea(idea = idea, person = person, coGivers = coGivers)
    }

    override fun onIdeaChanged(idea: GiftIdeaDomain) {
        logManager.debug(TAG, "📝 onIdeaChanged()")

        if (state.value.busy) return
        val short = idea.copy(
            title = idea.title.take(WishDomain.MAX_TITLE_LENGTH),
            detail = idea.detail.take(WishDomain.MAX_DETAIL_LENGTH),
        )
        ideaInput.value = short
    }

    override fun onSaveIdea() {
        logManager.debug(TAG, "📝 onSaveIdea()")

        val idea = ideaInput.value ?: return
        perform(message = Res.string.wish_idea_saved) { saveGiftIdeaUseCase(idea = idea) }
    }

    override fun onCloseIdea() {
        logManager.debug(TAG, "📝 onCloseIdea()")

        if (!state.value.busy) closeIdea()
    }

    override fun onDeleteIdea() {
        logManager.debug(TAG, "📝 onDeleteIdea()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                asksToDelete = true,
                error = null,
            )
        }
    }

    override fun onConfirmDelete() {
        logManager.debug(TAG, "📝 onConfirmDelete()")

        val idea = ideaInput.value ?: return
        perform(message = Res.string.wish_idea_deleted) { deleteGiftIdeaUseCase(ideaId = idea.id) }
    }

    override fun onDismissDelete() {
        logManager.debug(TAG, "📝 onDismissDelete()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                asksToDelete = false,
                error = null,
            )
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
            )
        }
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    private fun openIdea(
        idea: GiftIdeaDomain,
        person: MemberDomain,
        coGivers: ImmutableList<MemberDomain>,
    ) {
        if (state.value.busy) return
        val today = today(context.timeZone)
        ideaInput.value = idea
        mutableState.update { oldState ->
            oldState.copy(
                today = today,
                person = person,
                coGivers = coGivers,
                error = null,
            )
        }
    }

    private fun closeIdea() {
        ideaInput.value = null
        mutableState.update { oldState ->
            oldState.copy(
                asksToDelete = false,
                error = null,
            )
        }
    }

    /** Runs one write and closes the sheet. A failure leaves it open to try again. */
    private fun perform(message: StringResource, write: suspend () -> AppResult<Unit>) {
        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = write()
            mutableState.update { oldState ->
                oldState.copy(
                    busy = false,
                    error = when (result) {
                        is AppResult.Success -> null
                        is AppResult.Failure -> result.error.toWishlistsTextResource()
                    },
                )
            }
            if (result is AppResult.Success) {
                closeIdea()
                showFeedback(message)
            }
        }
    }

    private fun showFeedback(message: StringResource) {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = TextResource.Resource(message),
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
                feedback = null,
            )
        }
    }
}
