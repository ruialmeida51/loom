package com.eyther.lumbridge.games.duststorm.data.local

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.duststorm.data.local.mapper.toDomain
import com.eyther.lumbridge.games.duststorm.data.local.mapper.toSaved
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedStorm
import com.eyther.lumbridge.games.duststorm.domain.datasource.StormSaveDataSource
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val KEY = "dust-storm"

class LocalStormSaveDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
) : StormSaveDataSource {
    private val json = Json { ignoreUnknownKeys = true }

    // A save that cannot be read starts the game over rather than closing it.
    override suspend fun getSave(): StormSaveDomain? {
        val saved = gameSaveDataSource.load(KEY) ?: return null
        return try {
            json.decodeFromString<SavedStorm>(saved).toDomain()
        } catch (_: SerializationException) {
            null
        }
    }

    override suspend fun save(save: StormSaveDomain) =
        gameSaveDataSource.save(key = KEY, value = json.encodeToString(save.toSaved()))
}
