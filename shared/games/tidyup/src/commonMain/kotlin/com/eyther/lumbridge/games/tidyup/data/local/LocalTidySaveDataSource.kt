package com.eyther.lumbridge.games.tidyup.data.local

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.tidyup.data.local.mapper.toDomain
import com.eyther.lumbridge.games.tidyup.data.local.mapper.toSaved
import com.eyther.lumbridge.games.tidyup.data.local.model.SavedTidy
import com.eyther.lumbridge.games.tidyup.domain.datasource.TidySaveDataSource
import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val KEY = "tidy-up"

class LocalTidySaveDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
) : TidySaveDataSource {

    private val json = Json { ignoreUnknownKeys = true }

    // A save that cannot be read starts the game over rather than closing it.
    override suspend fun getSave(): TidyProgressDomain? {
        val saved = gameSaveDataSource.load(KEY) ?: return null
        return try {
            json.decodeFromString<SavedTidy>(saved).toDomain()
        } catch (_: SerializationException) {
            null
        }
    }

    override suspend fun save(progress: TidyProgressDomain) =
        gameSaveDataSource.save(key = KEY, value = json.encodeToString(progress.toSaved()))
}
