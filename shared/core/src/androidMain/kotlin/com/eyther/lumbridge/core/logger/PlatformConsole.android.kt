package com.eyther.lumbridge.core.logger

import android.content.pm.ApplicationInfo
import android.util.Log
import com.eyther.lumbridge.core.data.local.PlatformStorage

internal actual fun isDebugBuild(): Boolean =
    PlatformStorage.applicationContext.applicationInfo.flags and
        ApplicationInfo.FLAG_DEBUGGABLE != 0

internal actual fun writeToConsole(tag: String, message: String) {
    Log.i(tag, message)
}
