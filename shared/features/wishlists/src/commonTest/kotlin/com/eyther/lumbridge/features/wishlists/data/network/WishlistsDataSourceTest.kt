package com.eyther.lumbridge.features.wishlists.data.network

import androidx.compose.runtime.getValue
import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.wishlists.data.network.datasource.CommonWishlistsDataSource
import com.eyther.lumbridge.features.wishlists.domain.errors.WishlistsError
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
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
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class WishlistsDataSourceTest {
    @Test
    fun anOwnersOwnWishSaysNothingAboutWhoTookIt() = runTest {
        val lists = answering(answers = mapOf("household_wishlists" to LISTS)) { source ->
            source.stream().first()
        }
            .getOrNull()

        val mine = lists?.wish(id = "mine")
        assertNotNull(mine)
        assertNull(mine.claims)
        assertFalse(mine.taken)
        // Written late on the 22nd in UTC, which is still the 22nd in Lisbon.
        assertEquals(LocalDate(2026, 12, 22), mine.createdOn)
    }

    @Test
    fun someoneElsesWishTellsWhoPaysWhat() = runTest {
        val lists = answering(answers = mapOf("household_wishlists" to LISTS)) { source ->
            source.stream().first()
        }
            .getOrNull()

        val boots = lists?.wish(id = "boots")
        assertEquals(90_00, boots?.promisedMinor)
        assertEquals("sam", boots?.claims?.single { it.buyer }?.userId)
        assertEquals(BirthdayDomain(month = 1, day = 15), lists?.profile(userId = "alex")?.birthday)
        assertEquals(BirthdayReminderDomain.OFF, lists?.profile(userId = "you")?.reminder)
        assertEquals(setOf("sam"), lists?.profile(userId = "you")?.hiddenFrom)
    }

    @Test
    fun aWishTakenBySomebodyElseFirstIsReportedAsSuch() = runTest {
        val result = answering(
            answers = mapOf(
                "claim_wish" to """{"code": "P0001", "message": "wishlists.taken"}""",
            ),
            status = HttpStatusCode.BadRequest,
        ) { source -> source.claim(wishId = "boots", amountMinor = null) }

        assertIs<WishlistsError.Taken>(result.errorOrNull())
    }

    private companion object {
        const val LISTS = """
            {
              "profiles": [
                {"user_id": "you", "birthday_month": null, "birthday_day": null,
                 "visible": true, "reminder": "off", "hidden_from": ["sam"]},
                {"user_id": "alex", "birthday_month": 1, "birthday_day": 15,
                 "visible": true, "reminder": null, "hidden_from": null}
              ],
              "wishes": [
                {"id": "mine", "owner_id": "you", "title": "Pan", "detail": "", "link": "",
                 "price_minor": null, "created_at": "2026-12-22T23:30:00.123456+00:00",
                 "received": false, "version": 1, "removed": false, "revealed": false,
                 "can_reveal": null, "claims": null},
                {"id": "boots", "owner_id": "alex", "title": "Boots", "detail": "", "link": "",
                 "price_minor": 13000, "created_at": "2026-12-01T10:00:00+00:00",
                 "received": false, "version": 1, "removed": false, "revealed": false,
                 "can_reveal": false, "claims": [
                   {"user_id": "you", "amount_minor": 5000, "buyer": false, "paid_back": false},
                   {"user_id": "sam", "amount_minor": 4000, "buyer": true, "paid_back": false}
                 ]}
              ],
              "ideas": []
            }
        """
    }

    private suspend fun <T> answering(
        answers: Map<String, String>,
        status: HttpStatusCode = HttpStatusCode.OK,
        action: suspend (source: CommonWishlistsDataSource) -> AppResult<T>,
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
            action(CommonWishlistsDataSource(access = SupabaseAccess(client = client), context = context))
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
