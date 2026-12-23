package com.eyther.lumbridge.games.sockmatch.data.local

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.sockmatch.data.local.mapper.toDomain
import com.eyther.lumbridge.games.sockmatch.data.local.mapper.toSaved
import com.eyther.lumbridge.games.sockmatch.data.local.model.SavedSocks
import com.eyther.lumbridge.games.sockmatch.domain.datasource.SockSaveDataSource
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val KEY = "sock-match"

class LocalSockSaveDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
) : SockSaveDataSource {

    private val json = Json { ignoreUnknownKeys = true }

    // A save that cannot be read starts the game over rather than closing it.
    override suspend fun getSave(): SockProgressDomain? {
        val saved = gameSaveDataSource.load(KEY) ?: return null
        return try {
            json.decodeFromString<SavedSocks>(saved).toDomain()
        } catch (_: SerializationException) {
            null
        }
    }

    override suspend fun save(progress: SockProgressDomain) =
        gameSaveDataSource.save(key = KEY, value = json.encodeToString(progress.toSaved()))
}
