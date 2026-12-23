package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.features.household.domain.model.MemberDomain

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

    /**
     * @param cook Null when they have left the home since.
     * @param mine Whether the current user cooks.
     */
    @Immutable
    data class Dinner(
        val title: String,
        val cook: MemberDomain?,
        val mine: Boolean,
    ) : HomeNextUi {
        override val daysFromToday: Int = 0
    }

    @Immutable
    data class Bill(
        val title: String,
        val amount: String,
        override val daysFromToday: Int,
    ) : HomeNextUi
}
