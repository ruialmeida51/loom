package com.eyther.lumbridge.core.logger

/** Somewhere a log line can go, such as the platform's own console. */
interface Logger {
    fun debug(tag: String, message: String)

    fun error(tag: String, message: String, throwable: Throwable? = null)
}
