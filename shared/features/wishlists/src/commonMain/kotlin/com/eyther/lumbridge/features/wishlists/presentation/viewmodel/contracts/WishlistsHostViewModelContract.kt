package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.StateFlow

abstract class WishlistsHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<WishlistsHostState>

    abstract fun onAddIdea(person: MemberDomain, coGivers: ImmutableList<MemberDomain>)

    abstract fun onEditIdea(
        idea: GiftIdeaDomain,
        person: MemberDomain,
        coGivers: ImmutableList<MemberDomain>,
    )

    abstract fun onIdeaChanged(idea: GiftIdeaDomain)

    abstract fun onSaveIdea()

    abstract fun onCloseIdea()

    abstract fun onDeleteIdea()

    abstract fun onConfirmDelete()

    abstract fun onDismissDelete()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
