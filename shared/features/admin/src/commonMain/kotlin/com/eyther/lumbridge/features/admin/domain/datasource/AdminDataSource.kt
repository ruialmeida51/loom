package com.eyther.lumbridge.features.admin.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain

interface AdminDataSource {
    /** Only decides whether to show the way in. The server checks again before every number. */
    suspend fun isAdmin(): AppResult<Boolean>

    suspend fun getStatistics(): AppResult<AdminStatisticsDomain>

    suspend fun getHealth(): AppResult<AdminHealthDomain>
}
