package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable

/** One thing coming up at home, whatever feature it belongs to. */
@Immutable
sealed interface HomeNextUi {
    val daysFromToday: Int

    /**
     * @param mine Whether it is the current user's turn.
     * @param takesTurns Whether it passes from one person to the next.
     */
    @Immutable
    data class Chore(
        val task: HomeTaskUi,
        val mine: Boolean,
        val takesTurns: Boolean,
        override val daysFromToday: Int,
    ) : HomeNextUi

    @Immutable
    data class Bill(
        val title: String,
        val amount: String,
        override val daysFromToday: Int,
    ) : HomeNextUi
}
