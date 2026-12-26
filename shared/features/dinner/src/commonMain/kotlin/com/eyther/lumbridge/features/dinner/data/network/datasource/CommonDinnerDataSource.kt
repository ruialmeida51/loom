package com.eyther.lumbridge.features.dinner.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.asApiResult
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.data.network.mapper.toDinnerError
import com.eyther.lumbridge.features.dinner.data.network.mapper.toDomain
import com.eyther.lumbridge.features.dinner.data.network.mapper.toRequest
import com.eyther.lumbridge.features.dinner.data.network.model.request.DeleteMealRequest
import com.eyther.lumbridge.features.dinner.data.network.model.request.PlanDinnersRequest
import com.eyther.lumbridge.features.dinner.data.network.model.response.DinnerDayResponse
import com.eyther.lumbridge.features.dinner.data.network.model.response.MealResponse
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.household.data.network.selectHouseholdRows
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.filter.PostgrestFilterBuilder
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

class CommonDinnerDataSource(
    private val access: SupabaseAccess,
    private val context: HouseholdContextDomain,
) : DinnerDataSource {
    override fun stream(dates: ClosedRange<LocalDate>?): Flow<AppResult<DinnerBookDomain>> =
        access
            .watch {
                coroutineScope {
                    val meals = async { rows<MealResponse>(table = "dinner_meals") }
                    val days = async {
                        rows<DinnerDayResponse>(table = "dinner_days") {
                            dates?.let {
                                gte("day", it.start.toString())
                                lte("day", it.endInclusive.toString())
                            }
                        }
                    }
                    DinnerBookDomain(
                        meals = meals.await().map { it.toDomain() },
                        days = days.await().map { it.toDomain() },
                    )
                }
            }
            .asApiResult(mapError = Exception::toDinnerError, retryTransientFailures = true)

    override suspend fun saveMeal(meal: MealDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toDinnerError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "save_dinner_meal",
                    parameters = meal.toRequest(householdId = context.id),
                )
            }
            Unit
        }

    override suspend fun deleteMeal(meal: MealDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toDinnerError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "delete_dinner_meal",
                    parameters = DeleteMealRequest(
                        householdId = context.id,
                        id = meal.id,
                        version = meal.version,
                    ),
                )
            }
            Unit
        }

    override suspend fun plan(
        days: List<DinnerDayDomain>,
        onlyIfEmpty: Boolean,
    ): AppResult<Unit> =
        safeApiCall(mapError = Exception::toDinnerError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "plan_dinners",
                    parameters = PlanDinnersRequest(
                        householdId = context.id,
                        days = days.map { it.toRequest(onlyIfEmpty = onlyIfEmpty) },
                    ),
                )
            }
            Unit
        }

    private suspend inline fun <reified T> rows(
        table: String,
        crossinline where: PostgrestFilterBuilder.() -> Unit = {},
    ): List<T> =
        access.selectHouseholdRows<T>(table = table, householdId = context.id, where = where)
}
