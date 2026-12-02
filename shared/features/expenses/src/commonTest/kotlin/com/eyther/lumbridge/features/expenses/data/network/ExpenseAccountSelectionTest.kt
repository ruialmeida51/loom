package com.eyther.lumbridge.features.expenses.data.network

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.features.expenses.data.network.datasource.CommonExpenseAccountDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class ExpenseAccountSelectionTest {

    /**
     * A household graph rebuilt mid-session makes a second account source while screens from the
     * first are still open; both must follow the same selected account.
     */
    @Test
    fun everySourceForAHouseholdFollowsOneSelection() = runTest {
        val context =
            HouseholdContextDomain("selection-home", "selection-user", "Home", "EUR", "Europe/Lisbon")
        val first = CommonExpenseAccountDataSource(SupabaseAccess(client = null), context)
        first.selectAccount("trip")
        val second = CommonExpenseAccountDataSource(SupabaseAccess(client = null), context)
        assertEquals("trip", second.streamSelection().value)

        second.selectAccount(context.id)
        assertEquals(context.id, first.streamSelection().value)
    }
}
