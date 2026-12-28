package com.eyther.lumbridge.games.common.data.local

import com.eyther.lumbridge.games.common.data.local.model.SavedVolumes
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameVolumesDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val KEY = "volumes"

// Before there were volumes, each had a switch, and something was saved only while it was off:
// by its own switch, or with everything else inside a game.
private const val OLD_MUSIC_KEY = "music"
private const val OLD_EFFECTS_KEY = "sound"
private const val OLD_OFF = "off"
private const val OLD_MUTED = "muted"

class LocalGameVolumesDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
) : GameVolumesDataSource {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutableVolumes = MutableStateFlow(GameVolumesDomain())
    private val saving = Mutex()

    override val volumes = mutableVolumes.asStateFlow()

    override suspend fun load() {
        mutableVolumes.value = saved() ?: fromSwitches()
    }

    // A finger on a slider changes it many times. Whichever save comes last keeps the latest.
    override suspend fun change(volumes: GameVolumesDomain) {
        mutableVolumes.value = volumes
        saving.withLock {
            val latest = mutableVolumes.value
            val saved = SavedVolumes(
                on = latest.on,
                music = latest.music,
                effects = latest.effects,
            )
            gameSaveDataSource.save(key = KEY, value = json.encodeToString(saved))
        }
    }

    private suspend fun saved(): GameVolumesDomain? {
        val text = gameSaveDataSource.load(KEY) ?: return null
        return try {
            val saved = json.decodeFromString<SavedVolumes>(text)
            GameVolumesDomain(
                on = saved.on,
                music = saved.music.coerceIn(0f, 1f),
                effects = saved.effects.coerceIn(0f, 1f),
            )
        } catch (_: SerializationException) {
            null
        }
    }

    private suspend fun fromSwitches(): GameVolumesDomain {
        val usual = GameVolumesDomain()
        val music = gameSaveDataSource.load(OLD_MUSIC_KEY)
        val effects = gameSaveDataSource.load(OLD_EFFECTS_KEY)
        return when {
            // One tap silenced whatever was still on, and only that comes back.
            music == OLD_OFF && effects == OLD_MUTED -> usual.copy(on = false, music = 0f)
            music == OLD_MUTED && effects == OLD_OFF -> usual.copy(on = false, effects = 0f)
            music != null && effects != null -> usual.copy(on = false)
            music != null -> usual.copy(music = 0f)
            effects != null -> usual.copy(effects = 0f)
            else -> usual
        }
    }
}
