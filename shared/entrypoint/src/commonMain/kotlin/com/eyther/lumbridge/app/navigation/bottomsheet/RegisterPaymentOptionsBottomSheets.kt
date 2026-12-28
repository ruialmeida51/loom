package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.RecordMenu
import com.eyther.lumbridge.app.navigation.model.sheet.PaymentOptionsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.account.presentation.components.bottomsheet.PaymentOptionBottomSheet
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.PaymentOptionsScreenViewModelContract

/** One way to be paid back, being added or changed. */
@Composable
internal fun RegisterPaymentOptionsBottomSheets(
    controller: BottomSheetController,
    viewModel: PaymentOptionsScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val shown = rememberLastOpen(value = state.form?.let { it to state.isNew })
    controller.registerBottomSheet<PaymentOptionsSheets.Form> {
        shown?.let { (option, isNew) ->
            PaymentOptionBottomSheet(
                option = option,
                isNew = isNew,
                busy = state.busy,
                canSave = state.canSave,
                error = state.formError,
                onKind = viewModel::onKindChanged,
                onValue = viewModel::onValueChanged,
                onName = viewModel::onNameChanged,
                onSave = viewModel::onSave,
                onClose = viewModel::onCloseForm,
                onDismissError = viewModel::onDismissError,
                menu = if (isNew) {
                    null
                } else {
                    {
                        RecordMenu(
                            enabled = !state.busy,
                            onEdit = null,
                            onDelete = viewModel::onDelete,
                        )
                    }
                },
            )
        }
    }
}
