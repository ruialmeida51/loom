package com.eyther.lumbridge.features.dinner.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.asApiResult
import com.eyther.lumbridge.core.domain.deviceLanguageTag
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.data.network.mapper.toDinnerError
import com.eyther.lumbridge.features.dinner.data.network.mapper.toDomain
import com.eyther.lumbridge.features.dinner.data.network.model.response.StarterMealResponse
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

/** They only change with a new version of the server, so each language is asked for once. */
class CommonStarterMealsDataSource(private val access: SupabaseAccess) : StarterMealsDataSource {
    private val mealsByLanguage = MutableStateFlow(emptyMap<String, List<MealDomain>>())

    override fun stream(): Flow<AppResult<List<MealDomain>>> =
        flow {
            val language = if (deviceLanguageTag().startsWith("pt")) "pt" else "en"
            emit(mealsByLanguage.value[language] ?: load(language = language))
        }
            .asApiResult(mapError = Exception::toDinnerError, retryTransientFailures = true)

    private suspend fun load(language: String): List<MealDomain> {
        val rows = access.read { client ->
            client
                .from("starter_meals")
                .select { filter { eq("language", language) } }
                .decodeList<StarterMealResponse>()
        }
        val meals = rows.map { it.toDomain() }
        mealsByLanguage.update { oldState -> oldState + (language to meals) }
        return meals
    }
}
