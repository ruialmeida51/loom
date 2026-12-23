package com.eyther.lumbridge.core.logger

/** Whether a developer is running this, rather than someone who installed Loom. */
internal expect fun isDebugBuild(): Boolean

internal expect fun writeToConsole(tag: String, message: String)
