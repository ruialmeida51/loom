package com.eyther.lumbridge.core.logger

/** The desktop app is a developer tool; run it with `-Dloom.debug=true` to see every line. */
internal actual fun isDebugBuild(): Boolean = System.getProperty("loom.debug") == "true"

internal actual fun writeToConsole(tag: String, message: String) {
    println("$tag: $message")
}
