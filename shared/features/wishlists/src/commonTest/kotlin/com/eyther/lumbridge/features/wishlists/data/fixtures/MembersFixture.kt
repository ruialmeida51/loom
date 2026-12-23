package com.eyther.lumbridge.features.wishlists.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.coroutines.flow.MutableStateFlow

class MembersFixture(names: List<String>) : HouseholdDataSource {
    private val members = MutableStateFlow(membersOf(names))

    fun answerAgain(names: List<String>) {
        members.value = membersOf(names)
    }

    override fun streamMembers(householdId: String) = members

    override suspend fun getMembers(householdId: String) = members.value

    override suspend fun getHouseholds(): AppResult<List<HouseholdDomain>> = unused()

    override suspend fun createHousehold(
        name: String,
        currency: String,
        timeZone: String,
    ): AppResult<HouseholdDomain> = unused()

    override suspend fun joinHousehold(token: String): AppResult<Unit> = unused()

    override suspend fun revokeInvitation(householdId: String): AppResult<Unit> = unused()

    override suspend fun createInvitation(householdId: String): AppResult<String> = unused()

    private fun membersOf(names: List<String>) =
        AppResult.Success(names.map { MemberDomain(id = it, name = it, role = "member") })

    private fun unused(): Nothing = error("Only the people at home are needed here.")
}
