package com.eyther.lumbridge.features.savings.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.asApiResult
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.data.network.selectHouseholdRows
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.savings.data.network.mapper.toDomain
import com.eyther.lumbridge.features.savings.data.network.mapper.toRequest
import com.eyther.lumbridge.features.savings.data.network.mapper.toSavingsError
import com.eyther.lumbridge.features.savings.data.network.model.request.DeleteSavingsEntryRequest
import com.eyther.lumbridge.features.savings.data.network.model.request.DeleteSavingsGoalRequest
import com.eyther.lumbridge.features.savings.data.network.model.request.SetSavingsScheduleRequest
import com.eyther.lumbridge.features.savings.data.network.model.response.SavingsEntryResponse
import com.eyther.lumbridge.features.savings.data.network.model.response.SavingsGoalResponse
import com.eyther.lumbridge.features.savings.data.network.model.response.SavingsScheduleResponse
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CommonSavingsDataSource(
    private val access: SupabaseAccess,
    private val context: HouseholdContextDomain,
) : SavingsDataSource {
    override fun stream(): Flow<AppResult<List<SavingsGoalDomain>>> =
        access
            .watch { loadGoals() }
            .asApiResult(mapError = Exception::toSavingsError, retryTransientFailures = true)

    override suspend fun saveGoal(goal: SavingsGoalDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toSavingsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "save_savings_goal",
                    parameters = goal.toRequest(householdId = context.id),
                )
            }
            Unit
        }

    override suspend fun deleteGoal(goal: SavingsGoalDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toSavingsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "delete_savings_goal",
                    parameters = DeleteSavingsGoalRequest(
                        householdId = context.id,
                        id = goal.id,
                        version = goal.version,
                    ),
                )
            }
            Unit
        }

    override suspend fun addEntry(
        entry: SavingsEntryDomain,
        monthly: Boolean,
    ): AppResult<Unit> =
        safeApiCall(mapError = Exception::toSavingsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "add_savings_entry",
                    parameters = entry.toRequest(householdId = context.id, monthly = monthly),
                )
            }
            Unit
        }

    override suspend fun deleteEntry(entry: SavingsEntryDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toSavingsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "delete_savings_entry",
                    parameters = DeleteSavingsEntryRequest(
                        householdId = context.id,
                        id = entry.id,
                    ),
                )
            }
            Unit
        }

    override suspend fun setSchedule(goalId: String, amountMinor: Long?): AppResult<Unit> =
        safeApiCall(mapError = Exception::toSavingsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "set_savings_schedule",
                    parameters = SetSavingsScheduleRequest(
                        householdId = context.id,
                        goalId = goalId,
                        amountMinor = amountMinor,
                    ),
                )
            }
            Unit
        }

    private suspend fun loadGoals(): List<SavingsGoalDomain> = coroutineScope {
        val goals = async { rows<SavingsGoalResponse>(table = "savings_goals") }
        val entries = async { rows<SavingsEntryResponse>(table = "savings_entries") }
        val schedules = async { rows<SavingsScheduleResponse>(table = "savings_schedules") }
        val entriesByGoal = entries
            .await()
            .sortedWith(
                compareByDescending(SavingsEntryResponse::happenedOn)
                    .thenByDescending(SavingsEntryResponse::createdAt),
            )
            .map { it.toDomain() }
            .groupBy { it.goalId }
        val schedulesByGoal = schedules.await().map { it.toDomain() }.groupBy { it.goalId }
        goals
            .await()
            .sortedBy { it.createdAt }
            .map { goal ->
                goal.toDomain(
                    entries = entriesByGoal[goal.id].orEmpty(),
                    schedules = schedulesByGoal[goal.id].orEmpty(),
                )
            }
    }

    private suspend inline fun <reified T> rows(table: String): List<T> =
        access.selectHouseholdRows<T>(table = table, householdId = context.id)
}
