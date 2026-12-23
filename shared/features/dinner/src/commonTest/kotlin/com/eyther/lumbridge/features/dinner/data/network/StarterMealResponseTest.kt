package com.eyther.lumbridge.features.dinner.data.network

import com.eyther.lumbridge.features.dinner.data.network.mapper.toDomain
import com.eyther.lumbridge.features.dinner.data.network.model.response.StarterMealResponse
import com.eyther.lumbridge.features.dinner.domain.model.MealTagDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

class StarterMealResponseTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun aStarterMealKeepsWorkingWhenTheServerLearnsNewTags() {
        val meal = json
            .decodeFromString<StarterMealResponse>(
                """
                {"key": "caril_grao", "language": "en", "name": "Chickpea curry", "minutes": 30,
                 "tags": ["vegetarian", "spicy"], "notes": "",
                 "ingredients": [{"name": "Chickpeas", "amount": "2 tins"}]}
                """,
            )
            .toDomain()

        assertEquals("caril_grao", meal.starterKey)
        assertEquals(listOf(MealTagDomain.VEGETARIAN), meal.tags)
        assertTrue(meal.isNew, "It is the home's own only once somebody changes it.")
    }
}
