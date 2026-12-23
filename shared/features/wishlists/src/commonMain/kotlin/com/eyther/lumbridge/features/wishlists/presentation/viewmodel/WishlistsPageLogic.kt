package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsPageState
import kotlinx.coroutines.CoroutineScope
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

/**
 * What every page about wishes does the same way: it loads the lists with the people they belong
 * to, saves one thing at a time, and says how that went. Each page's ViewModel has its own.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class WishlistsPageLogic(
    private val scope: CoroutineScope,
    private val getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val context: HouseholdContextDomain,
) {
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        WishlistsPageState(
            userId = context.userId,
            currency = context.currency,
            today = today(context.timeZone),
        ),
    )
        .observeWith(scope) { state ->
            refreshRequests
                .flatMapLatest {
                    getWishlistsStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                // The page may stay open past midnight.
                .map { result -> result to today(context.timeZone) }
                .updateState(state) { (result, today) -> withLists(result = result, today = today) }
        }
        // Apart from the lists: names that answer late must not bring back the lists of before.
        .observeWith(scope) { state ->
            refreshRequests
                .flatMapLatest { getMembersStreamUseCase(householdId = context.id) }
                .updateState(state) { result -> withMembers(result = result) }
        }

    val state = mutableState.asStateFlow()

    fun refresh() {
        if (state.value.refreshing) return
        mutableState.update { oldState -> oldState.refreshing() }
        refreshRequests.update { oldState -> oldState + 1 }
    }

    /** Shows a change that was saved, before the lists have loaded again. */
    fun changeLists(change: (lists: WishlistsDomain) -> WishlistsDomain) {
        mutableState.update { oldState ->
            oldState.copy(
                lists = change(oldState.lists),
            )
        }
    }

    /** Runs one write. A failure stays on the page to try again. */
    fun save(
        message: StringResource?,
        onSaved: () -> Unit = {},
        write: suspend () -> AppResult<Unit>,
    ) {
        if (state.value.busy) return
        mutableState.update { oldState -> oldState.saving() }
        scope.launch {
            val result = write()
            if (result is AppResult.Success) onSaved()
            mutableState.update { oldState -> oldState.saved(result = result) }
            if (result is AppResult.Success) message?.let(::showFeedback)
        }
    }

    /** Changes the signed-in person's own settings. The next change builds on this one. */
    fun saveProfile(
        message: StringResource?,
        change: (profile: WishlistProfileDomain) -> WishlistProfileDomain,
        onSaved: () -> Unit = {},
        write: suspend (profile: WishlistProfileDomain) -> AppResult<Unit>,
    ) {
        // Before the lists came, the usual settings would replace the real ones.
        if (!state.value.loaded) return
        val profile = change(state.value.myProfile)
        val onProfileSaved = {
            changeLists { lists -> lists.withProfile(profile = profile) }
            onSaved()
        }
        save(message = message, onSaved = onProfileSaved) { write(profile) }
    }

    fun clearError() {
        mutableState.update { oldState ->
            oldState.copy(
                actionError = null,
            )
        }
    }

    fun dismissFeedback() {
        feedbackJob?.cancel()
        clearFeedback()
    }

    private fun showFeedback(message: StringResource) {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = TextResource.Resource(message),
            )
        }
        feedbackJob?.cancel()
        feedbackJob = scope.launch {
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
