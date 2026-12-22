package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable

/** One thing coming up at home, whatever feature it belongs to. */
@Immutable
sealed interface HomeNextUi {
    val key: String
    val daysFromToday: Int

    /** @param mine Whether it is the current user's turn. */
    @Immutable
    data class Chore(
        val task: HomeTaskUi,
        val mine: Boolean,
        override val daysFromToday: Int,
    ) : HomeNextUi {
        override val key: String = "chore-${task.id}"
    }

    @Immutable
    data class Bill(
        val id: String,
        val title: String,
        val amount: String,
        override val daysFromToday: Int,
    ) : HomeNextUi {
        override val key: String = "bill-$id"
    }
}
