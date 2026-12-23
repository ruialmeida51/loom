package com.eyther.lumbridge.app.navigation.sheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.eyther.lumbridge.app.navigation.model.sheet.HouseholdDetailsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.viewmodel.rememberHostViewModelStoreOwner
import com.eyther.lumbridge.features.expenses.presentation.screen.MemberAccountPositionsScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.MemberAccountPositionsScreenViewModelContract
import com.eyther.lumbridge.features.household.presentation.components.HouseholdConfirmationDialog
import com.eyther.lumbridge.features.household.presentation.components.bottomsheet.InvitationBottomSheet
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdDetailsScreenViewModelContract
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun HouseholdDetailsSheetHost(
    viewModel: HouseholdDetailsScreenViewModelContract,
    onExited: (explicit: Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val controller = rememberBottomSheetController()
    LaunchedEffect(state.exited) { if (state.exited) onExited(state.exitExplicit) }
    LaunchedEffect(state.confirmation?.requestId, state.showInvitation) {
        // The code makes room for a question about it, and comes back after.
        if (state.showInvitation && state.confirmation == null)
            controller.showBottomSheet(HouseholdDetailsSheets.Invitation)
        else controller.hideBottomSheet()
    }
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
    BottomSheetLayout(
        controller = controller,
        dismissEnabled = !state.busy,
        onDismissed = {
            if (state.confirmation == null) viewModel.onInviteClosed()
        },
        content = content,
    )
    HouseholdConfirmationHost(viewModel = viewModel)
}

/** What leaving, removing someone or deleting the household means, with the money it touches. */
@Composable
private fun HouseholdConfirmationHost(viewModel: HouseholdDetailsScreenViewModelContract) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val confirmation = state.confirmationContent
    val target = state.confirmation
    if (confirmation != null && target != null)
        key(target.requestId) {
            val memberId = confirmation.balanceMemberId
            val balanceOwner = rememberHostViewModelStoreOwner()
            val balances = memberId?.let { id ->
                koinViewModel<MemberAccountPositionsScreenViewModelContract>(
                    viewModelStoreOwner = balanceOwner,
                ) {
                    parametersOf(
                        MemberAccountPositionsScreenViewModelContract.Params(memberId = id),
                    )
                }
            }
            val balancesState = balances?.state?.platformCollectAsStateOnStart()?.value
            HouseholdConfirmationDialog(
                confirmation = confirmation,
                name = state.householdName,
                confirmationName = state.confirmationName,
                busy = state.busy,
                canConfirm = state.canConfirm &&
                    (memberId == null || balancesState?.ready == true),
                error = state.confirmationError,
                onNameChanged = viewModel::onConfirmationNameChanged,
                onConfirm = viewModel::onConfirm,
                onDismiss = viewModel::onConfirmationDismissed,
                balanceContent = {
                    balances?.let { MemberAccountPositionsScreen(viewModel = it) }
                },
            )
        }
}
