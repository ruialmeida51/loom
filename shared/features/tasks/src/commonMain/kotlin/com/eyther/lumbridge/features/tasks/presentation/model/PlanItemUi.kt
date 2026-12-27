package com.eyther.lumbridge.features.tasks.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain

/** One thing in the plan. [day] is null for a chore that can be done any time. */
@Immutable
sealed interface PlanItemUi : PersonalUi {
    val key: String
    val day: PlanDayUi?

    /** A row of the day's card. */
    @Immutable
    sealed interface Row : PlanItemUi

    /** What another page plans for a day, there to be read. */
    @Immutable
    sealed interface Glance : PlanItemUi {
        override val day: PlanDayUi
    }

    @Immutable
    data class Chore(val row: TaskRowUi) : Row {
        override val key: String = "chore-${row.task.id}"
        override val personId: String? = row.personId
        override val day: PlanDayUi? = row.date?.let {
            PlanDayUi(date = it.date, daysFromToday = it.daysFromToday)
        }
    }

    /**
     * A chore coming back on a later day. It cannot be ticked: the current one comes first.
     *
     * @param assignee Whose turn it is by then; null when anyone can do it.
     */
    @Immutable
    data class Repeat(
        val taskId: String,
        val title: String,
        val recurrence: TaskRecurrenceDomain,
        val assignee: MemberDomain?,
        val isMine: Boolean,
        override val day: PlanDayUi,
    ) : Row {
        override val key: String = "repeat-$taskId-${day.date}"
        override val personId: String? = assignee?.id
    }

    /**
     * What is planned for dinner.
     *
     * @param cook Null when nobody cooks, or whoever did has left the home since.
     */
    @Immutable
    data class Dinner(
        val planned: DinnerDayDomain,
        val cook: MemberDomain?,
        val isMine: Boolean,
        override val day: PlanDayUi,
    ) : Glance {
        override val key: String = "dinner-${day.date}"
        override val personId: String? = planned.cookId
    }

    /** A repeating expense on a day it is due. It is the whole home's. */
    @Immutable
    data class Bill(
        val billId: String,
        val title: String,
        val amount: String,
        override val day: PlanDayUi,
    ) : Glance {
        override val key: String = "bill-$billId-${day.date}"
        override val personId: String? = null
    }
}
