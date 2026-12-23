package com.eyther.lumbridge.features.dinner.data.network

import androidx.compose.runtime.getValue
import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.features.dinner.data.network.datasource.CommonDinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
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
import kotlin.test.assertNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class DinnerDataSourceTest {
    @Test
    fun mealsAndDaysArriveTogether() = runTest {
        val book = answering(
            answers = mapOf(
                "dinner_meals" to """
                    [{"id": "own", "starter_key": "caril_grao", "name": "Our curry",
                      "minutes": 30, "serves": 4,
                      "ingredients": [{"name": "Chickpeas", "amount": "2 tins"}],
                      "notes": "", "loved_by": ["alex"], "version": 3,
                      "created_at": "2026-12-01T10:00:00+00:00"}]
                """,
                "dinner_days" to """
                    [{"day": "2026-12-23", "kind": "meal", "meal_id": "own",
                      "starter_key": "caril_grao", "title": "Our curry", "cook_id": "you"},
                     {"day": "2026-12-24", "kind": "away", "meal_id": null,
                      "starter_key": null, "title": "Porto", "cook_id": null}]
                """,
            ),
        ) { source -> source.stream().first() }
            .getOrNull()

        val tonight = book?.day(date = LocalDate(2026, 12, 23))
        assertNotNull(tonight)
        assertEquals("2 tins", book.mealOn(day = tonight)?.ingredients?.single()?.amount)
        assertEquals(DinnerKindDomain.AWAY, book.day(date = LocalDate(2026, 12, 24))?.kind)
    }

    private suspend fun <T> answering(
        answers: Map<String, String>,
        status: HttpStatusCode = HttpStatusCode.OK,
        action: suspend (source: CommonDinnerDataSource) -> AppResult<T>,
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
            action(CommonDinnerDataSource(access = SupabaseAccess(client = client), context = context))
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
