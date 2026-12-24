package com.eyther.lumbridge.games.common.data.sound

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val OFF = "off"
private const val MUTED = "muted"

/**
 * On or off, kept on the phone under [key]. Something muted remembers that it was on.
 */
internal class SavedSwitch(
    private val key: String,
    private val gameSaveDataSource: GameSaveDataSource,
) {
    private val mutableOn = MutableStateFlow(true)
    private var muted = false

    val on = mutableOn.asStateFlow()

    suspend fun load() {
        val saved = gameSaveDataSource.load(key)
        muted = saved == MUTED
        mutableOn.value = saved != OFF && saved != MUTED
    }

    suspend fun turn(on: Boolean) = change(on = on, muted = false)

    suspend fun mute() = change(on = false, muted = mutableOn.value)

    suspend fun unmute(): Boolean {
        val comesBack = muted
        if (comesBack) turn(on = true)
        return comesBack
    }

    private suspend fun change(on: Boolean, muted: Boolean) {
        this.muted = muted
        mutableOn.value = on
        val saved = when {
            on -> null
            muted -> MUTED
            else -> OFF
        }
        gameSaveDataSource.save(key = key, value = saved)
    }
}
