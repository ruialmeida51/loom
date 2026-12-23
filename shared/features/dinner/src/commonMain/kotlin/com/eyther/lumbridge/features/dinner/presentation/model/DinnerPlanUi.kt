package com.eyther.lumbridge.features.dinner.presentation.model

import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import kotlinx.datetime.LocalDate

/**
 * A day being planned.
 *
 * @param choosesDay Whether the day is still open, as when planning starts from a meal.
 * @param kind Null leaves the day empty.
 */
data class DinnerPlanUi(
    val day: LocalDate,
    val cookId: String,
    val choosesDay: Boolean = false,
    val kind: DinnerKindDomain? = DinnerKindDomain.MEAL,
    val mealKey: String? = null,
    val title: String = "",
) {
    val complete: Boolean = kind != DinnerKindDomain.MEAL || mealKey != null
}
