package com.eyther.lumbridge.features.tasks.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarMarkUi
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain

/** One row of the plan. [day] is null for a chore that can be done any time. */
@Immutable
sealed interface PlanItemUi {
    val key: String
    val day: PlanDayUi?
    val mark: CalendarMarkUi

    @Immutable
    data class Chore(val row: TaskRowUi) : PlanItemUi {
        override val key: String = "chore-${row.task.id}"
        override val mark: CalendarMarkUi = choreMark(
            assigneeId = row.assignee?.id,
            isMine = row.isMine,
        )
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
    ) : PlanItemUi {
        override val key: String = "repeat-$taskId-${day.date}"
        override val mark: CalendarMarkUi = choreMark(assigneeId = assignee?.id, isMine = isMine)
    }

    /** @param payer Who pays it; null once they have left the household. */
    @Immutable
    data class Bill(
        val id: String,
        val title: String,
        val amount: String,
        val payer: MemberDomain?,
        val paidByYou: Boolean,
        override val day: PlanDayUi,
    ) : PlanItemUi {
        override val key: String = "bill-$id-${day.date}"
        override val mark: CalendarMarkUi = CalendarMarkUi.Kind(LoomTone.SKY)
    }
}

/** Your chores, and those anyone can do, are the app's green; the others are their person's. */
private fun choreMark(assigneeId: String?, isMine: Boolean): CalendarMarkUi =
    if (assigneeId == null || isMine) CalendarMarkUi.Kind(LoomTone.MINT)
    else CalendarMarkUi.Person(assigneeId)
