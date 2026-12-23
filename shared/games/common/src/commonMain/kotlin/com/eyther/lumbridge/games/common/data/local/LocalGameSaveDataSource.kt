package com.eyther.lumbridge.games.common.data.local

import com.eyther.lumbridge.core.data.local.PlatformStorage
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Keeps each person's progress apart, for a phone that two people sign in to. */
class LocalGameSaveDataSource(
    private val userId: String,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : GameSaveDataSource {

    override suspend fun load(key: String): String? = withContext(dispatcher) {
        PlatformStorage.get(storageKey(key))
    }

    override suspend fun save(key: String, value: String?) = withContext(dispatcher) {
        PlatformStorage.put(storageKey(key), value)
    }

    private fun storageKey(key: String): String = "game.$userId.$key"
}
