package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.model.sheet.RecurringExpenseFormSheets
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.viewmodel.rememberHostViewModelStoreOwner
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsScreenDomain
import com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet.ExpenseDateBottomSheet
import com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet.ExpenseSplitBottomSheet
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseSplitViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormScreenViewModelContract
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The next day of a bill and how it is split. Closing the split keeps the one it had. */
@Composable
internal fun RegisterRecurringExpenseFormBottomSheets(
    controller: BottomSheetController,
    viewModel: RecurringExpenseFormScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<RecurringExpenseFormSheets.Date> {
        ExpenseDateBottomSheet(
            date = state.nextOn ?: today(),
            onSelected = { date ->
                viewModel.onDateChanged(date)
                controller.hideBottomSheet()
            },
            onClose = controller::hideBottomSheet,
        )
    }
    controller.registerBottomSheet<RecurringExpenseFormSheets.Split> { sheet ->
        val splitOwner = rememberHostViewModelStoreOwner()
        val splitViewModel: ExpenseSplitViewModelContract = koinViewModel(
            viewModelStoreOwner = splitOwner,
        ) {
            parametersOf(
                ExpenseSplitViewModelContract.Params(
                    amountMinor = sheet.amountMinor,
                    currency = state.currency,
                    members = state.members,
                    selection = state.split,
                ),
            )
        }
        ScreenAnalyticsEffect(screen = AnalyticsScreenDomain.EXPENSE_SPLIT)
        ExpenseSplitBottomSheet(
            viewModel = splitViewModel,
            onConfirmed = { selection ->
                viewModel.onSplitConfirmed(selection)
                controller.hideBottomSheet()
            },
            onClose = controller::hideBottomSheet,
        )
    }
}
