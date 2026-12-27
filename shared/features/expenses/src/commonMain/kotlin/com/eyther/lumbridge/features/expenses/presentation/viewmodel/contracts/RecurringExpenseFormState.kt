package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.bill_delete_message
import com.eyther.lumbridge.features.expenses.generated.resources.bill_delete_title
import com.eyther.lumbridge.features.expenses.generated.resources.detail_delete
import com.eyther.lumbridge.features.expenses.generated.resources.ui_cancel
import com.eyther.lumbridge.features.expenses.presentation.mapper.equalShareText
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

data class RecurringExpenseFormState(
    val userId: String,
    val rule: RecurringExpenseDomain? = null,
    val actorIsOwner: Boolean = false,
    val account: ExpenseAccountDomain? = null,
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val title: String = "",
    val amount: String = "",
    val paidBy: String = "",
    val nextOn: LocalDate? = null,
    val split: ExpenseSplitSelectionDomain =
        ExpenseSplitSelectionDomain(ExpenseSplitMethodDomain.AMOUNTS, emptySet()),
    val loading: Boolean = true,
    val busy: Boolean = false,
    val redirectTo: RecurringExpenseFormScreenViewModelContract.RedirectTo? = null,
    val error: TextResource? = null,
    val notice: TextResource? = null,
    val showsDeletion: Boolean = false,
    val deleteError: TextResource? = null,
) {
    val payerMembers: ImmutableList<MemberDomain> = members
        .filter { it.active || it.id == rule?.paidBy }
        .toImmutableList()
    // A bill set for the 31st is due on the 28th in February, but still belongs to the 31st.
    val billDay: Int? = if (nextOn == rule?.nextOn) rule?.anchorDay else nextOn?.day
    val currency: String = account?.currency ?: "EUR"
    val amountMinor: Long? = try {
        MoneyDomain.parse(text = amount, currency = currency).minorUnits
    } catch (_: AppError) {
        null
    }
    val equalShare: String? = split.equalShareText(amountMinor = amountMinor, currency = currency)
    val canManage: Boolean = rule?.canManage(userId = userId, isOwner = actorIsOwner) == true
    val canDelete: Boolean = rule?.canDelete(userId = userId, isOwner = actorIsOwner) == true
    val canEdit: Boolean = canManage && !busy
    val isPaused: Boolean = rule != null && !rule.active && !rule.cancelled
    val deleteConfirmation: DestructiveConfirmationUi? = if (showsDeletion && rule != null) {
        DestructiveConfirmationUi(
            title = TextResource.Resource(Res.string.bill_delete_title),
            message = TextResource.Resource(
                Res.string.bill_delete_message,
                args = listOf(rule.title),
            ),
            confirmText = TextResource.Resource(Res.string.detail_delete),
            cancelText = TextResource.Resource(Res.string.ui_cancel),
        )
    } else {
        null
    }
    val canSave: Boolean = !loading &&
        !busy &&
        redirectTo == null &&
        title.isNotBlank() &&
        amount.isNotBlank() &&
        account?.archived == false &&
        canManage
}
