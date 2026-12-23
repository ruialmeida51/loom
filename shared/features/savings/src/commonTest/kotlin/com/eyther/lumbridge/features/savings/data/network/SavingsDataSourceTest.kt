package com.eyther.lumbridge.features.savings.data.network

import androidx.compose.runtime.getValue
import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.savings.data.network.datasource.CommonSavingsDataSource
import com.eyther.lumbridge.features.savings.domain.errors.SavingsError
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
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
import kotlin.test.assertIs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class SavingsDataSourceTest {
    @Test
    fun goalsArriveWithTheirOwnMoneyNewestFirst() = runTest {
        val goals = answering(answers = ROWS) { source -> source.stream().first() }.getOrNull()

        val goal = goals?.single()
        assertEquals(150_00, goal?.savedMinor)
        assertEquals(listOf("late", "early"), goal?.entries?.map { it.id })
        assertEquals(LocalDate(2027, 10, 1), goal?.targetMonth)
        assertEquals(20_00, goal?.schedules?.single()?.amountMinor)
    }

    @Test
    fun takingOutMoreThanThereIsGetsItsOwnMessage() = runTest {
        val result = answering(
            answers = mapOf(
                "delete_savings_entry" to """{"code": "P0001", "message": "savings.not_enough"}""",
            ),
            status = HttpStatusCode.BadRequest,
        ) { source ->
            source.deleteEntry(
                entry = SavingsEntryDomain(
                    id = "early",
                    goalId = "japan",
                    memberId = "you",
                    amountMinor = 100_00,
                    note = "",
                    happenedOn = LocalDate(2026, 12, 1),
                ),
            )
        }

        assertIs<SavingsError.NotEnough>(result.errorOrNull())
    }

    private companion object {
        val ROWS = mapOf(
            "savings_goals" to """
                [{"id": "japan", "name": "Japan", "icon": "trip", "target_minor": 400000,
                  "target_month": "2027-10-01", "remind_monthly": true, "version": 1,
                  "created_at": "2026-12-01T10:00:00+00:00"}]
            """,
            "savings_entries" to """
                [{"id": "early", "goal_id": "japan", "member_id": "you", "amount_minor": 10000,
                  "note": "", "happened_on": "2026-12-01",
                  "created_at": "2026-12-01T10:00:00+00:00"},
                 {"id": "late", "goal_id": "japan", "member_id": "alex", "amount_minor": 5000,
                  "note": "", "happened_on": "2026-12-20",
                  "created_at": "2026-12-20T10:00:00+00:00"}]
            """,
            "savings_schedules" to """
                [{"goal_id": "japan", "member_id": "you", "amount_minor": 2000,
                  "next_on": "2027-01-01"}]
            """,
        )
    }

    private suspend fun <T> answering(
        answers: Map<String, String>,
        status: HttpStatusCode = HttpStatusCode.OK,
        action: suspend (source: CommonSavingsDataSource) -> AppResult<T>,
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
            action(CommonSavingsDataSource(access = SupabaseAccess(client = client), context = context))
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
