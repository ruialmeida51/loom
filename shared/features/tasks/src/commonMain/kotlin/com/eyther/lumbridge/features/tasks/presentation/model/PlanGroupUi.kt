package com.eyther.lumbridge.features.tasks.presentation.model

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

/** A day of the plan: its dinner and bills, there to be read, and the chores to do. */
@Immutable
data class PlanGroupUi(
    val day: PlanDayUi,
    val glances: ImmutableList<PlanItemUi.Glance>,
    val chores: ImmutableList<PlanItemUi.Row>,
) {
    val empty: Boolean = glances.isEmpty() && chores.isEmpty()
}
