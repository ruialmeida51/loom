package com.eyther.lumbridge.games.catrunner.data.local

import com.eyther.lumbridge.games.catrunner.data.local.mapper.toDomain
import com.eyther.lumbridge.games.catrunner.data.local.mapper.toSaved
import com.eyther.lumbridge.games.catrunner.data.local.model.SavedCat
import com.eyther.lumbridge.games.catrunner.domain.datasource.CatSaveDataSource
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Everybody started again with the levels, so what is under "cat-runner" is left alone.
private const val KEY = "cat-runner-levels"

class LocalCatSaveDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
) : CatSaveDataSource {

    private val json = Json { ignoreUnknownKeys = true }

    // A save that cannot be read starts the game over rather than closing it.
    override suspend fun getSave(): CatProgressDomain? {
        val saved = gameSaveDataSource.load(KEY) ?: return null
        return try {
            json.decodeFromString<SavedCat>(saved).toDomain()
        } catch (_: SerializationException) {
            null
        }
    }

    override suspend fun save(progress: CatProgressDomain) =
        gameSaveDataSource.save(key = KEY, value = json.encodeToString(progress.toSaved()))
}
