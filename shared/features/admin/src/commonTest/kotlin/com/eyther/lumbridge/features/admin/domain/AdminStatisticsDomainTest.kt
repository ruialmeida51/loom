package com.eyther.lumbridge.features.admin.domain

import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain
import com.eyther.lumbridge.features.admin.domain.model.HouseholdUsageDomain
import kotlin.test.Test
import kotlin.test.assertEquals

class AdminStatisticsDomainTest {

    @Test
    fun sharesAndAveragesRoundToSomethingReadable() {
        val statistics = statistics(people = 48, active = 31, households = 19, members = 47)

        assertEquals(64, statistics.activePeoplePercent)
        assertEquals(25L, statistics.peoplePerHouseholdTenths)
        assertEquals(89, statistics.usagePercent(17))
    }

    @Test
    fun anEmptyLoomShowsZeroesInsteadOfFailing() {
        val statistics = statistics(people = 0, active = 0, households = 0, members = 0)

        assertEquals(0, statistics.activePeoplePercent)
        assertEquals(0L, statistics.peoplePerHouseholdTenths)
        assertEquals(0, statistics.usagePercent(0))
    }

    private fun statistics(people: Long, active: Long, households: Long, members: Long) =
        AdminStatisticsDomain(
            people = people,
            newPeople = 0,
            activePeople = active,
            households = households,
            newHouseholds = 0,
            householdMembers = members,
            weeklyHouseholds = emptyList(),
            householdsUsing = HouseholdUsageDomain(shopping = 0, money = 0, tasks = 0, news = 0),
        )
}
