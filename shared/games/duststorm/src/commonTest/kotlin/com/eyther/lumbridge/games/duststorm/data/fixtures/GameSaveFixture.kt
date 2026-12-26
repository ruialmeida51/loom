package com.eyther.lumbridge.games.duststorm.data.fixtures

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource

/** What a phone would keep, in memory. */
class GameSaveFixture : GameSaveDataSource {
    val kept = mutableMapOf<String, String>()

    override suspend fun load(key: String): String? = kept[key]

    override suspend fun save(key: String, value: String?) {
        if (value == null) kept.remove(key) else kept[key] = value
    }
}
