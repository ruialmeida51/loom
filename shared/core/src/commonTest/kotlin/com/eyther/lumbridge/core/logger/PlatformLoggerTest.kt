package com.eyther.lumbridge.core.logger

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PlatformLoggerTest {
    private val lines = mutableListOf<String>()

    @Test
    fun anInstalledBuildNamesTheErrorWithoutItsMessage() {
        val logger = logger(detailed = false)

        logger.debug(tag = "Test", message = "📝 onSave()")
        logger.error(tag = "Test", message = "💥 Could not save.", throwable = privateFailure())

        val line = lines.single()
        assertEquals(
            expected = "💥 Could not save. (IllegalStateException, caused by IllegalArgumentException)",
            actual = line,
        )
        assertFalse(line.contains("member@example.com"))
    }

    @Test
    fun aDeveloperSeesEveryLineAndTheWholeError() {
        val logger = logger(detailed = true)

        logger.debug(tag = "Test", message = "📝 onSave()")
        logger.error(tag = "Test", message = "💥 Could not save.", throwable = privateFailure())

        assertEquals("📝 onSave()", lines.first())
        assertContains(lines.last(), "member@example.com")
    }

    private fun logger(detailed: Boolean) =
        PlatformLogger(detailed = detailed, write = { _, message -> lines += message })

    private fun privateFailure() =
        IllegalStateException("outer", IllegalArgumentException("no row for member@example.com"))
}
