package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.RecordMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.presentation.components.rememberShareExpense
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpenseDetailsScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseDetailsScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.expense_title
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_delete_receipt
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_share
import org.jetbrains.compose.resources.stringResource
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
        title = stringResource(Res.string.expense_title),
        onBack = onBack,
        backEnabled = !state.busy,
        actions = {
            val onShare = rememberShareExpense(details = state.details)
            RecordMenu(
                enabled = !state.busy,
                onEdit = if (state.canEdit) onEdit else null,
                onDelete = if (state.canEdit) viewModel::onDeleteRequested else null,
                others = listOfNotNull(
                    onShare?.let { share ->
                        ActionMenuItem(
                            text = TextResource.Resource(Res.string.toolbar_share),
                            onClick = share,
                            enabled = !state.busy,
                        )
                    },
                    if (state.canDeleteReceipt) {
                        ActionMenuItem(
                            text = TextResource.Resource(Res.string.toolbar_delete_receipt),
                            onClick = viewModel::onReceiptDeleteRequested,
                            destructive = true,
                        )
                    } else {
                        null
                    },
                ),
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
