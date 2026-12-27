package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.EnteredAmountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseReceiptDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.ReceiptPhotoDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.form_repeat_currency
import com.eyther.lumbridge.features.expenses.generated.resources.form_repeat_on
import com.eyther.lumbridge.features.expenses.generated.resources.form_repeat_pauses
import com.eyther.lumbridge.features.expenses.generated.resources.form_repeat_resumes
import com.eyther.lumbridge.features.expenses.presentation.mapper.equalShareText
import com.eyther.lumbridge.features.expenses.presentation.model.ReceiptPhotoUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.datetime.LocalDate

/**
 * @param opensAtOnce The first fields can be typed in while the rest loads. What was kept from
 * before the app was closed has to load first, or it would replace what is typed.
 */
data class ExpenseFormState(
    val userId: String,
    val today: LocalDate? = null,
    val account: ExpenseAccountDomain? = null,
    val accounts: List<ExpenseAccountDomain> = emptyList(),
    val switchingAccount: Boolean = false,
    val editing: Boolean = false,
    val opensAtOnce: Boolean = true,
    val expense: ExpenseDomain? = null,
    val members: List<MemberDomain> = emptyList(),
    val title: String = "",
    val amount: String = "",
    val occurredOn: LocalDate? = null,
    val paidBy: String = "",
    val category: ExpenseCategoryDomain = ExpenseCategoryDomain.OTHER,
    val recurring: Boolean = false,
    val entryCurrency: String? = null,
    val rate: String? = null,
    val rateIsCustom: Boolean = false,
    val rateLoading: Boolean = false,
    val rateError: TextResource? = null,
    val split: ExpenseSplitSelectionDomain =
        ExpenseSplitSelectionDomain(ExpenseSplitMethodDomain.EQUAL, emptySet()),
    val loading: Boolean = true,
    val busy: Boolean = false,
    val error: TextResource? = null,
    val notice: TextResource? = null,
    val receipt: ExpenseReceiptDomain? = null,
    val receiptPhoto: ReceiptPhotoDomain? = null,
    val receiptLoading: Boolean = false,
    val receiptReady: Boolean = false,
    val receiptPreparing: Boolean = false,
    val receiptError: TextResource? = null,
    val receiptPending: Boolean = false,
    val photoNotKept: Boolean = false,
    val redirectTo: ExpenseFormScreenViewModelContract.RedirectTo? = null,
) {
    val readyForInput: Boolean = opensAtOnce || account != null

    // Shown until the receipt has loaded: a chosen photo can't be saved before that.
    val receiptLoadError: TextResource? = if (receiptReady || receiptLoading) null else receiptError

    val receiptPhotoUi: ReceiptPhotoUi? = receiptPhoto?.let {
        ReceiptPhotoUi(id = it.id, data = it.data)
    }

    val currency: String = account?.currency ?: "EUR"

    // The currency the amount is typed in.
    val amountCurrency: String = entryCurrency ?: currency

    val enteredAmount: EnteredAmountDomain = EnteredAmountDomain(
        text = amount,
        currency = amountCurrency,
        accountCurrency = currency,
        rate = rate,
    )

    // What Save is about to record, once the amount reads as money.
    val saveAmount: String? = runCatching {
            MoneyDomain.parse(text = amount, currency = amountCurrency).formatted()
        }
        .getOrNull()

    // "= €55.42 in this account" while the amount is in another currency and can be converted.
    val convertedAmount: String? = if (!enteredAmount.isForeign || rate == null) {
        null
    } else {
        runCatching {
                MoneyDomain(minorUnits = enteredAmount.accountMinor(), currency = currency)
                    .formatted()
            }
            .getOrNull()
    }

    // Other currencies are for one-off expenses; recurring bills stay in the account's.
    val canChooseCurrency: Boolean = !recurring &&
        expense?.recurring != true &&
        !busy &&
        !receiptPending

    // What a saved expense was paid in is part of it, so that one can't become a bill.
    val canRepeat: Boolean = !busy && !receiptPending && (!editing || entryCurrency == null)

    // Its regular bill, which has a page of its own.
    val billId: String? = expense?.billId

    val repeatNote: TextResource? = when {
        editing && entryCurrency != null -> TextResource.Resource(Res.string.form_repeat_currency)
        billId != null && recurring == expense?.repeats -> null
        billId != null && recurring -> TextResource.Resource(Res.string.form_repeat_resumes)
        billId != null -> TextResource.Resource(Res.string.form_repeat_pauses)
        recurring && occurredOn != null ->
            TextResource.Resource(Res.string.form_repeat_on, listOf(occurredOn.day))
        else -> null
    }

    // Each person's share while splitting equally, once an amount is typed.
    val equalShare: String? = split.equalShareText(
        amountMinor = runCatching {
            MoneyDomain.parse(text = amount, currency = amountCurrency).minorUnits
        }
            .getOrNull(),
        currency = amountCurrency,
    )

    // A new expense can move between accounts until it is saved.
    val canChooseAccount: Boolean = !editing &&
        !busy &&
        !receiptPending &&
        !switchingAccount &&
        accounts.size > 1

    val canSave: Boolean = !receiptPreparing &&
        (receiptPhoto == null || receiptReady) &&
        !loading &&
        !busy &&
        !switchingAccount &&
        (!enteredAmount.isForeign || rate != null) &&
        title.isNotBlank() &&
        amount.isNotBlank() &&
        account?.canAddExpense(userId = userId) == true
}
