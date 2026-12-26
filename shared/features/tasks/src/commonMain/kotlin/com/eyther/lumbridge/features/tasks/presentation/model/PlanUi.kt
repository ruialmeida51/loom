package com.eyther.lumbridge.features.tasks.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarUi
import kotlinx.collections.immutable.ImmutableList

/**
 * The household's plan around one chosen day.
 *
 * @param onDay What happens on the chosen day, repeating chores that come back then included.
 * @param comingUp Every other dated chore from today on, and the dinners and bills of the week
 * ahead and of the days the calendar shows, each thing once.
 */
@Immutable
data class PlanUi(
    val calendar: CalendarUi,
    val overdue: ImmutableList<PlanItemUi>,
    val onDay: ImmutableList<PlanItemUi>,
    val comingUp: ImmutableList<PlanItemUi>,
    val anytime: ImmutableList<PlanItemUi>,
) {
    val empty: Boolean = overdue.isEmpty() &&
        onDay.isEmpty() &&
        comingUp.isEmpty() &&
        anytime.isEmpty()
}
