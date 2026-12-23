package com.eyther.lumbridge.features.notes.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.asApiResult
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.data.network.selectHouseholdRows
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.notes.data.network.mapper.toDomain
import com.eyther.lumbridge.features.notes.data.network.mapper.toNotesError
import com.eyther.lumbridge.features.notes.data.network.mapper.toRequest
import com.eyther.lumbridge.features.notes.data.network.model.request.DeleteHouseNoteRequest
import com.eyther.lumbridge.features.notes.data.network.model.response.HouseNoteResponse
import com.eyther.lumbridge.features.notes.domain.datasource.HouseNotesDataSource
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CommonHouseNotesDataSource(
    private val access: SupabaseAccess,
    private val context: HouseholdContextDomain,
) : HouseNotesDataSource {
    override fun stream(): Flow<AppResult<List<HouseNoteDomain>>> =
        access
            .watch {
                access
                    .selectHouseholdRows<HouseNoteResponse>(
                        table = "house_notes",
                        householdId = context.id,
                    )
                    .sortedBy { it.createdAt }
                    .map { it.toDomain() }
            }
            .asApiResult(mapError = Exception::toNotesError, retryTransientFailures = true)

    override suspend fun save(note: HouseNoteDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toNotesError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "save_house_note",
                    parameters = note.toRequest(householdId = context.id),
                )
            }
            Unit
        }

    override suspend fun delete(note: HouseNoteDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toNotesError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "delete_house_note",
                    parameters = DeleteHouseNoteRequest(
                        householdId = context.id,
                        id = note.id,
                        version = note.version,
                    ),
                )
            }
            Unit
        }
}
