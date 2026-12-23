package com.eyther.lumbridge.features.dinner.domain

import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.merged
import kotlin.test.Test
import kotlin.test.assertEquals

class IngredientDomainTest {
    @Test
    fun amountsScaleWithThePeopleAndKeepTheirUnit() {
        assertEquals("300 g", scaled(amount = "400 g", from = 4, to = 3))
        assertEquals("1.5", scaled(amount = "2", from = 4, to = 3))
        assertEquals("3 tins", scaled(amount = "1,5 tins", from = 2, to = 4))
    }

    @Test
    fun oddAmountsBecomeSomethingYouCanMeasure() {
        assertEquals("133 g", scaled(amount = "400 g", from = 6, to = 2))
        assertEquals("0.25 tsp", scaled(amount = "0.5 tsp", from = 8, to = 1))
    }

    @Test
    fun rangesAndFractionsScaleAsAWhole() {
        assertEquals("4-6 cloves", scaled(amount = "2-3 cloves", from = 2, to = 4))
        assertEquals("3 cups", scaled(amount = "1 1/2 cups", from = 2, to = 4))
        assertEquals("1 cup", scaled(amount = "1/2 cup", from = 2, to = 4))
        assertEquals("4 x 400 g tins", scaled(amount = "2 x 400 g tins", from = 2, to = 4))
    }

    @Test
    fun theSameThingTwiceIsBoughtOnce() {
        val oil = listOf(
            IngredientDomain(name = "Olive oil", amount = "2 tbsp"),
            IngredientDomain(name = "Rice"),
            IngredientDomain(name = "olive oil ", amount = "1 tbsp"),
        )
        assertEquals(
            listOf(
                IngredientDomain(name = "Olive oil", amount = "2 tbsp + 1 tbsp"),
                IngredientDomain(name = "Rice"),
            ),
            oil.merged(),
        )
    }

    @Test
    fun wordsStayAsTheCookWroteThem() {
        assertEquals("a handful", scaled(amount = "a handful", from = 4, to = 2))
        assertEquals("", scaled(amount = "", from = 4, to = 2))
        assertEquals("400 g", scaled(amount = "400 g", from = 0, to = 2))
    }

    @Test
    fun spellingAndSpacesDoNotMakeAnotherIngredient() {
        assertEquals(IngredientDomain(name = "Rice").key, IngredientDomain(name = " rice ").key)
    }

    private fun scaled(amount: String, from: Int, to: Int): String =
        IngredientDomain(name = "Rice", amount = amount).scaled(from = from, to = to).amount
}
