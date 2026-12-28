package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.model.sheet.ExpenseFormSheets
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.viewmodel.rememberHostViewModelStoreOwner
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsScreenDomain
import com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet.BoughtItemsBottomSheet
import com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet.ExpenseDateBottomSheet
import com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet.ExpenseSplitBottomSheet
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseSplitViewModelContract
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The day of an expense, how it is split and what its receipt ticks off. Closing the split keeps
 * the one it had.
 */
@Composable
internal fun RegisterExpenseFormBottomSheets(
    controller: BottomSheetController,
    viewModel: ExpenseFormScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<ExpenseFormSheets.Date> {
        ExpenseDateBottomSheet(
            date = state.occurredOn ?: today(),
            onSelected = { date ->
                viewModel.onDateChanged(date)
                controller.hideBottomSheet()
            },
            onClose = controller::hideBottomSheet,
        )
    }
    controller.registerBottomSheet<ExpenseFormSheets.BoughtItems> {
        state.scan?.let { scan ->
            BoughtItemsBottomSheet(
                scan = scan,
                onToggle = viewModel::onBoughtItemToggled,
                onClose = controller::hideBottomSheet,
            )
        }
    }
    controller.registerBottomSheet<ExpenseFormSheets.Split> { sheet ->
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
