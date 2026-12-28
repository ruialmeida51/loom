package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterExpenseFormBottomSheets
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.model.sheet.ExpenseFormSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsScreenDomain
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpenseFormScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.bill_new_title
import com.eyther.lumbridge.shared.entrypoint.generated.resources.flow_add_expense
import com.eyther.lumbridge.shared.entrypoint.generated.resources.flow_edit_expense
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The expense draft outlives transient split/date editors; dismissing a split never commits it. */
@Composable
internal fun ExpenseFormPage(
    accountId: String,
    expenseId: String?,
    recurring: Boolean = false,
    scans: Boolean = false,
    onBack: () -> Unit,
    onSaved: (amount: String?, ticked: Int) -> Unit,
    onAlreadySaved: (accountId: String, expenseId: String, photoMayBeMissing: Boolean) -> Unit,
    onViewReceipt: () -> Unit = {},
    contentRevision: Int = 0,
    onViewBill: (billId: String) -> Unit = {},
) {
    val viewModel: ExpenseFormScreenViewModelContract = koinViewModel {
        parametersOf(
            ExpenseFormScreenViewModelContract.Params(
                accountId = accountId,
                expenseId = expenseId,
                recurring = recurring,
                scans = scans,
            ),
        )
    }
    val formState by viewModel.state.platformCollectAsStateOnStart()
    LaunchedEffect(contentRevision) { viewModel.onContentChanged() }
    ScreenAnalyticsEffect(screen = AnalyticsScreenDomain.EXPENSE_FORM)
    val controller = rememberBottomSheetController()
    RegisterExpenseFormBottomSheets(controller = controller, viewModel = viewModel)
    BottomSheetLayout(controller = controller, dismissEnabled = !formState.busy, onDismissed = {}) {
        FlowScaffold(
            title = stringResource(
                when {
                    expenseId != null -> Res.string.flow_edit_expense
                    // Repeating an expense makes it a bill.
                    formState.repeats -> Res.string.bill_new_title
                    else -> Res.string.flow_add_expense
                },
            ),
            onBack = onBack,
            backEnabled = !formState.busy,
        ) {
            ExpenseFormScreen(
                viewModel = viewModel,
                onSaved = onSaved,
                onAlreadySaved = onAlreadySaved,
                onViewReceipt = onViewReceipt,
                onViewBill = onViewBill,
                onEditSplit = { amount ->
                    controller.showBottomSheet(ExpenseFormSheets.Split(amountMinor = amount))
                },
                onChooseDate = { controller.showBottomSheet(ExpenseFormSheets.Date) },
                onViewBoughtItems = {
                    controller.showBottomSheet(ExpenseFormSheets.BoughtItems)
                },
            )
        }
    }
    BusyNavigationGuard(busy = formState.busy)
}
