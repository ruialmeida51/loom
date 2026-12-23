package com.eyther.lumbridge.features.dinner.domain.model

import kotlin.random.Random
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** Every meal the home can cook, by name, with what is planned and what was eaten before. */
data class DinnerBookDomain(
    val meals: List<MealDomain> = emptyList(),
    val days: List<DinnerDayDomain> = emptyList(),
) {
    private val mealsById: Map<String, MealDomain> = meals.associateBy { it.id }
    private val mealsByKey: Map<String, MealDomain> = meals.associateBy { it.key }
    private val daysByDate: Map<LocalDate, DinnerDayDomain> = days.associateBy { it.day }

    private val daysByMeal: Map<String?, List<DinnerDayDomain>> = days
        .filter { it.kind == DinnerKindDomain.MEAL }
        .sortedByDescending { it.day }
        .groupBy { mealOn(day = it)?.key }

    fun meal(key: String): MealDomain? = mealsByKey[key]

    /** Null for a meal deleted since; the day still knows what it was called. */
    fun mealOn(day: DinnerDayDomain): MealDomain? =
        day.mealId?.let { mealsById[it] } ?: day.starterKey?.let { mealsByKey[it] }

    fun day(date: LocalDate): DinnerDayDomain? = daysByDate[date]

    /** What a planned day is called, by the name its meal has now. */
    fun nameOf(day: DinnerDayDomain): String = mealOn(day = day)?.name ?: day.title

    /** Planned dinners whose day has passed count as cooked. Newest first. */
    fun cookedOn(meal: MealDomain, today: LocalDate): List<DinnerDayDomain> =
        daysByMeal[meal.key].orEmpty().filter { it.day < today }

    /**
     * What to propose for [today], best first. The order is a shuffle that stays put all day, with
     * anything eaten lately or already planned at the end.
     */
    fun suggestions(today: LocalDate): List<MealDomain> {
        val recent = days
            .filter { it.day >= today.minus(LATELY_DAYS, DateTimeUnit.DAY) }
            .mapNotNull { mealOn(day = it)?.key }
            .toSet()
        return meals
            .shuffled(Random(today.toEpochDays()))
            .sortedBy { it.key in recent }
    }

    /** Plans [dates] with different meals, giving each to whoever cooks least that week. */
    fun fill(dates: List<LocalDate>, cooks: List<String>, today: LocalDate): List<DinnerDayDomain> {
        if (cooks.isEmpty()) return emptyList()
        val first = dates.minOrNull() ?: return emptyList()
        val turns = cooks
            .associateWith { cook ->
                days.count {
                    it.cookId == cook && it.day >= first.minus(1, DateTimeUnit.WEEK)
                }
            }
            .toMutableMap()
        return dates.sorted().zip(suggestions(today = today)) { date, meal ->
            val cook = cooks.minBy { turns.getValue(it) }
            turns[cook] = turns.getValue(cook) + 1
            DinnerDayDomain.of(day = date, meal = meal, cookId = cook)
        }
    }

    private companion object {
        const val LATELY_DAYS = 14
    }
}
