package com.eyther.lumbridge.features.expenses.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.orNullWhenMissing
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountDataSource
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseFormDomain
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.firstOrNull

class GetExpenseFormUseCase(
    private val expenseAccountDataSource: ExpenseAccountDataSource,
    private val getExpenseUseCase: GetExpenseUseCase,
    private val householdDataSource: HouseholdDataSource,
    private val context: HouseholdContextDomain,
) {
    /**
     * @param mayBeMissing Whether [expenseId] may turn out not to be saved, and so be new. It is
     * only looked for in [accountId], not in an account it was moved to since.
     */
    suspend operator fun invoke(
        accountId: String,
        expenseId: String?,
        refreshReferences: Boolean = false,
        mayBeMissing: Boolean = false,
    ): AppResult<ExpenseFormDomain> = safeCall {
        coroutineScope {
            val accountRequest = async {
                if (refreshReferences)
                    expenseAccountDataSource.getAccount(id = accountId).getOrThrow()
                else expenseAccountDataSource.getReferenceAccount(id = accountId).getOrThrow()
            }
            val membersRequest = async {
                when {
                    expenseId != null -> {
                        householdDataSource.getMemberHistory(householdId = context.id).getOrThrow()
                    }
                    refreshReferences -> {
                        householdDataSource.getMembers(householdId = context.id).getOrThrow()
                    }
                    else -> {
                        householdDataSource
                            .getMemberReferences(householdId = context.id)
                            .getOrThrow()
                    }
                }
            }
            val expenseRequest = async {
                expenseId?.let { id ->
                    val expense = getExpenseUseCase(id = id, accountId = accountId)
                    if (mayBeMissing) expense.orNullWhenMissing() else expense.getOrThrow()
                }
            }
            val accountsRequest = async {
                if (expenseId != null && !mayBeMissing) emptyList()
                else
                    // A missing list only hides the choice; the expense still goes to its account.
                    expenseAccountDataSource.stream().firstOrNull()
                        ?.getOrNull()
                        ?.filter { it.canAddExpense(userId = context.userId) }
                        .orEmpty()
            }
            val account = accountRequest.await()
            val expense = expenseRequest.await()
            ExpenseFormDomain(
                account = account,
                members = account.withGuests(membersRequest.await()).filter {
                    it.id in account.participantIds &&
                        (it.active ||
                            it.id == expense?.paidBy ||
                            it.id in expense?.shares.orEmpty())
                },
                expense = expense,
                accounts = if (expense != null) {
                    emptyList()
                } else {
                    accountsRequest.await().ifEmpty { listOf(account) }
                },
            )
        }
    }
}
