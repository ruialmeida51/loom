package com.eyther.lumbridge.core.data.network

import com.eyther.lumbridge.core.data.network.mapper.toAppError
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.withContext

// Each wait is twice the last, from one second on and up to MaxServerWait. The count of doublings
// only keeps the shift from overflowing.
private const val MAX_SERVER_DOUBLINGS = 6
private val MaxServerWait = 60.seconds

suspend fun <T> safeApiCall(
    mapError: (error: Exception) -> AppError = Exception::toAppError,
    action: suspend () -> T,
): AppResult<T> =
    withContext(Dispatchers.IO) {
        try {
            AppResult.Success(action())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            AppResult.Failure(mapError(error))
        }
    }

/**
 * Opt in to transport recovery only for read streams. Authorization failures and writes never
 * retry. A server that keeps failing is asked ever less often, but never given up on: some streams
 * live as long as the app and nobody would start them again.
 */
fun <T> Flow<T>.asApiResult(
    mapError: (error: Exception) -> AppError = Exception::toAppError,
    retryTransientFailures: Boolean = false,
): Flow<AppResult<T>> =
    toResults(mapError = mapError, retryTransientFailures = retryTransientFailures)
        .flowOn(Dispatchers.IO)

internal fun <T> Flow<T>.toResults(
    mapError: (error: Exception) -> AppError,
    retryTransientFailures: Boolean,
): Flow<AppResult<T>> = flow {
    var serverFailures = 0
    val results = map<T, AppResult<T>> { value ->
            serverFailures = 0
            AppResult.Success(value)
        }
        .retryWhen { cause, attempt ->
            if (cause is CancellationException) throw cause
            val error = if (cause is Exception) mapError(cause) else null
            if (error is CommonError.ServiceUnavailable) serverFailures++
            val wait = if (retryTransientFailures) {
                retryDelay(error = error, attempt = attempt, serverFailures = serverFailures)
            } else {
                null
            }
            if (error != null && wait != null) {
                emit(AppResult.Failure(error))
                delay(wait)
                true
            } else false
        }
        .catch { error ->
            when (error) {
                is CancellationException -> throw error
                is Exception -> emit(AppResult.Failure(mapError(error)))
                else -> throw error
            }
        }
    emitAll(results)
}

/** How long to wait before reading again, or null when reading again would not help. */
private fun retryDelay(error: AppError?, attempt: Long, serverFailures: Int): Duration? =
    when (error) {
        is CommonError.NoConnection -> (attempt.coerceAtMost(4L) + 1L).seconds
        is CommonError.ServiceUnavailable -> {
            val doublings = (serverFailures - 1).coerceAtMost(MAX_SERVER_DOUBLINGS)
            (1 shl doublings).seconds.coerceAtMost(MaxServerWait)
        }
        else -> null
    }
