package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

/**
 * The next few dated things at home, soonest first.
 *
 * @param dueToday What is due today or late, with tonight's dinner after the chores.
 */
@Immutable
data class HomeNextUi(
    val dueToday: ImmutableList<HomeNextRowUi>,
    val comingUp: ImmutableList<HomeNextRowUi>,
)
