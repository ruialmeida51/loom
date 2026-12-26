package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpenseAccountFormScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseAccountFormScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.flow_edit_account
import com.eyther.lumbridge.shared.entrypoint.generated.resources.flow_new_account
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** @param accountId Null starts a new account. */
@Composable
internal fun ExpenseAccountFormPage(
    accountId: String?,
    savedWhileAway: Boolean,
    onBack: () -> Unit,
    onSaved: (accountId: String) -> Unit,
    onAlreadySaved: (accountId: String) -> Unit,
) {
    val viewModel: ExpenseAccountFormScreenViewModelContract = koinViewModel {
        parametersOf(ExpenseAccountFormScreenViewModelContract.Params(accountId = accountId))
    }
    val state by viewModel.state.platformCollectAsStateOnStart()
    FlowScaffold(
        title = stringResource(
            if (accountId == null) Res.string.flow_new_account
            else Res.string.flow_edit_account,
        ),
        onBack = onBack,
        backEnabled = !state.busy,
    ) {
        ExpenseAccountFormScreen(
            viewModel = viewModel,
            onSaved = onSaved,
            onAlreadySaved = onAlreadySaved,
            savedWhileAway = savedWhileAway,
        )
    }
    BusyNavigationGuard(busy = state.busy)
}
