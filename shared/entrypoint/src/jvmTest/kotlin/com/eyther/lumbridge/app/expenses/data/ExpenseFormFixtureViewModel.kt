package com.eyther.lumbridge.app.expenses.data

import com.eyther.lumbridge.features.expenses.domain.errors.ReceiptError
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

/** Shows one state of the expense form, and counts what is tried again. */
internal class ExpenseFormFixtureViewModel(
    initial: ExpenseFormState,
) : ExpenseFormScreenViewModelContract() {
    override val state: MutableStateFlow<ExpenseFormState> = MutableStateFlow(initial)
    var retries: Int = 0

    override fun onReceiptPickerOpened() = Unit

    override fun onReceiptPickerCancelled() = Unit

    override fun onReceiptPicked(bytes: ByteArray) = Unit

    override fun onReceiptPickFailed(error: ReceiptError) = Unit

    override fun onReceiptDiscarded() =
        state.update { it.copy(scan = null, receiptPhoto = null) }

    override fun onBoughtItemToggled(id: String) =
        state.update { it.copy(scan = it.scan?.toggled(id)) }

    override fun onReadingCancelled() =
        state.update { it.copy(receiptPreparing = false) }

    override fun onListsRetried() = Unit

    override fun onKeepsPhotoChanged(value: Boolean) = Unit

    override fun onReceiptRetry() {
        retries++
    }

    override fun onKeepExpense() = Unit

    override fun onTitleChanged(value: String) = Unit

    override fun onAmountChanged(value: String) = Unit

    override fun onPayerChanged(value: String) = Unit

    override fun onDateChanged(value: LocalDate) = Unit

    override fun onCategoryChanged(value: ExpenseCategoryDomain) = Unit

    override fun onRepeatsChanged(value: Boolean) = Unit

    override fun onContentChanged() = Unit

    override fun onEntryCurrencyChanged(code: String) = Unit

    override fun onRateChanged(value: String) = Unit

    override fun onAccountChanged(id: String) = Unit

    override fun onEditSplit() = Unit

    override fun onSplitParticipantToggled(id: String) = Unit

    override fun onSplitConfirmed(selection: ExpenseSplitSelectionDomain) = Unit

    override fun onSave() = Unit

    override fun onRetry() = Unit

    override fun onDismissError() = Unit

    override fun onNavigationHandled() = Unit
}
