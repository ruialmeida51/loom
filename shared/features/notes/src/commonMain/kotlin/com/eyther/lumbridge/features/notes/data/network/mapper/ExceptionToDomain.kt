package com.eyther.lumbridge.features.notes.data.network.mapper

import com.eyther.lumbridge.core.data.network.mapper.toAppError
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.features.notes.domain.errors.NotesError
import io.github.jan.supabase.postgrest.exception.PostgrestRestException

internal fun Exception.toNotesError(): AppError {
    if (this !is PostgrestRestException || code != "P0001") return toAppError()
    return when (error) {
        "notes.changed" -> NotesError.Changed(cause = this)
        "notes.too_many" -> NotesError.TooMany(cause = this)
        else -> toAppError()
    }
}
