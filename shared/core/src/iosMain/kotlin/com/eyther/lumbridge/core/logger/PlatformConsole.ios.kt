package com.eyther.lumbridge.core.logger

import kotlin.experimental.ExperimentalNativeApi
import platform.Foundation.NSLog

@OptIn(ExperimentalNativeApi::class)
internal actual fun isDebugBuild(): Boolean = Platform.isDebugBinary

internal actual fun writeToConsole(tag: String, message: String) {
    // NSLog reads its first argument as a format, so a percent sign has to be escaped.
    NSLog("$tag: $message".replace(oldValue = "%", newValue = "%%"))
}
