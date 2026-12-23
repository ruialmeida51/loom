package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class GiftIdeasScreenViewModelContract : LoomViewModel() {
    data class Params(val personId: String)

    abstract val state: StateFlow<GiftIdeasState>

    abstract fun onRefresh()

    abstract fun onQuickIdeaChanged(title: String)

    abstract fun onSaveQuickIdea()

    abstract fun onOpenSharing()

    abstract fun onIdeaShared(ideaId: String, shared: Boolean)

    abstract fun onCloseSharing()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
