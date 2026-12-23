package com.eyther.lumbridge.features.dinner.domain.model

import kotlinx.datetime.LocalDate

/**
 * What happens at dinner time on one day.
 *
 * @param kind Null clears the day.
 * @param title What the meal was called, or what the leftovers or the trip are.
 */
data class DinnerDayDomain(
    val day: LocalDate,
    val kind: DinnerKindDomain?,
    val mealId: String? = null,
    val starterKey: String? = null,
    val title: String = "",
    val cookId: String? = null,
) {
    companion object {
        const val MAX_TITLE_LENGTH = 80

        fun of(day: LocalDate, meal: MealDomain, cookId: String): DinnerDayDomain =
            DinnerDayDomain(
                day = day,
                kind = DinnerKindDomain.MEAL,
                mealId = if (meal.version == 0L) null else meal.id,
                starterKey = meal.starterKey,
                title = meal.name,
                cookId = cookId,
            )
    }
}
