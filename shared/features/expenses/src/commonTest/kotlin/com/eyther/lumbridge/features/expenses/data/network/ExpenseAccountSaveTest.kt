package com.eyther.lumbridge.features.expenses.data.network

import com.eyther.lumbridge.features.expenses.data.network.mapper.toRequest
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountIconDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ExpenseAccountSaveTest {

    @Test
    fun theNameAndTheIconTravelInOneRequest() {
        val account = ExpenseAccountDomain(
            id = "trip",
            name = "Porto",
            currency = "EUR",
            memberIds = setOf("you"),
            icon = ExpenseAccountIconDomain.FOOD,
            version = 3,
        )

        val changed = account.toRequest(
            householdId = "home",
            newIcon = ExpenseAccountIconDomain.GIFT,
        )
        assertEquals("Porto", changed.name)
        assertEquals("gift", changed.newIcon)
        assertNull(account.toRequest(householdId = "home", newIcon = null).newIcon)
    }
}
