package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.ExpensesSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet.ExpenseAccountsBottomSheet
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpensesScreenViewModelContract

/** Every spending account, to choose from or manage. */
@Composable
internal fun RegisterExpensesBottomSheets(
    controller: BottomSheetController,
    viewModel: ExpensesScreenViewModelContract,
    hostViewModel: BalancesHostViewModelContract,
    onSelectAccount: (accountId: String) -> Unit,
    onCreateAccount: () -> Unit,
    onEditAccount: (account: ExpenseAccountDomain) -> Unit,
) {
    val state by hostViewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<ExpensesSheets.Accounts> {
        ExpenseAccountsBottomSheet(
            active = state.activeAccounts,
            archived = state.archivedAccounts,
            manageableAccountIds = state.manageableAccountIds,
            selectedId = state.account?.id,
            busy = state.busy,
            error = state.error,
            onSelect = onSelectAccount,
            onCreate = {
                viewModel.onAccountsVisibilityChanged(false)
                onCreateAccount()
            },
            onEdit = { account ->
                viewModel.onAccountsVisibilityChanged(false)
                onEditAccount(account)
            },
            onArchive = hostViewModel::onArchiveAccount,
            onDelete = hostViewModel::onDeleteAccountRequested,
            onDismissError = hostViewModel::onDismissError,
        )
    }
}
