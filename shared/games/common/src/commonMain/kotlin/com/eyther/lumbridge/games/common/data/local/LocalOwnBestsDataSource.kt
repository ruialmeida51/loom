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
    private val kept = MutableStateFlow<Bests?>(null)

    override fun stream(): Flow<Map<GameDomain, Int>> = loaded().map { it.own }

    override fun streamUnsent(): Flow<Map<GameDomain, Int>> = loaded()
        .map { kept -> kept.own.filter { (game, best) -> best > (kept.sent[game] ?: 0) } }
        .distinctUntilChanged()

    override suspend fun keep(game: GameDomain, best: Int) = mutex.withLock {
        val before = load()
        if (best <= (before.own[game] ?: 0)) return@withLock
        val next = before.copy(own = before.own + (game to best))
        kept.value = next
        save(key = BESTS, values = next.own)
    }

    override suspend fun markSent(bests: Map<GameDomain, Int>) = mutex.withLock {
        val before = load()
        val next = before.copy(sent = before.sent + bests)
        kept.value = next
        save(key = sentKey, values = next.sent)
    }

    private fun loaded(): Flow<Bests> =
        kept.onStart { mutex.withLock { load() } }.filterNotNull()

    private suspend fun load(): Bests =
        kept.value ?: Bests(own = read(BESTS), sent = read(sentKey)).also { kept.value = it }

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
