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
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
    val onChosen: () -> Unit = { viewModel.onAccountsVisibilityChanged(false) }
    controller.registerBottomSheet<ExpensesSheets.Accounts> {
        ExpenseAccountsBottomSheet(
            active = hostState.activeAccounts,
            archived = hostState.archivedAccounts,
            manageableAccountIds = hostState.manageableAccountIds,
            selectedId = hostState.account?.id,
            busy = hostState.busy,
            error = hostState.error,
            onSelect = { accountId ->
                onChosen()
                onSelectAccount(accountId)
            },
            onCreate = {
                onChosen()
                onCreateAccount()
            },
            onEdit = { account ->
                onChosen()
                onEditAccount(account)
            },
            onArchive = hostViewModel::onArchiveAccount,
            onDelete = hostViewModel::onDeleteAccountRequested,
            onReorder = hostViewModel::onReorderAccounts,
            onDismissError = hostViewModel::onDismissError,
        )
    }
}
