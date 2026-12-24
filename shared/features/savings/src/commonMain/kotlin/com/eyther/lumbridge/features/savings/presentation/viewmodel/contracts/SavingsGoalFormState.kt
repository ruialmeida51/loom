package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsIconDomain
import kotlinx.datetime.LocalDate

data class SavingsGoalFormState(
    val currency: String,
    val today: LocalDate,
    val goal: SavingsGoalDomain? = null,
    val name: String = "",
    val amount: String = "",
    val icon: SavingsIconDomain = SavingsIconDomain.TRIP,
    val targetMonth: LocalDate? = null,
    val remindMonthly: Boolean = true,
    val peopleCount: Int = 1,
    val loading: Boolean = true,
    val busy: Boolean = false,
    val redirectTo: SavingsGoalFormScreenViewModelContract.RedirectTo? = null,
    val error: TextResource? = null,
    val notice: TextResource? = null,
) {
    val isNew: Boolean = goal?.isNew == true
    val targetMinor: Long? = safeCall {
        MoneyDomain.parse(text = amount, currency = currency).minorUnits
    }
        .getOrNull()

    // An amount that can't be read is a mistake to fix, not a goal without one.
    private val amountReady = amount.isBlank() || targetMinor != null
    val monthlyMinor: Long? = goal
        ?.copy(targetMinor = targetMinor, targetMonth = targetMonth)
        ?.monthlyMinor(today = today)
    val canSave: Boolean = goal != null && !busy && name.isNotBlank() && amountReady
}
