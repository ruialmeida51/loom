package com.eyther.lumbridge.features.notes.domain.errors

import com.eyther.lumbridge.core.domain.errors.AppError

sealed class NotesError(cause: Throwable? = null) : AppError(cause) {
    class NameMissing(cause: Throwable? = null) : NotesError(cause)

    class Changed(cause: Throwable? = null) : NotesError(cause)

    class TooMany(cause: Throwable? = null) : NotesError(cause)
}
