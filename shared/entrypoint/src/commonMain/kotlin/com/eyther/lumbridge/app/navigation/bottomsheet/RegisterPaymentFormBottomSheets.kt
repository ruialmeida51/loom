package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.PaymentFormSheets
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet.ExpenseDateBottomSheet
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.PaymentFormScreenViewModelContract

/** The day a payment was made. */
@Composable
internal fun RegisterPaymentFormBottomSheets(
    controller: BottomSheetController,
    viewModel: PaymentFormScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<PaymentFormSheets.Date> {
        ExpenseDateBottomSheet(
            date = state.occurredOn ?: today(),
            onSelected = { date ->
                viewModel.onDateChanged(date)
                controller.hideBottomSheet()
            },
            onClose = controller::hideBottomSheet,
        )
    }
}
