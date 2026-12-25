package com.eyther.lumbridge.features.expenses.data.network

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.data.network.datasource.CommonExpenseAccountDataSource
import com.eyther.lumbridge.features.expenses.data.network.mapper.toRequest
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountIconDomain
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class ExpenseAccountSaveTest {
    private val account = ExpenseAccountDomain(
        id = "trip",
        name = "Porto",
        currency = "EUR",
        memberIds = setOf("you"),
        icon = ExpenseAccountIconDomain.FOOD,
        version = 3,
    )

    @Test
    fun theNameAndTheIconTravelInOneRequest() {
        val changed = account.toRequest(
            householdId = "home",
            newIcon = ExpenseAccountIconDomain.GIFT,
        )
        assertEquals("Porto", changed.name)
        assertEquals("gift", changed.newIcon)
        assertNull(account.toRequest(householdId = "home", newIcon = null).newIcon)
    }

    @Test
    fun savingAnAccountCallsTheFunctionThatTakesBoth() = runTest {
        val written = mutableListOf<String>()
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine { request ->
                    if (request.url.encodedPath == "/rest/v1/expense_accounts_with_members") {
                        respond(
                            content = """
                                [{"id":"trip","name":"Porto","currency":"EUR","member_ids":["you"],
                                "is_default":false,"archived":false,"version":4,"created_by":"you",
                                "icon":"gift"}]
                            """
                                .trimIndent(),
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json"),
                        )
                    } else {
                        written += request.url.encodedPath
                        val body =
                            Json.parseToJsonElement(request.body.toByteArray().decodeToString())
                                .jsonObject
                        assertEquals("trip", body.getValue("p_id").jsonPrimitive.content)
                        assertEquals("gift", body.getValue("p_icon").jsonPrimitive.content)
                        respond(content = "\"trip\"", status = HttpStatusCode.OK)
                    }
                }
            }
        try {
            val context = HouseholdContextDomain(
                id = "home",
                userId = "you",
                name = "Home",
                currency = "EUR",
                timeZone = "UTC",
            )
            val saved =
                CommonExpenseAccountDataSource(access = SupabaseAccess(client), context = context)
                    .saveAccount(account = account, newIcon = ExpenseAccountIconDomain.GIFT)
            assertEquals(4, assertIs<AppResult.Success<ExpenseAccountDomain>>(saved).value.version)
            assertEquals(listOf("/rest/v1/rpc/save_expense_account_with_icon"), written)
        } finally {
            client.close()
        }
    }
}
