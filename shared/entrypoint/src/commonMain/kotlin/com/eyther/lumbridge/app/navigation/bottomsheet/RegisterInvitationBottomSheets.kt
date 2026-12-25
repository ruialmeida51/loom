package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.HouseholdDetailsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.household.presentation.components.bottomsheet.InvitationBottomSheet
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdDetailsScreenViewModelContract

/** The code that lets someone in, opened from House and from the household's details. */
@Composable
internal fun RegisterInvitationBottomSheets(
    controller: BottomSheetController,
    viewModel: HouseholdDetailsScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<HouseholdDetailsSheets.Invitation> {
        InvitationBottomSheet(
            invitation = state.invitationUi,
            copied = state.invitationCopied,
            busy = state.busy,
            creating = state.invitationCreating,
            loading = state.invitationLoading,
            error = state.invitationError,
            onCopied = viewModel::onCopiedInvitation,
            onReplace = viewModel::onCreateInvitation,
            onRevoke = viewModel::onRevokeInvitation,
            onShareUnavailable = viewModel::onShareUnavailable,
        )
    }
}
