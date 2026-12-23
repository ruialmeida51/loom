package com.eyther.lumbridge.games.common.data.local

import com.eyther.lumbridge.games.common.data.mapper.gameOrNull
import com.eyther.lumbridge.games.common.data.mapper.key
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val BESTS = "bests"

/** The bests belong to the person, and what was sent to one of their homes. */
class LocalOwnBestsDataSource(
    householdId: String,
    private val gameSaveDataSource: GameSaveDataSource,
) : OwnBestsDataSource {
    private val sentKey = "bests-sent.$householdId"
    private val mutex = Mutex()
    private val bests = MutableStateFlow<Bests?>(null)

    override fun stream(): Flow<Map<GameDomain, Int>> = kept().map { it.own }

    override fun streamUnsent(): Flow<Map<GameDomain, Int>> = kept()
        .map { kept -> kept.own.filter { (game, best) -> best > (kept.sent[game] ?: 0) } }
        .distinctUntilChanged()

    override suspend fun keep(game: GameDomain, best: Int) = mutex.withLock {
        val kept = load()
        if (best <= (kept.own[game] ?: 0)) return@withLock
        val next = kept.copy(own = kept.own + (game to best))
        bests.value = next
        save(key = BESTS, values = next.own)
    }

    override suspend fun markSent(game: GameDomain, best: Int) = mutex.withLock {
        val kept = load()
        val next = kept.copy(sent = kept.sent + (game to best))
        bests.value = next
        save(key = sentKey, values = next.sent)
    }

    private fun kept(): Flow<Bests> =
        bests.onStart { mutex.withLock { load() } }.filterNotNull()

    private suspend fun load(): Bests =
        bests.value ?: Bests(own = read(BESTS), sent = read(sentKey)).also { bests.value = it }

    private suspend fun save(key: String, values: Map<GameDomain, Int>) =
        gameSaveDataSource.save(
            key = key,
            value = Json.encodeToString(values.mapKeys { (game, _) -> game.key }),
        )

    // What cannot be read is earned again.
    private suspend fun read(key: String): Map<GameDomain, Int> {
        val saved = gameSaveDataSource.load(key) ?: return emptyMap()
        return try {
            Json.decodeFromString<Map<String, Int>>(saved)
                .mapNotNull { (name, best) -> gameOrNull(name)?.let { it to best } }
                .toMap()
        } catch (_: SerializationException) {
            emptyMap()
        }
    }

    private data class Bests(val own: Map<GameDomain, Int>, val sent: Map<GameDomain, Int>)
}
