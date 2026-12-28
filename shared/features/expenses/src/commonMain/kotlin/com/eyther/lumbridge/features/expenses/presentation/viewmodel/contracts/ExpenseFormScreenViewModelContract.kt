package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.expenses.domain.errors.ReceiptError
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDate

abstract class ExpenseFormScreenViewModelContract : LoomViewModel() {
    /**
     * @param scans Opens the camera at once, for somebody who only wants to add a receipt.
     * @param recurring Opens a new expense with "Repeat every month" already on.
     */
    data class Params(
        val accountId: String,
        val expenseId: String? = null,
        val recurring: Boolean = false,
        val scans: Boolean = false,
    )

    @Stable
    sealed interface RedirectTo {
        /**
         * @param amount As it is written for people, or null when it was saved before the app
         * was closed.
         * @param ticked How many things it ticked off the shopping lists.
         */
        @Stable data class Saved(val amount: String?, val ticked: Int) : RedirectTo

        @Stable data object TakeReceiptPhoto : RedirectTo

        /** It had been saved before the app was closed, perhaps without the last changes. */
        @Stable
        data class AlreadySaved(
            val accountId: String,
            val expenseId: String,
            val photoMayBeMissing: Boolean,
        ) : RedirectTo

        @Stable data class EditSplit(val amountMinor: Long) : RedirectTo
    }

    abstract val state: StateFlow<ExpenseFormState>

    /** The camera or gallery opens over the form, and Android may close the app behind it. */
    abstract fun onReceiptPickerOpened()

    abstract fun onReceiptPickerCancelled()

    abstract fun onReceiptPicked(bytes: ByteArray)

    abstract fun onReceiptPickFailed(error: ReceiptError)

    abstract fun onReceiptDiscarded()

    /** Leaves the form, and any photo before this one, as they were. */
    abstract fun onReadingCancelled()

    /** Looks for what was bought again, after the shopping lists could not be loaded. */
    abstract fun onListsRetried()

    /** Ticks something the receipt seems to hold, or leaves it on its list. */
    abstract fun onBoughtItemToggled(id: String)

    abstract fun onKeepsPhotoChanged(value: Boolean)

    abstract fun onReceiptRetry()

    abstract fun onKeepExpense()

    abstract fun onTitleChanged(value: String)

    abstract fun onAmountChanged(value: String)

    abstract fun onPayerChanged(value: String)

    abstract fun onDateChanged(value: LocalDate)

    abstract fun onCategoryChanged(value: ExpenseCategoryDomain)

    abstract fun onRepeatsChanged(value: Boolean)

    /** Something was saved elsewhere, such as on the page of its regular bill. */
    abstract fun onContentChanged()

    /**
     * The currency the amount was paid in; today's rate is fetched when it is not the account's.
     */
    abstract fun onEntryCurrencyChanged(code: String)

    /** A rate the person typed, which then sticks over the fetched one. */
    abstract fun onRateChanged(value: String)

    /** Moves a new expense to another account; its split resets to that account's people. */
    abstract fun onAccountChanged(id: String)

    abstract fun onEditSplit()

    /** Adds or removes someone from an equal split, straight from the form. */
    abstract fun onSplitParticipantToggled(id: String)

    abstract fun onSplitConfirmed(selection: ExpenseSplitSelectionDomain)

    abstract fun onSave()

    abstract fun onRetry()

    abstract fun onDismissError()

    abstract fun onNavigationHandled()
}
