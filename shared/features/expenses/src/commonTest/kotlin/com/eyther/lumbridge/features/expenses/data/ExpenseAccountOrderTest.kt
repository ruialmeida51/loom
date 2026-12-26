package com.eyther.lumbridge.features.expenses.data

import com.eyther.lumbridge.features.expenses.data.local.datasource.CommonExpenseAccountOrderDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class ExpenseAccountOrderTest {
    @Test
    fun theOrderIsKeptForOnePersonInOneHousehold() = runTest {
        orderOf(household = "home", user = "you").save(ids = listOf("b", "a"))

        assertEquals(listOf("b", "a"), orderOf(household = "home", user = "you").stream().value)
        assertEquals(emptyList(), orderOf(household = "office", user = "you").stream().value)
        assertEquals(emptyList(), orderOf(household = "home", user = "alex").stream().value)
    }

    private fun orderOf(household: String, user: String): CommonExpenseAccountOrderDataSource =
        CommonExpenseAccountOrderDataSource(
            context = HouseholdContextDomain(
                id = household,
                userId = user,
                name = "Home",
                currency = "EUR",
                timeZone = "Europe/Lisbon",
            ),
        )
}
