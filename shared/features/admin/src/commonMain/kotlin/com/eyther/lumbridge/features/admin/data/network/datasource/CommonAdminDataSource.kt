package com.eyther.lumbridge.features.admin.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.admin.data.network.mapper.toAdminError
import com.eyther.lumbridge.features.admin.data.network.mapper.toDomain
import com.eyther.lumbridge.features.admin.data.network.model.response.AdminHealthResponse
import com.eyther.lumbridge.features.admin.data.network.model.response.AdminStatisticsResponse
import com.eyther.lumbridge.features.admin.domain.datasource.AdminDataSource
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain
import io.github.jan.supabase.postgrest.postgrest

class CommonAdminDataSource(private val access: SupabaseAccess) : AdminDataSource {

    override suspend fun isAdmin(): AppResult<Boolean> = safeApiCall {
        access.read { client -> client.postgrest.rpc("is_app_admin").decodeAs<Boolean>() }
    }

    override suspend fun getStatistics(): AppResult<AdminStatisticsDomain> =
        safeApiCall(mapError = Exception::toAdminError) {
            access.read { client ->
                client.postgrest
                    .rpc("admin_statistics")
                    .decodeAs<AdminStatisticsResponse>()
                    .toDomain()
            }
        }

    override suspend fun getHealth(): AppResult<AdminHealthDomain> =
        safeApiCall(mapError = Exception::toAdminError) {
            access.read { client ->
                client.postgrest.rpc("admin_health").decodeAs<AdminHealthResponse>().toDomain()
            }
        }
}
