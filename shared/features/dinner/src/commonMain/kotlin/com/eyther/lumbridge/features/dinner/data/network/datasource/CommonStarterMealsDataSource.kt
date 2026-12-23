package com.eyther.lumbridge.features.dinner.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.data.network.mapper.toDinnerError
import com.eyther.lumbridge.features.dinner.data.network.mapper.toDomain
import com.eyther.lumbridge.features.dinner.data.network.model.response.StarterMealResponse
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.starter_meals_language
import io.github.jan.supabase.postgrest.from
import kotlin.concurrent.Volatile
import org.jetbrains.compose.resources.getString

/** They only change with a new version of the server, so each language is asked for once. */
class CommonStarterMealsDataSource(private val access: SupabaseAccess) : StarterMealsDataSource {
    @Volatile private var loaded: Pair<String, List<MealDomain>>? = null

    override suspend fun getMeals(): AppResult<List<MealDomain>> =
        safeApiCall(mapError = Exception::toDinnerError) {
            val language = getString(Res.string.starter_meals_language)
            val known = loaded
            if (known?.first == language) known.second else load(language = language)
        }

    private suspend fun load(language: String): List<MealDomain> {
        val meals = access
            .read { client ->
                client
                    .from("starter_meals")
                    .select { filter { eq("language", language) } }
                    .decodeList<StarterMealResponse>()
            }
            .map { it.toDomain() }
        loaded = language to meals
        return meals
    }
}
