package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterRecurringExpenseFormBottomSheets
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.model.sheet.RecurringExpenseFormSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsScreenDomain
import com.eyther.lumbridge.features.expenses.presentation.screen.RecurringExpenseFormScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.bill_edit_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The expense draft outlives transient split/date editors; dismissing a split never commits it. */
@Composable
internal fun RecurringExpenseFormPage(
    accountId: String,
    ruleId: String,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val viewModel: RecurringExpenseFormScreenViewModelContract = koinViewModel {
        parametersOf(
            RecurringExpenseFormScreenViewModelContract.Params(
                accountId = accountId,
                ruleId = ruleId,
            ),
        )
    }
    val formState by viewModel.state.platformCollectAsStateOnStart()
    ScreenAnalyticsEffect(screen = AnalyticsScreenDomain.RECURRING_EXPENSES)
    val controller = rememberBottomSheetController()
    RegisterRecurringExpenseFormBottomSheets(controller = controller, viewModel = viewModel)
    BottomSheetLayout(controller = controller, dismissEnabled = !formState.busy, onDismissed = {}) {
        FlowScaffold(
            title = stringResource(Res.string.bill_edit_title),
            onBack = onBack,
            backEnabled = !formState.busy,
        ) {
            RecurringExpenseFormScreen(
                viewModel = viewModel,
                onSaved = onSaved,
                onSplit = { amount ->
                    controller.showBottomSheet(
                        RecurringExpenseFormSheets.Split(amountMinor = amount),
                    )
                },
                onDate = { controller.showBottomSheet(RecurringExpenseFormSheets.Date) },
            )
        }
    }
    BusyNavigationGuard(busy = formState.busy)
}
