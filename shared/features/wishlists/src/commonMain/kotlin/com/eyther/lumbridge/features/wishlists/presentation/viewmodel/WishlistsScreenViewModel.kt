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
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishlistProfileUseCase
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_birthday_saved
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsPageState
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.number
import org.jetbrains.compose.resources.StringResource

private const val TAG = "WishlistsScreenViewModel"

/** Everyone's lists at a glance, whose birthday is next, and your own birthday. */
@OptIn(ExperimentalCoroutinesApi::class)
class WishlistsScreenViewModel(
    private val getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val saveWishlistProfileUseCase: SaveWishlistProfileUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : WishlistsScreenViewModelContract() {
    private val birthdayInput = MutableStateFlow<BirthdayDomain?>(null)
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        WishlistsState(
            page = WishlistsPageState(
                userId = context.userId,
                currency = context.currency,
                today = today(context.timeZone),
            ),
        ),
    )
        .observeWith(viewModelScope) { state ->
            birthdayInput.updateState(state) { input ->
                copy(
                    birthdayInput = input,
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

    override fun onReminder(reminder: BirthdayReminderDomain) {
        logManager.debug(TAG, "📝 onReminder(reminder($reminder))")

        saveProfile(message = null, change = { it.copy(reminder = reminder) })
    }

    override fun onAddBirthday() {
        logManager.debug(TAG, "📝 onAddBirthday()")

        if (state.value.page.busy) return
        val today = today(context.timeZone)
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
            )
        }
        birthdayInput.value = BirthdayDomain(month = today.month.number, day = today.day)
    }

    override fun onBirthdayChanged(birthday: BirthdayDomain) {
        logManager.debug(TAG, "📝 onBirthdayChanged()")

        if (!state.value.page.busy) birthdayInput.value = birthday
    }

    override fun onSaveBirthday() {
        logManager.debug(TAG, "📝 onSaveBirthday()")

        val birthday = birthdayInput.value ?: return
        saveProfile(
            message = Res.string.wish_birthday_saved,
            change = { it.copy(birthday = birthday) },
            onSaved = { birthdayInput.value = null },
        )
    }

    override fun onCloseBirthday() {
        logManager.debug(TAG, "📝 onCloseBirthday()")

        if (state.value.page.busy) return
        birthdayInput.value = null
        mutableState.update { oldState ->
            oldState.copy(
                page = oldState.page.withoutActionError(),
            )
        }
    }

    override fun onBirthdayRemoved() {
        logManager.debug(TAG, "📝 onBirthdayRemoved()")

        saveProfile(message = null, change = { it.copy(birthday = null) })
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

    private fun saveProfile(
        message: StringResource?,
        change: (profile: WishlistProfileDomain) -> WishlistProfileDomain,
        onSaved: () -> Unit = {},
    ) {
        // Before the lists came, the usual settings would replace the real ones.
        if (!state.value.page.loaded) return
        val profile = change(state.value.page.myProfile)
        perform(
            message = message,
            onSaved = {
                // The next change builds on this one, even before the lists have loaded again.
                mutableState.update { oldState ->
                    val lists = oldState.page.lists.withProfile(profile = profile)
                    oldState.copy(
                        page = oldState.page.withChangedLists(lists = lists),
                    )
                }
                onSaved()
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
