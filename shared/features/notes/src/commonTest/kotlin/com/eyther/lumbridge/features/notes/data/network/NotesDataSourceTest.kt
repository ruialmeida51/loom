package com.eyther.lumbridge.features.notes.data.network

import androidx.compose.runtime.getValue
import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.notes.data.network.datasource.CommonHouseActivityDataSource
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityKindDomain
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest

class NotesDataSourceTest {
    @Test
    fun activityKeepsItsMoneyAndSkipsKindsFromANewerServer() = runTest {
        val news = answering(
            answers = mapOf(
                "household_activity" to """
                    [
                      {"kind": "expense", "actor_id": "sam", "target_id": null,
                       "subject": "Dinner", "amount_minor": 5400, "currency": "EUR", "count": 1,
                       "happened_at": "2026-12-23T18:42:00.5+00:00"},
                      {"kind": "teleport", "actor_id": "sam", "target_id": null,
                       "subject": "", "amount_minor": null, "currency": null, "count": 1,
                       "happened_at": "2026-12-23T18:00:00+00:00"},
                      {"kind": "shopping", "actor_id": "alex", "target_id": null,
                       "subject": "Olive oil", "amount_minor": null, "currency": null, "count": 3,
                       "happened_at": "2026-12-22T18:00:00+00:00"}
                    ]
                """,
            ),
        ) { source -> source.stream().first() }
            .getOrNull()

        assertEquals(
            listOf(HouseActivityKindDomain.EXPENSE, HouseActivityKindDomain.SHOPPING),
            news?.map { it.kind },
        )
        assertEquals(54_00, news?.first()?.amount?.minorUnits)
        assertEquals(3, news?.last()?.count)
    }

    private suspend fun <T> answering(
        answers: Map<String, String>,
        status: HttpStatusCode = HttpStatusCode.OK,
        action: suspend (source: CommonHouseActivityDataSource) -> AppResult<T>,
    ): AppResult<T> {
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Auth) {
                    autoLoadFromStorage = false
                    autoSaveToStorage = false
                    alwaysAutoRefresh = false
                }
                install(Postgrest)
                httpEngine = MockEngine { request ->
                    respond(
                        content = answers.getValue(request.url.encodedPath.substringAfterLast('/')),
                        status = status,
                        headers = headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                }
            }
        return try {
            client.auth.importSession(
                UserSession(
                    accessToken = "token",
                    refreshToken = "refresh",
                    expiresIn = 3600,
                    tokenType = "bearer",
                    user = null,
                ),
            )
            action(CommonHouseActivityDataSource(access = SupabaseAccess(client = client), context = context))
        } finally {
            client.close()
        }
    }

    private val context = HouseholdContextDomain(
        id = "home",
        userId = "you",
        name = "Home",
        currency = "EUR",
        timeZone = "Europe/Lisbon",
    )
}
