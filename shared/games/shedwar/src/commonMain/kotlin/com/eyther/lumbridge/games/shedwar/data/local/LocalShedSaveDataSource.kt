package com.eyther.lumbridge.games.shedwar.data.local

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.shedwar.data.local.mapper.toDomain
import com.eyther.lumbridge.games.shedwar.data.local.mapper.toSaved
import com.eyther.lumbridge.games.shedwar.data.local.model.SavedSheds
import com.eyther.lumbridge.games.shedwar.domain.datasource.ShedSaveDataSource
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val KEY = "war-of-the-sheds"

class LocalShedSaveDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
) : ShedSaveDataSource {

    private val json = Json { ignoreUnknownKeys = true }

    // A save that cannot be read starts the game over rather than closing it.
    override suspend fun load(): ShedRecordDomain? {
        val saved = gameSaveDataSource.load(KEY) ?: return null
        return try {
            json.decodeFromString<SavedSheds>(saved).toDomain()
        } catch (_: SerializationException) {
            null
        }
    }

    override suspend fun save(record: ShedRecordDomain) =
        gameSaveDataSource.save(key = KEY, value = json.encodeToString(record.toSaved()))
}
