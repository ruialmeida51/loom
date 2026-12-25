package com.eyther.lumbridge.features.expenses.data.network

import com.eyther.lumbridge.features.expenses.data.network.mapper.toDomain
import com.eyther.lumbridge.features.expenses.data.network.model.response.ExpenseResponse
import com.eyther.lumbridge.features.expenses.domain.model.OriginalAmountDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.serialization.json.JsonPrimitive

class ExpenseRateMapperTest {
    @Test
    fun theZerosTheServerAddsToARateChangeNothing() {
        val expense = paidInPounds(rate = "1.1546000000").toDomain()

        assertEquals(OriginalAmountDomain("GBP", 4800, "1.1546"), expense.original)
        assertEquals(expense.amountMinor, expense.original?.convertedMinor())
    }

    @Test
    fun aRateThatCannotBeReadLeavesTheAccountAmount() {
        for (rate in listOf("1.15461234", "0", "99999", "NaN", "")) {
            val expense = paidInPounds(rate = rate).toDomain()

            assertNull(expense.original, "Rate <$rate>")
            assertEquals(5542L, expense.amountMinor)
        }
    }

    private fun paidInPounds(rate: String) = ExpenseResponse(
        id = "expense",
        accountId = "home",
        version = 1,
        createdBy = "you",
        splitMethod = "equal",
        splitValues = emptyMap(),
        title = "Taxi",
        amountMinor = 5542,
        paidBy = "you",
        category = "other",
        occurredOn = "2026-05-01",
        shares = mapOf("you" to 2771L, "alex" to 2771L),
        recurring = false,
        originalCurrency = "GBP",
        originalAmountMinor = 4800,
        exchangeRate = JsonPrimitive(rate),
    )
}
