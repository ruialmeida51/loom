package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.expenses.presentation.components.FinancialRecordActions
import com.eyther.lumbridge.features.expenses.presentation.screen.PaymentDetailsScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.PaymentDetailsScreenViewModelContract
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun PaymentDetailsPage(
    accountId: String,
    paymentId: String,
    contentRevision: Int,
    active: Boolean,
    savedWhileAway: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit,
) {
    val viewModel: PaymentDetailsScreenViewModelContract = koinViewModel {
        parametersOf(
            PaymentDetailsScreenViewModelContract.Params(
                accountId = accountId,
                paymentId = paymentId,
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
                testTag = "payment_details_actions",
                canEdit = state.canEdit,
                busy = state.busy,
                onEdit = onEdit,
                onDelete = viewModel::onDeleteRequested,
            )
        },
    ) {
        PaymentDetailsScreen(
            viewModel = viewModel,
            onDeleted = onDeleted,
            savedWhileAway = savedWhileAway,
        )
    }
    BusyNavigationGuard(busy = state.busy)
}
