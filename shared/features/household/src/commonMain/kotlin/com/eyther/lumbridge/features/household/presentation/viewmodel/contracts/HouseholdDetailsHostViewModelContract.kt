package com.eyther.lumbridge.features.household.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.domain.errors.PictureError
import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.household.domain.model.HouseholdMemberActionDomain
import kotlinx.coroutines.flow.StateFlow

abstract class HouseholdDetailsHostViewModelContract : LoomViewModel() {
    sealed interface RedirectTo {
        /** The person whose profile is open no longer belongs to the household. */
        data object MemberRemoved : RedirectTo
    }

    abstract val state: StateFlow<HouseholdDetailsHostState>

    abstract fun onRefresh()

    /** Shows the invitation, making one first when there is none. */
    abstract fun onInviteOpened()

    abstract fun onInviteClosed()

    abstract fun onCreateInvitation()

    abstract fun onRevokeInvitation()

    abstract fun onMemberAction(memberId: String, action: HouseholdMemberActionDomain)

    abstract fun onRedirectHandled()

    abstract fun onLeaveRequested()

    abstract fun onDeleteRequested()

    abstract fun onConfirmationNameChanged(value: String)

    abstract fun onConfirm()

    abstract fun onConfirmationDismissed()

    abstract fun onCopiedInvitation()

    abstract fun onShareUnavailable()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()

    /** A photo picked from the library becomes the household picture. */
    abstract fun onPicturePicked(bytes: ByteArray)

    abstract fun onRemovePicture()

    abstract fun onPictureError(error: PictureError)
}
