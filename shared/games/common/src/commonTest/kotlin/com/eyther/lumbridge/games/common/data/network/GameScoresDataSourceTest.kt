package com.eyther.lumbridge.games.common.data.network

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.games.common.data.network.datasource.CommonGameScoresDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.model.GameScoreDomain
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class GameScoresDataSourceTest {
    private val requests = mutableListOf<Pair<String, String>>()

    @Test
    fun readsTheScoresOfHomeAndSkipsGamesItDoesNotKnow() = runTest {
        val scores = answering(
            """
                [
                  {"user_id": "alex", "game": "cat-runner-levels", "best": 7},
                  {"user_id": "alex", "game": "a-game-of-next-year", "best": 3}
                ]
            """,
        ) { source -> source.stream().first() }

        val expected = GameScoreDomain(game = GameDomain.CAT_RUNNER, userId = "alex", best = 7)
        assertEquals(listOf(expected), scores.getOrNull())
    }

    @Test
    fun sendsABestToTheHome() = runTest {
        val sent = answering("null") { source -> source.send(GameDomain.SOCK_MATCH, best = 12) }

        assertIs<AppResult.Success<Unit>>(sent)
        val (path, body) = requests.single()
        assertEquals(expected = "/rest/v1/rpc/save_game_score", actual = path)
        assertEquals(
            expected = """{"p_household_id":"home","p_game":"sock-match","p_best":12}""",
            actual = body,
        )
    }

    private suspend fun <T> answering(
        content: String,
        action: suspend (source: CommonGameScoresDataSource) -> T,
    ): T {
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Auth) {
                    autoLoadFromStorage = false
                    autoSaveToStorage = false
                    alwaysAutoRefresh = false
                }
                install(Postgrest)
                httpEngine = MockEngine { request ->
                    requests += request.url.encodedPath to
                        request.body.toByteArray().decodeToString()
                    respond(
                        content = content,
                        headers = headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                }
            }
        return try {
            client.auth.awaitInitialization()
            client.auth.importSession(
                UserSession(
                    accessToken = "token",
                    refreshToken = "refresh",
                    expiresIn = 3600,
                    tokenType = "bearer",
                    user = null,
                ),
            )
            action(
                CommonGameScoresDataSource(
                    access = SupabaseAccess(client = client),
                    householdId = "home",
                ),
            )
        } finally {
            client.close()
        }
    }
}
