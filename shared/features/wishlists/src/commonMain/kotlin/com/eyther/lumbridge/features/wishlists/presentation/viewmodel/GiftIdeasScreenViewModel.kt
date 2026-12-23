package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.logger.LogManager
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "GiftIdeasScreenViewModel"

/** What to give somebody one day, kept for yourself unless you share it. */
class GiftIdeasScreenViewModel(
    private val params: Params,
    getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    getMembersStreamUseCase: GetMembersStreamUseCase,
    private val saveGiftIdeaUseCase: SaveGiftIdeaUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : GiftIdeasScreenViewModelContract() {
    // Keeps its id while it is typed, so trying again never saves the idea twice.
    private val quickIdeaInput = MutableStateFlow<GiftIdeaDomain?>(null)
    private val page = WishlistsPageLogic(
        scope = viewModelScope,
        getWishlistsStreamUseCase = getWishlistsStreamUseCase,
        getMembersStreamUseCase = getMembersStreamUseCase,
        context = context,
    )
    private val mutableState = MutableStateFlow(
        GiftIdeasState(
            page = page.state.value,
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

    override fun onQuickIdeaChanged(title: String) {
        logManager.debug(TAG, "📝 onQuickIdeaChanged()")

        if (page.state.value.busy) return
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
        page.save(
            message = Res.string.wish_idea_saved,
            onSaved = { quickIdeaInput.value = null },
        ) {
            saveGiftIdeaUseCase(idea = idea)
        }
    }

    override fun onOpenSharing() {
        logManager.debug(TAG, "📝 onOpenSharing()")

        if (page.state.value.busy) return
        page.clearError()
        mutableState.update { oldState ->
            oldState.copy(
                showsSharing = true,
            )
        }
    }

    override fun onIdeaShared(ideaId: String, shared: Boolean) {
        logManager.debug(TAG, "📝 onIdeaShared(shared($shared))")

        val idea = state.value.ideas.firstOrNull { it.id == ideaId } ?: return
        val changed = idea.copy(shared = shared)
        val saved = changed.copy(version = idea.version + 1)
        page.save(
            message = null,
            // The next tick builds on this one, even before the lists have loaded again.
            onSaved = { page.changeLists { lists -> lists.withIdea(idea = saved) } },
        ) {
            saveGiftIdeaUseCase(idea = changed)
        }
    }

    override fun onCloseSharing() {
        logManager.debug(TAG, "📝 onCloseSharing()")

        if (page.state.value.busy) return
        page.clearError()
        mutableState.update { oldState ->
            oldState.copy(
                showsSharing = false,
            )
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        page.clearError()
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        page.dismissFeedback()
    }
}
