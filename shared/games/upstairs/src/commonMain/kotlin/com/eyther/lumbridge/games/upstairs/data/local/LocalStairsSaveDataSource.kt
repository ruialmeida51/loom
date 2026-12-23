package com.eyther.lumbridge.games.upstairs.data.local

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.upstairs.data.local.mapper.toDomain
import com.eyther.lumbridge.games.upstairs.data.local.mapper.toSaved
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedStairs
import com.eyther.lumbridge.games.upstairs.domain.datasource.StairsSaveDataSource
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain
import kotlinx.serialization.json.Json

private const val KEY = "up-the-stairs"

class LocalStairsSaveDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
) : StairsSaveDataSource {

    private val json = Json { ignoreUnknownKeys = true }

    // A save that cannot be read starts the game over rather than closing it. A day that is not
    // one fails as an argument, and so does everything serialization refuses.
    override suspend fun getSave(): StairsSaveDomain? {
        val saved = gameSaveDataSource.load(KEY) ?: return null
        return try {
            json.decodeFromString<SavedStairs>(saved).toDomain()
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    override suspend fun save(save: StairsSaveDomain) =
        gameSaveDataSource.save(key = KEY, value = json.encodeToString(save.toSaved()))
}
