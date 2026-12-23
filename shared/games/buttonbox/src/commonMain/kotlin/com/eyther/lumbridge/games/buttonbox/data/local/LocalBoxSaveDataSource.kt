package com.eyther.lumbridge.games.buttonbox.data.local

import com.eyther.lumbridge.games.buttonbox.data.local.mapper.toDomain
import com.eyther.lumbridge.games.buttonbox.data.local.mapper.toSaved
import com.eyther.lumbridge.games.buttonbox.data.local.model.SavedBox
import com.eyther.lumbridge.games.buttonbox.domain.datasource.BoxSaveDataSource
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val KEY = "button-box"

class LocalBoxSaveDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
) : BoxSaveDataSource {
    private val json = Json { ignoreUnknownKeys = true }

    // A save that cannot be read starts the game over rather than closing it.
    override suspend fun getSave(): BoxSaveDomain? {
        val saved = gameSaveDataSource.load(KEY) ?: return null
        return try {
            json.decodeFromString<SavedBox>(saved).toDomain()
        } catch (_: SerializationException) {
            null
        }
    }

    override suspend fun save(save: BoxSaveDomain) =
        gameSaveDataSource.save(key = KEY, value = json.encodeToString(save.toSaved()))
}
