package com.eyther.lumbridge.features.tasks.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarUi
import kotlinx.collections.immutable.ImmutableList

/**
 * The household's plan from the chosen day on.
 *
 * @param days The chosen day, whatever it holds, and then every later one with a chore or a bill.
 * A dinner by itself does not make a day worth listing. Each chore appears once.
 * @param hasChores Whether anything is left to do at all, also between today and the chosen day.
 */
@Immutable
data class PlanUi(
    val calendar: CalendarUi,
    val overdue: ImmutableList<PlanItemUi.Row>,
    val days: ImmutableList<PlanGroupUi>,
    val anytime: ImmutableList<PlanItemUi.Row>,
    val hasChores: Boolean,
) {
    val empty: Boolean = !hasChores && days.all { it.empty }
}
