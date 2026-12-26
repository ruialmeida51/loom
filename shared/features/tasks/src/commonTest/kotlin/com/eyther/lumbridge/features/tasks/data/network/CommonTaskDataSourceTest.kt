package com.eyther.lumbridge.features.tasks.data.network

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.tasks.data.network.datasource.CommonTaskDataSource
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class CommonTaskDataSourceTest {
    private val context =
        HouseholdContextDomain(
            id = "home",
            userId = "you",
            name = "Home",
            currency = "EUR",
            timeZone = "Europe/Lisbon",
        )
    private val task =
        TaskDomain(
            id = "shelf",
            title = "Fix shelf",
            dueAt = null,
            recurrence = TaskRecurrenceDomain.NONE,
            completed = false,
        )

    @Test
    fun undatedInsertExplicitlyOptsOutOfNotificationsAndKeepsHouseholdScope() = runTest {
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine { request ->
                    assertEquals(HttpMethod.Post, request.method)
                    assertEquals("/rest/v1/tasks", request.url.encodedPath)
                    val body =
                        Json.parseToJsonElement(request.body.toByteArray().decodeToString())
                            .jsonArray
                            .single()
                            .jsonObject
                    assertEquals("home", body.getValue("household_id").jsonPrimitive.content)
                    assertEquals("you", body.getValue("created_by").jsonPrimitive.content)
                    assertFalse(body.getValue("notification_enabled").jsonPrimitive.boolean)
                    assertTrue(body["due_at"] == null || body["due_at"] == JsonNull)
                    respond(content = "", status = HttpStatusCode.Created)
                }
            }
        try {
            assertIs<AppResult.Success<Unit>>(
                CommonTaskDataSource(access = SupabaseAccess(client), context = context)
                    .addTask(task),
            )
        } finally {
            client.close()
        }
    }

    @Test
    fun aChoreThatDidArriveIsCorrectedInsteadOfAddedAgain() = runTest {
        val requests = mutableListOf<HttpMethod>()
        val answers = mutableListOf("reminders_pkey", "tasks_other_key")
        val stored = row(title = "Fix shelf")
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine { request ->
                    requests += request.method
                    if (request.method == HttpMethod.Post)
                        respond(
                            content = """
                                {"code":"23505","details":"","hint":"","message":
                                "duplicate key value violates unique constraint
                                \"${answers.removeFirst()}\""}
                            """
                                .trimIndent()
                                .replace("\n", " "),
                            status = HttpStatusCode.Conflict,
                            headers = headersOf(HttpHeaders.ContentType, "application/json"),
                        )
                    else if (request.method == HttpMethod.Get)
                        respondRows(stored)
                    else {
                        val body = Json
                            .parseToJsonElement(request.body.toByteArray().decodeToString())
                            .jsonObject
                        assertEquals("Fix the shelf", body.getValue("title").jsonPrimitive.content)
                        assertFalse("completed" in body)
                        assertEquals("eq.shelf", request.url.parameters["id"])
                        respondRows(row(title = "Fix the shelf"))
                    }
                }
            }
        try {
            val source = CommonTaskDataSource(access = SupabaseAccess(client), context = context)
            assertIs<AppResult.Success<Unit>>(source.addTask(task))
            assertEquals(listOf(HttpMethod.Post, HttpMethod.Get), requests)
            assertIs<AppResult.Failure>(source.addTask(task))
            assertEquals(3, requests.size)
        } finally {
            client.close()
        }
    }

    @Test
    fun aCorrectionAfterALostAnswerIsSavedOverTheFirstTry() = runTest {
        var stored: String? = null
        val patches = mutableListOf<String>()
        withServer(
            respond = { request ->
                when (request.method) {
                    HttpMethod.Post -> {
                        if (stored == null) {
                            stored = row(title = "Fix shelf")
                            throw IOException("The answer was lost")
                        }
                        respond(
                            content = """{"code":"23505","message":"key \"reminders_pkey\""}""",
                            status = HttpStatusCode.Conflict,
                            headers = headersOf(HttpHeaders.ContentType, "application/json"),
                        )
                    }
                    HttpMethod.Get -> respondRows(stored)
                    else -> {
                        patches += request.body.toByteArray().decodeToString()
                        respondRows(stored)
                    }
                }
            },
        ) { source ->
            assertIs<AppResult.Failure>(source.addTask(task))
            assertIs<AppResult.Success<Unit>>(source.addTask(task.copy(title = "Fix the shelf")))
            assertTrue(patches.single().contains("Fix the shelf"))
        }
    }

    @Test
    fun savingOverSomebodyElsesCompletionIsRefusedBeforeWriting() = runTest {
        val requests = mutableListOf<HttpMethod>()
        withServer(
            respond = { request ->
                requests += request.method
                respondRows(row(title = "Fix shelf", completed = true))
            },
        ) { source ->
            val result = source.updateTask(task.copy(title = "Fix the shelf"), previous = task)
            assertIs<TaskError.Changed>(assertIs<AppResult.Failure>(result).error)
            assertEquals(listOf(HttpMethod.Get), requests)
        }
    }

    @Test
    fun aCompletionBetweenReadingAndSavingIsNotUndone() = runTest {
        withServer(
            respond = { request ->
                if (request.method == HttpMethod.Get) {
                    respondRows(row(title = "Fix shelf"))
                } else {
                    assertEquals("is.false", request.url.parameters["completed"])
                    assertEquals("is.null", request.url.parameters["due_at"])
                    assertEquals("is.null", request.url.parameters["assignee_id"])
                    respondRows(null)
                }
            },
        ) { source ->
            val result = source.updateTask(task.copy(title = "Fix the shelf"), previous = task)
            assertIs<TaskError.Changed>(assertIs<AppResult.Failure>(result).error)
        }
    }

    @Test
    fun savingADeletedChoreSaysSo() = runTest {
        withServer(respond = { respondRows(null) }) { source ->
            val result = source.updateTask(task.copy(title = "Fix the shelf"), previous = task)
            assertIs<TaskError.Changed>(assertIs<AppResult.Failure>(result).error)
        }
    }

    @Test
    fun savingAgainAfterALostAnswerSucceeds() = runTest {
        withServer(respond = { respondRows(row(title = "Fix the shelf")) }) { source ->
            assertIs<AppResult.Success<Unit>>(
                source.updateTask(task.copy(title = "Fix the shelf"), previous = task),
            )
        }
    }

    @Test
    fun aSecondCorrectionAfterALostAnswerIsNotSomebodyElsesChange() = runTest {
        var stored = row(title = "Fix shelf")
        val patches = mutableListOf<String>()
        withServer(
            respond = { request ->
                if (request.method == HttpMethod.Get) {
                    respondRows(stored)
                } else {
                    patches += request.body.toByteArray().decodeToString()
                    if (patches.size == 1) {
                        stored = row(title = "Fix the shelf")
                        throw IOException("The answer was lost")
                    }
                    respondRows(stored)
                }
            },
        ) { source ->
            val first = source.updateTask(task.copy(title = "Fix the shelf"), previous = task)
            assertIs<AppResult.Failure>(first)
            assertIs<AppResult.Success<Unit>>(
                source.updateTask(task.copy(title = "Fix both shelves"), previous = task),
            )
            assertTrue(patches.last().contains("Fix both shelves"))

            // Answered, so what was sent before no longer counts as ours.
            val later = source.updateTask(
                task.copy(title = "Paint it"),
                previous = task.copy(title = "Fix both shelves"),
            )
            assertIs<TaskError.Changed>(assertIs<AppResult.Failure>(later).error)
        }
    }

    private suspend fun withServer(
        respond: suspend MockRequestHandleScope.(request: HttpRequestData) -> HttpResponseData,
        test: suspend (source: CommonTaskDataSource) -> Unit,
    ) {
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine { request -> respond(request) }
            }
        try {
            test(CommonTaskDataSource(access = SupabaseAccess(client), context = context))
        } finally {
            client.close()
        }
    }

    private fun MockRequestHandleScope.respondRows(row: String?): HttpResponseData =
        respond(
            content = if (row == null) "[]" else "[$row]",
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )

    private fun row(title: String, completed: Boolean = false): String =
        """
            {"id":"shelf","household_id":"home","title":"$title","due_at":null,
            "recurrence":"none","completed":$completed,"created_by":"you",
            "notification_enabled":false}
        """
            .trimIndent()

    @Test
    fun aMonthlyChoreIsStillWeeklyToOlderApps() = runTest {
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine { request ->
                    val body =
                        Json.parseToJsonElement(request.body.toByteArray().decodeToString())
                            .jsonArray
                            .single()
                            .jsonObject
                    assertEquals("weekly", body.getValue("recurrence").jsonPrimitive.content)
                    assertEquals("1", body.getValue("repeat_months").jsonPrimitive.content)
                    assertEquals("31", body.getValue("repeat_day").jsonPrimitive.content)
                    respond(content = "", status = HttpStatusCode.Created)
                }
            }
        try {
            assertIs<AppResult.Success<Unit>>(
                CommonTaskDataSource(access = SupabaseAccess(client), context = context)
                    .addTask(
                        task.copy(recurrence = TaskRecurrenceDomain.MONTHLY, repeatDay = 31),
                    ),
            )
        } finally {
            client.close()
        }
    }

    @Test
    fun undatedCompletionUsesTheCanonicalRpcWithoutInventingAnExpectedDate() = runTest {
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine { request ->
                    assertEquals("/rest/v1/rpc/set_task_completed", request.url.encodedPath)
                    val body =
                        Json.parseToJsonElement(request.body.toByteArray().decodeToString())
                            .jsonObject
                    assertEquals("shelf", body.getValue("p_task_id").jsonPrimitive.content)
                    assertTrue(body.getValue("p_completed").jsonPrimitive.boolean)
                    assertTrue(
                        body["p_expected_due_at"] == null || body["p_expected_due_at"] == JsonNull,
                    )
                    respond(content = "true", status = HttpStatusCode.OK)
                }
            }
        try {
            assertIs<AppResult.Success<Unit>>(
                CommonTaskDataSource(access = SupabaseAccess(client), context = context)
                    .completeTask(task),
            )
            assertIs<AppResult.Success<Unit>>(
                CommonTaskDataSource(access = SupabaseAccess(client), context = context)
                    .completeTasks(listOf(task))
                    .getValue(task.id),
            )
        } finally {
            client.close()
        }
    }

    @Test
    fun aTickThatDidNotApplySaysTheChoreChanged() = runTest {
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine { respond(content = "false", status = HttpStatusCode.OK) }
            }
        try {
            val source = CommonTaskDataSource(access = SupabaseAccess(client), context = context)
            assertIs<TaskError.Changed>(
                assertIs<AppResult.Failure>(source.completeTask(task)).error,
            )
            assertIs<TaskError.Changed>(
                assertIs<AppResult.Failure>(
                    source.completeTasks(listOf(task)).getValue(task.id),
                ).error,
            )
        } finally {
            client.close()
        }
    }

    @Test
    fun serverTaskDenialBecomesATypedFeatureError() = runTest {
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine {
                    respond(
                        content = """{"code":"P0001","message":"Task access denied."}""",
                        status = HttpStatusCode.BadRequest,
                        headers = headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                }
            }
        try {
            val result =
                CommonTaskDataSource(access = SupabaseAccess(client), context = context)
                    .completeTask(task)
            assertIs<TaskError.AccessDenied>(assertIs<AppResult.Failure>(result).error)
        } finally {
            client.close()
        }
    }

    @Test
    fun aBatchDeletesEachChoreInThisHouseholdAndReportsTheOneThatFailed() = runTest {
        val deleted = mutableListOf<String?>()
        val client =
            createSupabaseClient(supabaseUrl = "https://loom.test", supabaseKey = "test-key") {
                install(Postgrest)
                httpEngine = MockEngine { request ->
                    assertEquals(HttpMethod.Delete, request.method)
                    assertEquals("eq.home", request.url.parameters["household_id"])
                    val id = request.url.parameters["id"]
                    if (id == "eq.oven")
                        respond(
                            content = """{"code":"P0001","message":"Task access denied."}""",
                            status = HttpStatusCode.BadRequest,
                            headers = headersOf(HttpHeaders.ContentType, "application/json"),
                        )
                    else {
                        deleted += id
                        respond(content = "", status = HttpStatusCode.NoContent)
                    }
                }
            }
        try {
            val results =
                CommonTaskDataSource(access = SupabaseAccess(client), context = context)
                    .removeTasks(listOf("shelf", "oven", "lamp"))
            assertEquals(setOf<String?>("eq.shelf", "eq.lamp"), deleted.toSet())
            assertIs<AppResult.Success<Unit>>(results["shelf"])
            assertIs<AppResult.Success<Unit>>(results["lamp"])
            assertIs<TaskError.AccessDenied>(assertIs<AppResult.Failure>(results["oven"]).error)
        } finally {
            client.close()
        }
    }

    @Test
    fun clearingDeletesOnlyWhatIsStillFinishedForGood() = runTest {
        withServer(
            respond = { request ->
                val id = request.url.parameters["id"]
                assertEquals("eq.home", request.url.parameters["household_id"])
                if (request.method == HttpMethod.Delete) {
                    assertEquals("is.true", request.url.parameters["completed"])
                    assertEquals("eq.none", request.url.parameters["recurrence"])
                    respondRows(if (id == "eq.shelf") row(title = "Fix shelf") else null)
                } else {
                    // The lamp was reopened; the rug was already gone.
                    respondRows(if (id == "eq.lamp") row(title = "Change the bulb") else null)
                }
            },
        ) { source ->
            val results = source.clearTasks(listOf("shelf", "lamp", "rug"))
            assertIs<AppResult.Success<Unit>>(results["shelf"])
            assertIs<AppResult.Success<Unit>>(results["rug"])
            assertIs<TaskError.Changed>(assertIs<AppResult.Failure>(results["lamp"]).error)
        }
    }
}
