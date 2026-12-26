package com.eyther.lumbridge.features.expenses.domain.usecase

import com.eyther.lumbridge.core.domain.features.Feature
import com.eyther.lumbridge.core.domain.features.FeatureGate
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.orNullWhenMissing
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountFormDomain
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersUseCase

class GetExpenseAccountFormUseCase(
    private val getExpenseAccountUseCase: GetExpenseAccountUseCase,
    private val getMembersUseCase: GetMembersUseCase,
    private val context: HouseholdContextDomain,
    private val featureGate: FeatureGate,
) {
    /** @param mayBeMissing Whether [id] may turn out not to be saved, and so be new. */
    suspend operator fun invoke(
        id: String?,
        mayBeMissing: Boolean = false,
    ): AppResult<ExpenseAccountFormDomain> = safeCall {
        val account = id?.let {
            val saved = getExpenseAccountUseCase(id = it)
            if (mayBeMissing) saved.orNullWhenMissing() else saved.getOrThrow()
        }
        ExpenseAccountFormDomain(
            account = account,
            members = getMembersUseCase(id = context.id, includeInactive = account != null)
                .getOrThrow()
                .filter { it.active || it.id in account?.memberIds.orEmpty() },
            guestsEnabled = featureGate.isEnabled(Feature.ACCOUNT_GUESTS),
        )
    }
}
