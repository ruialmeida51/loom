package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.expenses.presentation.components.FinancialRecordActions
import com.eyther.lumbridge.features.expenses.presentation.components.rememberShareExpense
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpenseDetailsScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseDetailsScreenViewModelContract
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun ExpenseDetailsPage(
    accountId: String,
    expenseId: String,
    contentRevision: Int,
    active: Boolean,
    savedWhileAway: Boolean,
    photoMayBeMissing: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onViewReceipt: () -> Unit,
    onDeleted: () -> Unit,
) {
    val viewModel: ExpenseDetailsScreenViewModelContract = koinViewModel {
        parametersOf(
            ExpenseDetailsScreenViewModelContract.Params(
                accountId = accountId,
                expenseId = expenseId,
            ),
        )
    }
    val state by viewModel.state.platformCollectAsStateOnStart()
    LaunchedEffect(active, contentRevision) {
        if (active) viewModel.onContentChanged()
    }
    FlowScaffold(
        title = null,
        onBack = onBack,
        backEnabled = !state.busy,
        actions = {
            FinancialRecordActions(
                testTag = "expense_actions",
                canEdit = state.canEdit,
                busy = state.busy,
                onShare = rememberShareExpense(details = state.details),
                onEdit = onEdit,
                onDelete = viewModel::onDeleteRequested,
            )
        },
    ) {
        ExpenseDetailsScreen(
            viewModel = viewModel,
            onViewReceipt = onViewReceipt,
            onDeleted = onDeleted,
            savedWhileAway = savedWhileAway,
            photoMayBeMissing = photoMayBeMissing,
        )
    }
    BusyNavigationGuard(busy = state.busy)
}
