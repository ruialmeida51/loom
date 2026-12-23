package com.eyther.lumbridge.features.wishlists.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.coroutines.flow.flowOf

class MembersFixture(names: List<String>) : HouseholdDataSource {
    private val members = AppResult.Success(
        names.map { MemberDomain(id = it, name = it, role = "member") },
    )

    override fun streamMembers(householdId: String) = flowOf(members)

    override suspend fun getMembers(householdId: String) = members

    override suspend fun getHouseholds(): AppResult<List<HouseholdDomain>> = unused()

    override suspend fun createHousehold(
        name: String,
        currency: String,
        timeZone: String,
    ): AppResult<HouseholdDomain> = unused()

    override suspend fun joinHousehold(token: String): AppResult<Unit> = unused()

    override suspend fun revokeInvitation(householdId: String): AppResult<Unit> = unused()

    override suspend fun createInvitation(householdId: String): AppResult<String> = unused()

    private fun unused(): Nothing = error("Only the people at home are needed here.")
}
