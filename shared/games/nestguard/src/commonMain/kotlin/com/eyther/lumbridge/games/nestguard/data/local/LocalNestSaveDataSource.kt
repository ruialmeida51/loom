package com.eyther.lumbridge.games.nestguard.data.local

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.nestguard.data.local.mapper.toDomain
import com.eyther.lumbridge.games.nestguard.data.local.mapper.toSaved
import com.eyther.lumbridge.games.nestguard.data.local.model.SavedNest
import com.eyther.lumbridge.games.nestguard.domain.datasource.NestSaveDataSource
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import kotlinx.coroutines.flow.catch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val KEY = "nest-guard"

class LocalNestSaveDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
) : NestSaveDataSource {

    private val json = Json { ignoreUnknownKeys = true }

    // A save that cannot be read starts the game over rather than closing it.
    override suspend fun getSave(): NestProgressDomain? {
        val saved = gameSaveDataSource.load(KEY) ?: return null
        return try {
            json.decodeFromString<SavedNest>(saved).toDomain()
        } catch (_: SerializationException) {
            null
        }
    }

    override suspend fun save(progress: NestProgressDomain) =
        gameSaveDataSource.save(key = KEY, value = json.encodeToString(progress.toSaved()))
}
