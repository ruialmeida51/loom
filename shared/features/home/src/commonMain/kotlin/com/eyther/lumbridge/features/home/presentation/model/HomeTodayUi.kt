package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

/**
 * What the Today card shows.
 *
 * @param tasks The first few tasks due today or overdue.
 * @param dueCount Everything due today or overdue, including what does not fit.
 * @param tomorrow The first task due tomorrow, a glance at what comes next.
 * @param moreTomorrow How many more are due tomorrow.
 */
@Immutable
data class HomeTodayUi(
    val tasks: ImmutableList<HomeTaskUi>,
    val dueCount: Int,
    val tomorrow: HomeTaskUi?,
    val moreTomorrow: Int,
) {
    val moreCount: Int = dueCount - tasks.size
}
