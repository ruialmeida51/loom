package com.eyther.lumbridge.features.account.data.network

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.account.data.fixtures.signedIn
import com.eyther.lumbridge.features.account.data.fixtures.signedInClient
import com.eyther.lumbridge.features.account.data.network.datasource.CommonPaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.RefreshFailureCause
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

@OptIn(ExperimentalCoroutinesApi::class, SupabaseInternal::class)
class PaymentHandlesDataSourceTest {
    private val iban =
        PaymentOptionDomain(
            id = "a",
            kind = PaymentOptionKindDomain.IBAN,
            value = "PT50000201231234567890154",
            name = "Joint account",
        )
    private val wire =
        """{"id":"a","kind":"iban","value":"PT50000201231234567890154","name":"Joint account"}"""

    @Test
    fun theListIsReadBesideWhatTheAppDoesNotKnow() = runTest {
        val client =
            signedInClient {
                respond(
                    content = """[{"user_id":"you","something_new":"later","options":[
                        {"id":"b","kind":"from_a_newer_app","value":"x"},$wire]}]""",
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        try {
            val source = CommonPaymentHandlesDataSource(
                access = SupabaseAccess(client = client),
                userId = "you",
            )
            val result = source.get(userIds = listOf("you"))
            assertEquals(
                listOf(PaymentHandlesDomain(userId = "you", options = listOf(iban))),
                assertIs<AppResult.Success<List<PaymentHandlesDomain>>>(result).value,
            )
        } finally {
            client.close()
        }
    }

    @Test
    fun comingBackToTheAppWaitsForTheSessionBeforeAsking() = runTest {
        var asked = 0
        val client = signedInClient {
            asked++
            respond(
                content = """[{"user_id":"alex","options":[$wire]}]""",
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        try {
            client.auth.setSessionStatus(
                SessionStatus.RefreshFailure(
                    RefreshFailureCause.NetworkError(IOException("offline")),
                ),
            )
            val source = CommonPaymentHandlesDataSource(
                access = SupabaseAccess(client = client),
                userId = "you",
            )
            val result = async { source.get(userIds = listOf("alex")) }
            runCurrent()
            assertEquals(0, asked)

            client.auth.setSessionStatus(signedIn())
            assertEquals(
                listOf(PaymentHandlesDomain(userId = "alex", options = listOf(iban))),
                assertIs<AppResult.Success<List<PaymentHandlesDomain>>>(result.await()).value,
            )
        } finally {
            client.close()
        }
    }

    @Test
    fun savingWritesTheWholeListInItsOrder() = runTest {
        var saved: Map<String, JsonElement> = emptyMap()
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine { request ->
                    assertEquals(HttpMethod.Post, request.method)
                    assertEquals("/rest/v1/payment_handles", request.url.encodedPath)
                    saved = Json.parseToJsonElement((request.body as TextContent).text)
                        .jsonArray
                        .single()
                        .jsonObject
                    respond(
                        content = "",
                        headers = headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                }
            }
        try {
            val source = CommonPaymentHandlesDataSource(
                access = SupabaseAccess(client = client),
                userId = "you",
            )
            assertIs<AppResult.Success<PaymentHandlesDomain>>(
                source.save(handles = PaymentHandlesDomain(userId = "you", options = listOf(iban))),
            )
            assertEquals(setOf("user_id", "options"), saved.keys)
            assertEquals(Json.parseToJsonElement("[$wire]"), saved["options"])

            val cash = PaymentOptionDomain(
                id = "b",
                kind = PaymentOptionKindDomain.OTHER,
                value = "Cash",
            )
            source.save(handles = PaymentHandlesDomain(userId = "you", options = listOf(cash, iban)))
            assertEquals(
                Json.parseToJsonElement(
                    """[{"id":"b","kind":"other","value":"Cash","name":null},$wire]""",
                ),
                saved["options"],
            )
        } finally {
            client.close()
        }
    }
}
