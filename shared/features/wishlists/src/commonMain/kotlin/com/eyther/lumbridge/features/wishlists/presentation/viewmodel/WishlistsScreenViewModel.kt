package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishlistProfileUseCase
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_birthday_saved
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.number
import org.jetbrains.compose.resources.StringResource

private const val TAG = "WishlistsScreenViewModel"

/** Everyone's lists at a glance, whose birthday is next, and your own birthday. */
class WishlistsScreenViewModel(
    getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    getMembersStreamUseCase: GetMembersStreamUseCase,
    private val saveWishlistProfileUseCase: SaveWishlistProfileUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : WishlistsScreenViewModelContract() {
    private val birthdayInput = MutableStateFlow<BirthdayDomain?>(null)
    private val page = WishlistsPageLogic(
        scope = viewModelScope,
        getWishlistsStreamUseCase = getWishlistsStreamUseCase,
        getMembersStreamUseCase = getMembersStreamUseCase,
        context = context,
    )
    private val mutableState = MutableStateFlow(
        WishlistsState(
            page = page.state.value,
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

    override fun onReminder(reminder: BirthdayReminderDomain) {
        logManager.debug(TAG, "📝 onReminder(reminder($reminder))")

        saveProfile(message = null, change = { it.copy(reminder = reminder) })
    }

    override fun onAddBirthday() {
        logManager.debug(TAG, "📝 onAddBirthday()")

        if (page.state.value.busy) return
        val today = today(context.timeZone)
        page.clearError()
        birthdayInput.value = BirthdayDomain(month = today.month.number, day = today.day)
    }

    override fun onBirthdayChanged(birthday: BirthdayDomain) {
        logManager.debug(TAG, "📝 onBirthdayChanged()")

        if (!page.state.value.busy) birthdayInput.value = birthday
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

        if (page.state.value.busy) return
        birthdayInput.value = null
        page.clearError()
    }

    override fun onBirthdayRemoved() {
        logManager.debug(TAG, "📝 onBirthdayRemoved()")

        saveProfile(message = null, change = { it.copy(birthday = null) })
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        page.clearError()
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        page.dismissFeedback()
    }

    private fun saveProfile(
        message: StringResource?,
        change: (profile: WishlistProfileDomain) -> WishlistProfileDomain,
        onSaved: () -> Unit = {},
    ) {
        page.saveProfile(message = message, change = change, onSaved = onSaved) { profile ->
            saveWishlistProfileUseCase(profile = profile)
        }
    }
}
