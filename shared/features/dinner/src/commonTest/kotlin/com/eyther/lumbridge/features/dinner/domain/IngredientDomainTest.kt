package com.eyther.lumbridge.features.dinner.domain

import androidx.compose.runtime.key
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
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
