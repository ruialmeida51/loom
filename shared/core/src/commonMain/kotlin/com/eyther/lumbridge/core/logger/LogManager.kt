package com.eyther.lumbridge.core.logger

/**
 * Sends every log line to each of [loggers]. Without any it stays silent, which is what tests want.
 *
 * Lines name the action and ids only. Never log what someone typed, names, emails or amounts.
 */
class LogManager(private val loggers: Set<Logger> = emptySet()) {

    fun debug(tag: String, message: String) {
        loggers.forEach { logger -> logger.debug(tag = tag, message = message) }
    }

    fun error(tag: String, message: String, throwable: Throwable? = null) {
        loggers.forEach { logger ->
            logger.error(tag = tag, message = message, throwable = throwable)
        }
    }
}
