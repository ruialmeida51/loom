package com.eyther.lumbridge.features.tasks.presentation.model

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarUi
import kotlinx.collections.immutable.ImmutableList

/**
 * The household's plan from the chosen day on.
 *
 * @param days The chosen day, whatever it holds, and then every later one with a chore or a bill.
 * A dinner by itself does not make a day worth listing. Each chore appears once.
 */
@Immutable
data class PlanUi(
    val calendar: CalendarUi,
    val overdue: ImmutableList<PlanItemUi.Row>,
    val days: ImmutableList<PlanGroupUi>,
    val anytime: ImmutableList<PlanItemUi.Row>,
) {
    val empty: Boolean = overdue.isEmpty() && days.all { it.empty } && anytime.isEmpty()
}
