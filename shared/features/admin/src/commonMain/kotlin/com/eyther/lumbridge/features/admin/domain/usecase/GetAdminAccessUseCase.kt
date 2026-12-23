package com.eyther.lumbridge.features.admin.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.admin.domain.datasource.AdminDataSource

class GetAdminAccessUseCase(private val adminDataSource: AdminDataSource) {
    suspend operator fun invoke(): AppResult<Boolean> = adminDataSource.isAdmin()
}
