package com.eyther.lumbridge.features.admin.data.network.mapper

import com.eyther.lumbridge.core.data.network.mapper.toAppError
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.features.admin.domain.errors.AdminError
import io.github.jan.supabase.postgrest.exception.PostgrestRestException

internal fun Exception.toAdminError(): AppError =
    if (this is PostgrestRestException && error == "admin.access_denied") {
        AdminError.AccessDenied(cause = this)
    } else {
        toAppError()
    }
