package com.eyther.lumbridge.features.dinner.data.local.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.dinner.data.local.model.StarterMeal
import com.eyther.lumbridge.features.dinner.data.network.mapper.toDomain
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealTagDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.meal_acorda
import com.eyther.lumbridge.features.dinner.generated.resources.meal_arroz_pato
import com.eyther.lumbridge.features.dinner.generated.resources.meal_bacalhau_bras
import com.eyther.lumbridge.features.dinner.generated.resources.meal_bacalhau_natas
import com.eyther.lumbridge.features.dinner.generated.resources.meal_bitoque
import com.eyther.lumbridge.features.dinner.generated.resources.meal_bolonhesa
import com.eyther.lumbridge.features.dinner.generated.resources.meal_caldo_verde
import com.eyther.lumbridge.features.dinner.generated.resources.meal_caril_grao
import com.eyther.lumbridge.features.dinner.generated.resources.meal_carne_alentejana
import com.eyther.lumbridge.features.dinner.generated.resources.meal_empadao
import com.eyther.lumbridge.features.dinner.generated.resources.meal_ervilhas_ovos
import com.eyther.lumbridge.features.dinner.generated.resources.meal_feijoada
import com.eyther.lumbridge.features.dinner.generated.resources.meal_frango_piripiri
import com.eyther.lumbridge.features.dinner.generated.resources.meal_jardineira
import com.eyther.lumbridge.features.dinner.generated.resources.meal_legumes_forno
import com.eyther.lumbridge.features.dinner.generated.resources.meal_massa_atum
import com.eyther.lumbridge.features.dinner.generated.resources.meal_massada_peixe
import com.eyther.lumbridge.features.dinner.generated.resources.meal_omelete
import com.eyther.lumbridge.features.dinner.generated.resources.meal_polvo_lagareiro
import com.eyther.lumbridge.features.dinner.generated.resources.meal_salada_atum
import com.eyther.lumbridge.features.dinner.generated.resources.meal_sardinhas
import com.eyther.lumbridge.features.dinner.generated.resources.meal_sopa_grao
import org.jetbrains.compose.resources.getStringArray

/** Portuguese home cooking, as text in the app so it follows the phone's language. */
class CommonStarterMealsDataSource : StarterMealsDataSource {
    override suspend fun getMeals(): AppResult<List<MealDomain>> = safeCall {
        StarterMeals.map { it.toDomain() }
    }

    private suspend fun StarterMeal.toDomain(): MealDomain {
        val lines = getStringArray(text)
        return MealDomain(
            id = key,
            starterKey = key,
            name = lines[0],
            notes = lines[1],
            minutes = minutes,
            ingredients = lines.drop(2).map { line ->
                IngredientDomain(
                    name = line.substringBefore('|'),
                    amount = line.substringAfter('|', missingDelimiterValue = ""),
                )
            },
            tags = tags,
        )
    }

    private companion object {
        val StarterMeals = listOf(
            StarterMeal(key = "bacalhau_bras", minutes = 40, text = Res.array.meal_bacalhau_bras),
            StarterMeal(
                key = "bacalhau_natas",
                minutes = 70,
                text = Res.array.meal_bacalhau_natas,
                tags = listOf(MealTagDomain.FREEZES),
            ),
            StarterMeal(
                key = "caldo_verde",
                minutes = 35,
                text = Res.array.meal_caldo_verde,
                tags = listOf(MealTagDomain.FREEZES),
            ),
            StarterMeal(
                key = "arroz_pato",
                minutes = 90,
                text = Res.array.meal_arroz_pato,
                tags = listOf(MealTagDomain.FREEZES),
            ),
            StarterMeal(
                key = "frango_piripiri",
                minutes = 60,
                text = Res.array.meal_frango_piripiri,
            ),
            StarterMeal(key = "massada_peixe", minutes = 45, text = Res.array.meal_massada_peixe),
            StarterMeal(
                key = "carne_alentejana",
                minutes = 60,
                text = Res.array.meal_carne_alentejana,
            ),
            StarterMeal(
                key = "feijoada",
                minutes = 90,
                text = Res.array.meal_feijoada,
                tags = listOf(MealTagDomain.FREEZES),
            ),
            StarterMeal(key = "bitoque", minutes = 25, text = Res.array.meal_bitoque),
            StarterMeal(
                key = "polvo_lagareiro",
                minutes = 75,
                text = Res.array.meal_polvo_lagareiro,
            ),
            StarterMeal(
                key = "empadao",
                minutes = 60,
                text = Res.array.meal_empadao,
                tags = listOf(MealTagDomain.FREEZES),
            ),
            StarterMeal(key = "ervilhas_ovos", minutes = 35, text = Res.array.meal_ervilhas_ovos),
            StarterMeal(
                key = "caril_grao",
                minutes = 30,
                text = Res.array.meal_caril_grao,
                tags = listOf(MealTagDomain.VEGETARIAN, MealTagDomain.FREEZES),
            ),
            StarterMeal(
                key = "sopa_grao",
                minutes = 35,
                text = Res.array.meal_sopa_grao,
                tags = listOf(MealTagDomain.VEGETARIAN, MealTagDomain.FREEZES),
            ),
            StarterMeal(key = "salada_atum", minutes = 15, text = Res.array.meal_salada_atum),
            StarterMeal(key = "massa_atum", minutes = 20, text = Res.array.meal_massa_atum),
            StarterMeal(
                key = "bolonhesa",
                minutes = 40,
                text = Res.array.meal_bolonhesa,
                tags = listOf(MealTagDomain.FREEZES),
            ),
            StarterMeal(
                key = "acorda",
                minutes = 25,
                text = Res.array.meal_acorda,
                tags = listOf(MealTagDomain.VEGETARIAN),
            ),
            StarterMeal(
                key = "jardineira",
                minutes = 70,
                text = Res.array.meal_jardineira,
                tags = listOf(MealTagDomain.FREEZES),
            ),
            StarterMeal(
                key = "legumes_forno",
                minutes = 45,
                text = Res.array.meal_legumes_forno,
                tags = listOf(MealTagDomain.VEGETARIAN),
            ),
            StarterMeal(key = "sardinhas", minutes = 30, text = Res.array.meal_sardinhas),
            StarterMeal(
                key = "omelete",
                minutes = 15,
                text = Res.array.meal_omelete,
                tags = listOf(MealTagDomain.VEGETARIAN),
            ),
        )
    }
}
