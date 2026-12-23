package com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.domain.todayIso
import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_confirm
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_message
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_recurring_message
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_title
import com.eyther.lumbridge.features.tasks.generated.resources.ui_cancel
import com.eyther.lumbridge.features.tasks.presentation.mapper.planUi
import com.eyther.lumbridge.features.tasks.presentation.mapper.toDateUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanKindUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanUi
import com.eyther.lumbridge.features.tasks.presentation.model.TaskRowUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * @param members Current household members, in the order turns go round.
 * @param bills The everyday account's repeating bills, soonest first.
 * @param selectedDay The day whose plans are listed; [anchorDay] is what the calendar shows.
 * @param assigningTask The task whose people are being changed, with the draft choice.
 * @param editingTask The task the form is editing; null while it adds a new one.
 */
data class TasksState(
    val items: List<TaskDomain> = emptyList(),
    val userId: String = "",
    val members: List<MemberDomain> = emptyList(),
    val bills: List<RecurringExpenseDomain> = emptyList(),
    val currency: String = "EUR",
    val kind: PlanKindUi = PlanKindUi.ALL,
    val onlyMine: Boolean = false,
    val assigneeId: String? = null,
    val takesTurns: Boolean = false,
    val assigningTask: TaskDomain? = null,
    val editingTask: TaskDomain? = null,
    val assignDraftId: String? = null,
    val assignDraftTurns: Boolean = false,
    val assigning: Boolean = false,
    val timeZone: String = "UTC",
    val today: String = todayIso(),
    val selectedDay: LocalDate = LocalDate.parse(today),
    val anchorDay: LocalDate = selectedDay,
    val monthOpen: Boolean = false,
    val refreshing: Boolean = false,
    val notificationPrimeRequest: Int = 0,
    val completingIds: PersistentSet<String> = persistentSetOf(),
    val removingIds: PersistentSet<String> = persistentSetOf(),
    val deletingTask: TaskDomain? = null,
    val deleteError: TextResource? = null,
    val successMessage: TextResource? = null,
    val loading: Boolean = true,
    val title: String = "",
    val date: LocalDate = LocalDate.parse(todayIso()),
    val time: LocalTime = LocalTime(hour = 18, minute = 0),
    val recurrence: TaskRecurrenceDomain = TaskRecurrenceDomain.NONE,
    val hasDueDate: Boolean = false,
    val notificationEnabled: Boolean = false,
    val showCompleted: Boolean = false,
    val showAdd: Boolean = false,
    val busy: Boolean = false,
    val error: TextResource? = null,
    val loadError: TextResource? = null,
    val billsLoaded: Boolean = false,
    val billsError: TextResource? = null,
    val formError: TextResource? = null,
) {

    val deleteConfirmation: DestructiveConfirmationUi? = deletingTask?.let { task ->
        DestructiveConfirmationUi(
            title = TextResource.Resource(Res.string.task_delete_title),
            message = TextResource.Resource(
                if (task.recurrence == TaskRecurrenceDomain.NONE) Res.string.task_delete_message
                else Res.string.task_delete_recurring_message,
                args = listOf(task.title),
            ),
            confirmText = TextResource.Resource(Res.string.task_delete_confirm),
            cancelText = TextResource.Resource(Res.string.ui_cancel),
        )
    }
    val deleting: Boolean = deletingTask?.id in removingIds

    val orderedTasks: List<TaskDomain> = items.sortedWith(
        compareBy<TaskDomain> { it.completed }
            .thenBy { it.dueAt == null }
            .thenBy { it.dueAt }
            .thenBy { it.id },
    )

    // People are worth showing once someone else shares the household.
    val showsPeople: Boolean = members.size > 1

    private val activeIds = members.map { it.id }.toSet()
    private val rows: List<TaskRowUi> = orderedTasks.map { task ->
        val assignee = members.firstOrNull { it.id == task.assigneeId }
        TaskRowUi(
            task = task,
            date = task.toDateUi(today = LocalDate.parse(today), timeZone = timeZone),
            assignee = assignee,
            assigneeMissing = task.assigneeId != null && assignee == null,
            next = task
                .nextAssignee(activeIds)
                ?.let { id -> members.firstOrNull { it.id == id } },
            isMine = task.assigneeId == userId,
        )
    }

    // The add form says who takes turns: everyone, starting with the chosen person.
    val canTakeTurns: Boolean = assigneeId != null && recurrence != TaskRecurrenceDomain.NONE
    val assignCanTakeTurns: Boolean = assignDraftId != null &&
        assigningTask?.recurrence != TaskRecurrenceDomain.NONE

    // With no bills there is only one kind of thing to show, and nothing to choose.
    val showsKinds: Boolean = bills.isNotEmpty()
    val shownKind: PlanKindUi = if (showsKinds) kind else PlanKindUi.ALL
    private val shownChores = if (shownKind == PlanKindUi.BILLS) emptyList() else rows
    private val shownBills = if (shownKind == PlanKindUi.CHORES) emptyList() else bills
    val completedRows: ImmutableList<TaskRowUi> = shownChores
        .filter { it.task.completed && (!onlyMine || it.isMine) }
        .toImmutableList()
    val plan: PlanUi = planUi(
        chores = shownChores.filterNot { it.task.completed },
        bills = shownBills,
        onlyMine = onlyMine,
        members = members,
        userId = userId,
        currency = currency,
        timeZone = timeZone,
        today = LocalDate.parse(today),
        selected = selectedDay,
        anchor = anchorDay,
        monthOpen = monthOpen,
    )
    val showsReturnToToday: Boolean = selectedDay != LocalDate.parse(today) ||
        !plan.calendar.showsToday
    val displayError: TextResource? = error
        ?: loadError
        // Chores are still useful without the bills; an empty plan has to say why it is empty.
        ?: if (plan.empty) billsError else null
    val showEmpty: Boolean = plan.empty &&
        !loading &&
        !refreshing &&
        billsLoaded &&
        displayError == null
}
