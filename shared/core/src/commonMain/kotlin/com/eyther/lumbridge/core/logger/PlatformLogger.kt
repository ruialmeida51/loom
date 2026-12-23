package com.eyther.lumbridge.core.logger

/**
 * Writes to the platform's console. A build people install only says which errors happened: server
 * messages can quote requests, and with them personal data, so details need [detailed].
 */
class PlatformLogger(
    private val detailed: Boolean = isDebugBuild(),
    private val write: (tag: String, message: String) -> Unit = ::writeToConsole,
) : Logger {

    override fun debug(tag: String, message: String) {
        if (detailed) write(tag, message)
    }

    override fun error(tag: String, message: String, throwable: Throwable?) {
        val details = when {
            throwable == null -> ""
            detailed -> "\n${throwable.stackTraceToString()}"
            else -> " (${throwable.typeNames()})"
        }
        write(tag, message + details)
    }

    private fun Throwable.typeNames(): String =
        generateSequence(this) { error -> error.cause }
            .take(MAX_CAUSES)
            .joinToString(separator = ", caused by ") { error -> error::class.simpleName.orEmpty() }

    private companion object {
        const val MAX_CAUSES = 5
    }
}
