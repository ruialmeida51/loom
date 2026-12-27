package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.RecordMenu
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.expenses.presentation.screen.PaymentDetailsScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.PaymentDetailsScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.payment_title
import org.jetbrains.compose.resources.stringResource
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
        title = stringResource(Res.string.payment_title),
        onBack = onBack,
        backEnabled = !state.busy,
        actions = {
            RecordMenu(
                enabled = !state.busy,
                onEdit = if (state.canEdit) onEdit else null,
                onDelete = if (state.canEdit) viewModel::onDeleteRequested else null,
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
