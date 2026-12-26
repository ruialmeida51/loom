package com.eyther.lumbridge.features.expenses.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountDataSource
import com.eyther.lumbridge.features.expenses.domain.model.AccountPeopleDomain
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** Loads an account beside everyone its records can name. */
class GetAccountPeopleUseCase(
    private val expenseAccountDataSource: ExpenseAccountDataSource,
    private val householdDataSource: HouseholdDataSource,
    private val context: HouseholdContextDomain,
) {
    suspend operator fun invoke(accountId: String): AppResult<AccountPeopleDomain> = safeCall {
        coroutineScope {
            val accountRequest = async {
                expenseAccountDataSource.getReferenceAccount(id = accountId).getOrThrow()
            }
            val membersRequest = async {
                householdDataSource.getMemberHistory(householdId = context.id).getOrThrow()
            }
            val account = accountRequest.await()

            AccountPeopleDomain(
                account = account,
                people = account.withGuests(members = membersRequest.await()),
            )
        }
    }
}
