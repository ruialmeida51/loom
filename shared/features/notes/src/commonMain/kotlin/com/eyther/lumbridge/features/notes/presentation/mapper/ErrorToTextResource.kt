package com.eyther.lumbridge.features.notes.presentation.mapper

import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.presentation.mapper.toTextResource
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.notes.domain.errors.NotesError
import com.eyther.lumbridge.features.notes.generated.resources.Res
import com.eyther.lumbridge.features.notes.generated.resources.error_changed
import com.eyther.lumbridge.features.notes.generated.resources.error_name_missing
import com.eyther.lumbridge.features.notes.generated.resources.error_too_many

fun AppError.toNotesTextResource(): TextResource =
    when (this) {
        is NotesError.NameMissing ->
            TextResource.Resource(Res.string.error_name_missing)
        is NotesError.Changed ->
            TextResource.Resource(Res.string.error_changed)
        is NotesError.TooMany ->
            TextResource.Resource(Res.string.error_too_many)
        else -> toTextResource()
    }
