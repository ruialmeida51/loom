package com.eyther.lumbridge.app.navigation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.viewmodel.rememberHostViewModelStoreOwner
import com.eyther.lumbridge.features.expenses.presentation.screen.MemberAccountPositionsScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.MemberAccountPositionsScreenViewModelContract
import com.eyther.lumbridge.features.household.presentation.components.HouseholdConfirmationDialog
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdDetailsScreenViewModelContract
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** What leaving, removing someone or deleting the household means, with the money it touches. */
@Composable
internal fun HouseholdConfirmation(viewModel: HouseholdDetailsScreenViewModelContract) {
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
