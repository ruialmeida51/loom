package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealTagDomain
import kotlinx.coroutines.flow.flowOf

/** A few of the server's starter meals, enough to fill a week. */
class DemoStarterMealsDataSource : StarterMealsDataSource {
    override fun stream() = flowOf(AppResult.Success(demoStarterMeals()))
}

private fun demoStarterMeals(): List<MealDomain> =
    listOf(
        meal(
            key = "caldo_verde",
            name = "Caldo verde",
            minutes = 35,
            tags = listOf(MealTagDomain.FREEZES),
            ingredients = listOf(
                demoText("Potatoes", "Batatas") to "700 g",
                demoText("Kale, finely cut", "Couve-galega cortada") to "300 g",
                "Chouriço" to "1",
            ),
        ),
        meal(
            key = "arroz_pato",
            name = "Arroz de pato",
            minutes = 90,
            tags = listOf(MealTagDomain.FREEZES),
            ingredients = listOf(
                demoText("Duck", "Pato") to "1",
                demoText("Rice", "Arroz") to "400 g",
                "Chouriço" to "1",
            ),
        ),
        meal(
            key = "frango_piripiri",
            name = demoText("Piri-piri chicken", "Frango piri-piri"),
            minutes = 60,
            ingredients = listOf(
                demoText("Chicken, whole", "Frango inteiro") to "1",
                "Piri-piri" to demoText("2 tsp", "2 c. chá"),
                demoText("Lemons", "Limões") to "1",
            ),
        ),
        meal(
            key = "feijoada",
            name = "Feijoada",
            minutes = 90,
            tags = listOf(MealTagDomain.FREEZES),
            ingredients = listOf(
                demoText("Red beans", "Feijão encarnado") to "800 g",
                demoText("Smoked sausage", "Enchidos") to "2",
                demoText("Pork ribs", "Entrecosto") to "500 g",
            ),
        ),
        meal(
            key = "caril_grao",
            name = demoText("Chickpea curry", "Caril de grão"),
            minutes = 30,
            tags = listOf(MealTagDomain.VEGETARIAN, MealTagDomain.FREEZES),
            ingredients = listOf(
                demoText("Chickpeas", "Grão") to "800 g",
                demoText("Coconut milk", "Leite de coco") to "400 ml",
                demoText("Rice", "Arroz") to "300 g",
            ),
        ),
        meal(
            key = "sopa_grao",
            name = demoText("Chickpea and spinach soup", "Sopa de grão com espinafres"),
            minutes = 35,
            tags = listOf(MealTagDomain.VEGETARIAN, MealTagDomain.FREEZES),
            ingredients = listOf(
                demoText("Chickpeas", "Grão") to "800 g",
                demoText("Spinach", "Espinafres") to "300 g",
                demoText("Potatoes", "Batatas") to "300 g",
            ),
        ),
        meal(
            key = "massa_atum",
            name = demoText("Tuna pasta", "Massa com atum"),
            minutes = 20,
            ingredients = listOf(
                demoText("Pasta", "Massa") to "400 g",
                demoText("Tuna", "Atum") to "300 g",
                demoText("Cream", "Natas") to "200 ml",
            ),
        ),
        meal(
            key = "bolonhesa",
            name = demoText("Spaghetti bolognese", "Esparguete à bolonhesa"),
            minutes = 40,
            tags = listOf(MealTagDomain.FREEZES),
            ingredients = listOf(
                demoText("Spaghetti", "Esparguete") to "400 g",
                demoText("Minced beef", "Carne picada") to "500 g",
                demoText("Tomato sauce", "Polpa de tomate") to "500 g",
            ),
        ),
        meal(
            key = "omelete",
            name = demoText("Mushroom omelette", "Omelete de cogumelos"),
            minutes = 15,
            tags = listOf(MealTagDomain.VEGETARIAN),
            ingredients = listOf(
                demoText("Eggs", "Ovos") to "8",
                demoText("Mushrooms", "Cogumelos") to "300 g",
                demoText("Grated cheese", "Queijo ralado") to "80 g",
            ),
        ),
    )

private fun meal(
    key: String,
    name: String,
    minutes: Int,
    ingredients: List<Pair<String, String>>,
    tags: List<MealTagDomain> = emptyList(),
): MealDomain =
    MealDomain(
        id = key,
        starterKey = key,
        name = name,
        minutes = minutes,
        ingredients = ingredients.map { (name, amount) ->
            IngredientDomain(name = name, amount = amount)
        },
        tags = tags,
    )
