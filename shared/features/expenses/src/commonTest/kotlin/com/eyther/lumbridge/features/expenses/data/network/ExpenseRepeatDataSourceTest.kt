package com.eyther.lumbridge.features.expenses.data.network

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.features.expenses.data.fixtures.signedInClient
import com.eyther.lumbridge.features.expenses.data.network.datasource.CommonExpenseDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class ExpenseRepeatDataSourceTest {
    private val context = HouseholdContextDomain(
        id = "home",
        userId = "you",
        name = "Home",
        currency = "EUR",
        timeZone = "UTC",
    )

    private fun rent(bill: String): String =
        """[{"id":"rent","account_id":"home","version":3,"created_by":"you","title":"Rent",
            "split_method":"equal","split_values":{},"amount_minor":1000,"paid_by":"you",
            "category":"Bills","occurred_on":"2026-11-20","shares":{"you":1000},
            "recurring":true,"created_at":"2026-11-20T10:00:00Z"$bill}]"""

    @Test
    fun anExpenseKnowsItsBillAndWhetherThatIsRunning() = runTest {
        var bill = ""
        val client = signedInClient {
            respond(
                content = rent(bill = bill),
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        try {
            val source = CommonExpenseDataSource(
                access = SupabaseAccess(client = client),
                context = context,
            )
            // A server that does not say yet.
            val before = source.getExpense(id = "rent", accountId = "home").getOrThrow()
            assertNull(before.billId)
            assertFalse(before.repeats)

            bill = ""","bill_id":"rule","repeats":true"""
            val after = source.getExpense(id = "rent", accountId = "home").getOrThrow()
            assertEquals("rule", after.billId)
            assertTrue(after.repeats)
        } finally {
            client.close()
        }
    }

    @Test
    fun anEditThatStopsTheRepeatingIsOneWrite() = runTest {
        val written = mutableMapOf<String, JsonObject>()
        val client = signedInClient { request ->
            if (request.url.encodedPath.contains("/rpc/")) {
                written[request.url.encodedPath] =
                    Json.parseToJsonElement(request.body.toByteArray().decodeToString()).jsonObject
                respond(content = "\"rent\"")
            } else {
                respond(
                    content = rent(bill = ""),
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        }
        try {
            val source = CommonExpenseDataSource(
                access = SupabaseAccess(client = client),
                context = context,
            )
            val rent = source.getExpense(id = "rent", accountId = "home").getOrThrow()
            source.saveExpenseAndSetRepeat(expense = rent, repeats = false).getOrThrow()

            assertEquals(setOf("/rest/v1/rpc/save_expense_and_set_repeat"), written.keys)
            val sent = written.values.single()
            assertEquals("false", sent.getValue("p_repeats").jsonPrimitive.content)
            assertEquals("3", sent.getValue("p_version").jsonPrimitive.content)
            assertFalse("p_recurring" in sent)
        } finally {
            client.close()
        }
    }
}
