package com.eyther.lumbridge.features.dinner.domain

import androidx.compose.foundation.layout.size
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

class DinnerBookDomainTest {
    private val today = LocalDate(year = 2026, month = 12, day = 23)
    private val meals = listOf("curry", "pasta", "tacos").map { name ->
        MealDomain(id = name, name = name, starterKey = name)
    }

    @Test
    fun onlyDinnersWhoseDayHasPassedCountAsCooked() {
        val book = DinnerBookDomain(
            meals = meals,
            days = listOf(
                planned(daysFromToday = -30, key = "curry"),
                planned(daysFromToday = -2, key = "curry"),
                planned(daysFromToday = 0, key = "curry"),
                planned(daysFromToday = -3, key = "pasta"),
            ),
        )

        val cooked = book.timesCooked(meal = meals.first(), today = today)

        assertEquals(listOf(-2, -30), cooked.map { today.daysUntil(it.day) })
    }

    @Test
    fun changingAStartingMealKeepsItsPast() {
        val own = MealDomain(id = "own", name = "Our curry", starterKey = "curry", version = 2)
        val book = DinnerBookDomain(
            meals = listOf(own),
            days = listOf(planned(daysFromToday = -2, key = "curry")),
        )

        assertEquals(1, book.timesCooked(meal = own, today = today).size)
        assertEquals("Our curry", book.mealOn(day = book.days.single())?.name)
    }

    @Test
    fun whatWasEatenLatelyIsSuggestedLastAndTheOrderHoldsAllDay() {
        val book = DinnerBookDomain(
            meals = meals,
            days = listOf(planned(daysFromToday = -2, key = "pasta")),
        )

        val names = book.suggestions(today = today).map { it.name }

        assertEquals("pasta", names.last())
        assertEquals(names, book.suggestions(today = today).map { it.name })
    }

    @Test
    fun fillingTheWeekSharesTheCookingAndNeverRepeatsAMeal() {
        val book = DinnerBookDomain(
            meals = meals,
            days = listOf(planned(daysFromToday = -1, key = "pasta", cook = "you")),
        )
        val dates = (1..3).map { today.plus(it, DateTimeUnit.DAY) }

        val plan = book.fill(dates = dates, cooks = listOf("you", "alex"), today = today)

        assertEquals(dates, plan.map { it.day })
        assertEquals(3, plan.map { it.title }.toSet().size)
        // You cooked yesterday, so Alex takes more of the days to come.
        assertEquals(2, plan.count { it.cookId == "alex" })
    }

    @Test
    fun fillingStopsWhenThereAreNoMoreMealsOrNobodyToCook() {
        val book = DinnerBookDomain(meals = meals.take(1))
        val dates = (0..2).map { today.plus(it, DateTimeUnit.DAY) }

        assertEquals(1, book.fill(dates = dates, cooks = listOf("you"), today = today).size)
        assertTrue(book.fill(dates = dates, cooks = emptyList(), today = today).isEmpty())
    }

    @Test
    fun aMealNobodyChangedIsPlannedByItsKey() {
        val starter = DinnerDayDomain.of(day = today, meal = meals.first(), cookId = "you")
        val own = DinnerDayDomain.of(
            day = today,
            meal = meals.first().copy(version = 1),
            cookId = "you",
        )

        assertEquals(null, starter.mealId)
        assertEquals("curry", own.mealId)
    }

    private fun planned(daysFromToday: Int, key: String, cook: String = "sam") =
        DinnerDayDomain(
            day = today.plus(daysFromToday, DateTimeUnit.DAY),
            kind = DinnerKindDomain.MEAL,
            starterKey = key,
            title = key,
            cookId = cook,
        )
}
