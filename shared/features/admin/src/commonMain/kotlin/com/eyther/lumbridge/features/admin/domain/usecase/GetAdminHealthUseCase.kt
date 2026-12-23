package com.eyther.lumbridge.features.admin.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.admin.domain.datasource.AdminDataSource
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain

class GetAdminHealthUseCase(private val adminDataSource: AdminDataSource) {
    suspend operator fun invoke(): AppResult<AdminHealthDomain> = adminDataSource.getHealth()
}
