package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.ClaimWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.ReleaseWishUseCase
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_claimed
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_released
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.PersonWishlistScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.PersonWishlistState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "PersonWishlistScreenViewModel"

/** What somebody else would like. What happens here stays a secret from them. */
class PersonWishlistScreenViewModel(
    private val params: Params,
    getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    getMembersStreamUseCase: GetMembersStreamUseCase,
    private val claimWishUseCase: ClaimWishUseCase,
    private val releaseWishUseCase: ReleaseWishUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : PersonWishlistScreenViewModelContract() {
    private val page = WishlistsPageLogic(
        scope = viewModelScope,
        getWishlistsStreamUseCase = getWishlistsStreamUseCase,
        getMembersStreamUseCase = getMembersStreamUseCase,
        context = context,
    )
    private val mutableState = MutableStateFlow(
        PersonWishlistState(
            page = page.state.value,
            personId = params.personId,
        ),
    )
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

    override fun onTakeWish(wish: WishDomain) {
        logManager.debug(TAG, "📝 onTakeWish()")

        page.save(message = Res.string.wish_claimed) {
            claimWishUseCase(wishId = wish.id, amountMinor = null)
        }
    }

    override fun onReleaseWish(wish: WishDomain) {
        logManager.debug(TAG, "📝 onReleaseWish()")

        page.save(message = Res.string.wish_released) { releaseWishUseCase(wishId = wish.id) }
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
