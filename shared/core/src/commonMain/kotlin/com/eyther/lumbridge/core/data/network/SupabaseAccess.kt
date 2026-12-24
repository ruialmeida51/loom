package com.eyther.lumbridge.core.data.network

import com.eyther.lumbridge.core.data.network.mapper.toAppError
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

private const val TAG = "SupabaseAccess"
private const val PARALLEL_WRITES = 4 // Quick for a long list without flooding the server.

/**
 * The app's way to the server. A failed [read], [write] or [watch] is logged here, so callers do
 * not log it again. Calls made directly on [requireClient], such as signing in, are not logged.
 */
class SupabaseAccess(
    val client: SupabaseClient?,
    private val logManager: LogManager = LogManager(),
) {

    val configured: Boolean = client != null

    fun requireClient(): SupabaseClient = client ?: throw CommonError.ServiceUnavailable()

    /** Identity lookups wait for the same lifecycle/token recovery as authenticated reads. */
    suspend fun userId(): String = read { client ->
        client.auth.currentUserOrNull()?.id ?: throw CommonError.NotAuthenticated()
    }

    /**
     * A scoped read waits for SDK recovery; only the existing narrow read-recovery race may retry.
     */
    suspend fun <T> read(action: suspend (client: SupabaseClient) -> T): T {
        val client = requireClient()
        return logFailure(name = "read") { client.readAuthenticated { action(client) } }
    }

    // Writes made through this app. Each one reloads the streams that are currently open once, so a
    // list reflects changes saved on another screen without live server subscriptions.
    private val localWrites = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    /** Runs a server write; on success every open [watch] reloads once. */
    suspend fun <T> write(action: suspend (client: SupabaseClient) -> T): T =
        logFailure(name = "write") {
            action(requireClient()).also { localWrites.tryEmit(Unit) }
        }

    /**
     * Runs one server write per item, a few at a time, and answers how each went: one that fails
     * does not stop the others. Every open [watch] reloads once at the end if anything was saved.
     */
    suspend fun <T> writeEach(
        items: List<T>,
        mapError: (error: Exception) -> AppError = Exception::toAppError,
        action: suspend (client: SupabaseClient, item: T) -> Unit,
    ): Map<T, AppResult<Unit>> = coroutineScope {
        val turns = Semaphore(permits = PARALLEL_WRITES)
        val results = items
            .map { item ->
                async {
                    turns.withPermit {
                        item to safeApiCall(mapError = mapError) {
                            logFailure(name = "write") { action(requireClient(), item) }
                        }
                    }
                }
            }
            .awaitAll()
            .toMap()

        if (results.values.any { it is AppResult.Success }) localWrites.tryEmit(Unit)
        results
    }

    /**
     * RLS authorizes rows. Loads when collection starts (a screen opening or a pull-to-refresh
     * re-collecting) and after this app's own writes. There are no live server subscriptions or
     * polling: other members' changes appear on the next screen load or refresh.
     */
    fun <T> watch(load: suspend () -> T): Flow<T> = channelFlow {
        val client = requireClient()
        val reloads = Channel<Unit>(capacity = Channel.CONFLATED)
        val listener = launch { localWrites.collect { reloads.trySend(Unit) } }
        try {
            send(logFailure(name = "first read") { client.readAuthenticated(action = load) })
            // One reader serializes reloads; a slower older response cannot replace a newer one.
            for (reload in reloads) {
                send(logFailure(name = "reload") { client.readAuthenticated(action = load) })
            }
        } finally {
            listener.cancel()
        }
    }
        .distinctUntilChanged()

    private suspend fun <T> logFailure(name: String, action: suspend () -> T): T =
        try {
            action()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            logManager.error(TAG, "💥 A server $name failed.", error)
            throw error
        }
}
