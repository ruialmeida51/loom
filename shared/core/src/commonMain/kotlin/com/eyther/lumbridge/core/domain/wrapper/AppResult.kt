package com.eyther.lumbridge.core.domain.wrapper

import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.domain.errors.CommonError

sealed interface AppResult<out T> {

    data class Success<out T>(val value: T) : AppResult<T>

    data class Failure(val error: AppError) : AppResult<Nothing>
}

inline fun <T> safeCall(action: () -> T): AppResult<T> =
    try {
        AppResult.Success(action())
    } catch (error: AppError) {
        AppResult.Failure(error)
    }

fun <T> AppResult<T>.getOrThrow(): T =
    when (this) {
        is AppResult.Success -> value
        is AppResult.Failure -> throw error
    }

fun <T> AppResult<T>.getOrNull(): T? =
    when (this) {
        is AppResult.Success -> value
        is AppResult.Failure -> null
    }

/** The value, or null for a record that isn't there. Any other failure is thrown. */
fun <T : Any> AppResult<T>.orNullWhenMissing(): T? =
    if (errorOrNull() is CommonError.NotFound) null else getOrThrow()

fun AppResult<*>.errorOrNull(): AppError? =
    when (this) {
        is AppResult.Success -> null
        is AppResult.Failure -> error
    }

inline fun <T, R> AppResult<T>.mapToResult(transform: (value: T) -> R): AppResult<R> =
    when (this) {
        is AppResult.Success -> AppResult.Success(transform(value))
        is AppResult.Failure -> this
    }

inline fun <T, R> AppResult<T>.andThen(execute: (value: T) -> AppResult<R>): AppResult<R> =
    when (this) {
        is AppResult.Success -> execute(value)
        is AppResult.Failure -> this
    }
