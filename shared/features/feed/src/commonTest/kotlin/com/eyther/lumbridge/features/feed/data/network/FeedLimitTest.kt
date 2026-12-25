package com.eyther.lumbridge.features.feed.data.network

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.feed.data.network.datasource.CommonFeedDataSource
import com.eyther.lumbridge.features.feed.domain.errors.FeedError
import com.eyther.lumbridge.features.feed.generated.resources.Res
import com.eyther.lumbridge.features.feed.generated.resources.feed_too_many
import com.eyther.lumbridge.features.feed.presentation.mapper.toFeedTextResource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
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
import kotlinx.coroutines.test.runTest

class FeedLimitTest {

    @Test
    fun followingOneFeedTooManySaysSo() = runTest {
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine {
                    respond(
                        content = """{"code":"P0001","message":"feed.too_many"}""",
                        status = HttpStatusCode.BadRequest,
                        headers = headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                }
            }
        try {
            val source = CommonFeedDataSource(
                access = SupabaseAccess(client),
                context = HouseholdContextDomain(
                    id = "home",
                    userId = "you",
                    name = "Home",
                    currency = "EUR",
                    timeZone = "UTC",
                ),
            )
            val result = source.followFeed(url = "https://hnrss.org/best")
            val error = assertIs<FeedError.TooManyFeeds>(assertIs<AppResult.Failure>(result).error)
            assertEquals(TextResource.Resource(Res.string.feed_too_many), error.toFeedTextResource())
        } finally {
            client.close()
        }
    }
}
