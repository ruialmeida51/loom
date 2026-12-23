package com.eyther.lumbridge.features.notes.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.asApiResult
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.notes.data.network.mapper.toDomainOrNull
import com.eyther.lumbridge.features.notes.data.network.mapper.toNotesError
import com.eyther.lumbridge.features.notes.data.network.model.request.HouseActivityRequest
import com.eyther.lumbridge.features.notes.data.network.model.response.HouseActivityResponse
import com.eyther.lumbridge.features.notes.domain.datasource.HouseActivityDataSource
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.Flow

class CommonHouseActivityDataSource(
    private val access: SupabaseAccess,
    private val context: HouseholdContextDomain,
) : HouseActivityDataSource {
    override fun stream(): Flow<AppResult<List<HouseActivityDomain>>> =
        access
            .watch {
                access
                    .requireClient()
                    .postgrest
                    .rpc(
                        function = "household_activity",
                        parameters = HouseActivityRequest(householdId = context.id),
                    )
                    .decodeAs<List<HouseActivityResponse>>()
                    .mapNotNull { it.toDomainOrNull() }
            }
            .asApiResult(mapError = Exception::toNotesError, retryTransientFailures = true)
}
