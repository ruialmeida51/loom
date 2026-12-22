package com.eyther.lumbridge.features.settings.data.local

import androidx.compose.runtime.getValue
import com.eyther.lumbridge.core.data.local.PlatformStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Device-wide theme state shared by the composition root and household preference sources. */
object ThemePreferences {
    private val mutable = MutableStateFlow(storedMode())
    val mode = mutable.asStateFlow()

    fun set(value: String) {
        PlatformStorage.put("theme", value)
        mutable.value = value
    }

    private fun storedMode(): String {
        val stored = PlatformStorage.get("theme")

        return if (stored == "LIGHT" || stored == "DARK") stored else "SYSTEM"
    }
}
