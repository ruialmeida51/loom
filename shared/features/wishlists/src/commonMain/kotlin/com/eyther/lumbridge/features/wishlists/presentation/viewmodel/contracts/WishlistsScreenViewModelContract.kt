package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import kotlinx.coroutines.flow.StateFlow

abstract class WishlistsScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<WishlistsState>

    abstract fun onRefresh()

    abstract fun onReminder(reminder: BirthdayReminderDomain)

    abstract fun onAddBirthday()

    abstract fun onBirthdayChanged(birthday: BirthdayDomain)

    abstract fun onSaveBirthday()

    abstract fun onCloseBirthday()

    abstract fun onBirthdayRemoved()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
