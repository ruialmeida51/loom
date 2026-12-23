package com.eyther.lumbridge.features.admin.presentation.mapper

import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.presentation.mapper.toTextResource
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.admin.domain.errors.AdminError
import com.eyther.lumbridge.features.admin.generated.resources.Res
import com.eyther.lumbridge.features.admin.generated.resources.admin_denied

internal fun AppError.toAdminTextResource(): TextResource =
    if (this is AdminError.AccessDenied) TextResource.Resource(Res.string.admin_denied)
    else toTextResource()
