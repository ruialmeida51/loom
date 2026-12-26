package com.eyther.lumbridge.features.tasks.domain

import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

/** The rows the database test checks the server with, so both always give the same date. */
class NextDueCasesTest {
    private val quoted = Regex("'((?:[^']|'')*)'|null|\\d+")

    @Test
    fun theAppMovesAChoreToTheSameDateAsTheServer() {
        val rows = File("../../../supabase/tests/task_catch_up.sql")
            .readLines()
            .filter { it.startsWith("    ('") && it.contains("Z', '") }
        assertTrue(rows.size > 20, "Only ${rows.size} cases were found")
        rows.forEach { row -> check(columns = quoted.findAll(row).map { it.value }.toList()) }
    }

    private fun check(columns: List<String>) {
        val (name, due, zone, recurrence, months) = columns.map { it.removeSurrounding("'") }
        val (day, today, expected) = columns.drop(5).map { it.removeSurrounding("'") }
        val task = TaskDomain(
            id = "case",
            title = name,
            dueAt = Instant.parse(due),
            recurrence = when (months) {
                "1" -> TaskRecurrenceDomain.MONTHLY
                "12" -> TaskRecurrenceDomain.YEARLY
                else -> TaskRecurrenceDomain.valueOf(recurrence.uppercase())
            },
            completed = false,
            repeatDay = day.toIntOrNull(),
        )
        assertEquals(
            Instant.parse(expected),
            task.nextDue(zone = zone, today = LocalDate.parse(today)),
            name,
        )
    }
}
