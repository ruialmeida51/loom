package com.eyther.lumbridge.features.admin.data.network

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.features.admin.data.network.datasource.CommonAdminDataSource
import com.eyther.lumbridge.features.admin.domain.errors.AdminError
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
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class AdminDataSourceTest {

    @Test
    fun readsTheHealthReportTheServerSends() = runTest {
        val health = answering(
            path = "/rest/v1/rpc/admin_health",
            content = """
                {
                  "checked_at": "2026-12-23T10:00:00.123456+00:00",
                  "household_job": {
                    "finished_at": "2026-12-23T09:59:00+00:00",
                    "succeeded": true
                  },
                  "feed_job": null,
                  "notifications": {"sent": 7, "failed": 1, "late": 2},
                  "refused_devices": 3,
                  "refusing_services": 0,
                  "feeds": {"total": 5, "failing": 0},
                  "late_photo_deletions": 0,
                  "database_bytes": 1000,
                  "storage_bytes": 2000
                }
            """,
        ) { source -> source.getHealth() }.getOrNull()

        assertEquals(7L, health?.sentNotifications)
        assertEquals(true, health?.householdJobHealthy)
        assertNull(health?.feedJob)
        // The feed job never ran, and notifications are both late and failing.
        assertEquals(2, health?.attentionCount)
    }

    @Test
    fun readsTheTotalsTheServerSends() = runTest {
        val statistics = answering(
            path = "/rest/v1/rpc/admin_statistics",
            content = """
                {
                  "people": 4, "new_people": 1, "active_people": 3,
                  "households": 2, "new_households": 0, "household_members": 4,
                  "weekly_households": [1, 1, 2],
                  "households_using": {"shopping": 2, "money": 1, "tasks": 0}
                }
            """,
        ) { source -> source.getStatistics() }.getOrNull()

        assertEquals(listOf(1L, 1L, 2L), statistics?.weeklyHouseholds)
        assertEquals(2L, statistics?.householdsUsing?.shopping)
    }

    @Test
    fun someoneWhoIsNotAnAdministratorIsToldSo() = runTest {
        val result = answering(
            path = "/rest/v1/rpc/admin_statistics",
            content = """{"code": "P0001", "message": "admin.access_denied"}""",
            status = HttpStatusCode.BadRequest,
        ) { source -> source.getStatistics() }

        assertIs<AdminError.AccessDenied>(result.errorOrNull())
    }

    private suspend fun <T> answering(
        path: String,
        content: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        action: suspend (source: CommonAdminDataSource) -> AppResult<T>,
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
                    assertTrue(request.url.encodedPath.endsWith(path))
                    respond(
                        content = content,
                        status = status,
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
            action(CommonAdminDataSource(access = SupabaseAccess(client = client)))
        } finally {
            client.close()
        }
    }
}
