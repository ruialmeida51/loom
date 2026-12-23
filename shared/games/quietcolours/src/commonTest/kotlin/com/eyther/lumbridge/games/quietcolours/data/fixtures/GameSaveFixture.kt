package com.eyther.lumbridge.games.quietcolours.data.fixtures

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource

internal class GameSaveFixture : GameSaveDataSource {
    val saved = mutableMapOf<String, String>()

    override suspend fun load(key: String): String? = saved[key]

    override suspend fun save(key: String, value: String?) {
        if (value == null) saved.remove(key) else saved[key] = value
    }
}
