package com.eyther.lumbridge.games.common.domain.datasource

/** What a game remembers between visits. Every person and every phone has their own. */
interface GameSaveDataSource {
    /** Null when nothing was saved under [key]. */
    suspend fun load(key: String): String?

    /** A null [value] forgets what was saved. */
    suspend fun save(key: String, value: String?)
}
