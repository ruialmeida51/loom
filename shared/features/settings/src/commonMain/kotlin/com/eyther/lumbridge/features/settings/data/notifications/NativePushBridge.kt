package com.eyther.lumbridge.features.settings.data.notifications

import com.eyther.lumbridge.core.data.local.PlatformStorage
import com.eyther.lumbridge.features.settings.domain.errors.SettingsError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** iOS AppDelegate and Android's messaging service deliver native tokens here. */
object NativePushBridge {
    private val token = MutableStateFlow(storedToken())
    var onTokenChanged: (() -> Unit)? = null

    fun currentToken(): Pair<String, String>? = token.value

    fun setToken(value: String, platform: String) {
        token.value = value to platform
        PlatformStorage.put("native-push-token", "$platform|$value")
        onTokenChanged?.invoke()
    }

    private fun storedToken(): Pair<String, String>? {
        val parts = PlatformStorage.get("native-push-token")?.split('|', limit = 2)

        return if (parts?.size == 2) parts[1] to parts[0] else null
    }

    suspend fun awaitToken(): Pair<String, String> =
        withTimeoutOrNull(20_000) { token.first { it != null }!! }
            ?: throw SettingsError.RegistrationFailed()
}
