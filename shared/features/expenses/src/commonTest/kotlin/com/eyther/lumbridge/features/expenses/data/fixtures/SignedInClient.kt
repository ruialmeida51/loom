package com.eyther.lumbridge.features.expenses.data.fixtures

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.SupabaseClientBuilder
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemoryCodeVerifierCache
import io.github.jan.supabase.auth.MemorySessionManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler

/** Reads wait for a signed-in person, so a test of one needs somebody. */
@OptIn(SupabaseInternal::class)
suspend fun signedInClient(
    install: SupabaseClientBuilder.() -> Unit = {},
    handler: MockRequestHandler,
): SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://loom.test",
        supabaseKey = "test-key",
    ) {
        install(Auth) {
            autoLoadFromStorage = false
            autoSaveToStorage = false
            sessionManager = MemorySessionManager()
            codeVerifierCache = MemoryCodeVerifierCache()
        }
        install(Postgrest)
        install()
        httpEngine = MockEngine(handler)
    }
    client.auth.awaitInitialization()
    client.auth.setSessionStatus(signedIn())
    return client
}

private fun signedIn(): SessionStatus.Authenticated =
    SessionStatus.Authenticated(
        UserSession(
            accessToken = "test-token",
            refreshToken = "test-refresh-token",
            expiresIn = 3600,
            tokenType = "Bearer",
        ),
    )
