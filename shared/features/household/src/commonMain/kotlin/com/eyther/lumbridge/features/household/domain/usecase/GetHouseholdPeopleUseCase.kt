package com.eyther.lumbridge.features.household.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** Who lives in each of the user's households; one that cannot be read is left out. */
class GetHouseholdPeopleUseCase(
    private val householdDataSource: HouseholdDataSource,
) {

    suspend operator fun invoke(householdIds: List<String>): Map<String, List<MemberDomain>> =
        coroutineScope {
            householdIds
                .map { id ->
                    async { id to householdDataSource.getMembers(householdId = id).getOrNull() }
                }
                .awaitAll()
                .mapNotNull { (id, members) -> members?.let { id to it } }
                .toMap()
        }
}
