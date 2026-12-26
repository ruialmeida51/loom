package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpenseSearchScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseSearchScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_search_expenses
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun ExpenseSearchPage(
    accountId: String,
    hostViewModel: BalancesHostViewModelContract,
    contentRevision: Int,
    active: Boolean,
    onBack: () -> Unit,
    onOpenExpense: (expense: ExpenseDomain) -> Unit,
    onOpenPayment: (settlement: SettlementDomain) -> Unit,
) {
    val viewModel: ExpenseSearchScreenViewModelContract = koinViewModel {
        parametersOf(ExpenseSearchScreenViewModelContract.Params(accountId = accountId))
    }
    LaunchedEffect(active, contentRevision) {
        if (active) viewModel.onContentChanged()
    }
    FlowScaffold(
        title = stringResource(Res.string.toolbar_search_expenses),
        onBack = onBack,
    ) {
        ExpenseSearchScreen(
            viewModel = viewModel,
            hostViewModel = hostViewModel,
            onOpenExpense = onOpenExpense,
            onOpenPayment = onOpenPayment,
        )
    }
}
