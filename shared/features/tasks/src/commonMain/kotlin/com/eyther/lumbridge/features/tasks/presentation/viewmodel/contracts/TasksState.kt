package com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.domain.todayIso
import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.components.calendar.calendarDates
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_confirm
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_message
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_recurring_message
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_title
import com.eyther.lumbridge.features.tasks.generated.resources.task_removed
import com.eyther.lumbridge.features.tasks.generated.resources.task_undo
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_delete_done_title
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_delete_message
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_delete_recurring_message
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_delete_title
import com.eyther.lumbridge.features.tasks.generated.resources.ui_cancel
import com.eyther.lumbridge.features.tasks.presentation.mapper.planUi
import com.eyther.lumbridge.features.tasks.presentation.mapper.toDateUi
import com.eyther.lumbridge.features.tasks.presentation.mapper.toPlanItems
import com.eyther.lumbridge.features.tasks.presentation.mapper.weekAhead
import com.eyther.lumbridge.features.tasks.presentation.model.PlanUi
import com.eyther.lumbridge.features.tasks.presentation.model.TaskRowUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * @param members Current household members, in the order turns go round.
 * @param personId Whose chores are on show; null for everyone's, those nobody has included.
 * @param selectedDay The day whose plans are listed; [anchorDay] is what the calendar shows.
 * @param dinnerBook The dinners planned within [planDates]; empty until Plan is on show.
 * @param bills The repeating expenses still recorded, soonest first.
 * @param assigningTask The task whose people are being changed, with the draft choice.
 * @param editingTask The task the form is editing; null while it adds a new one.
 * @param deletingTasks What the open confirmation would delete, as it was when it was asked.
 * @param hiddenIds Swiped away: gone from the lists before the server deletes them. One that could
 * not be deleted comes back.
 * @param undoTaskId The swiped chore that can still come back.
 * @param selecting Whether rows are being chosen rather than ticked; [selectedIds] may hold more
 * than is still on show, [selectedTasks] does not.
 */
data class TasksState(
    val items: List<TaskDomain> = emptyList(),
    val userId: String = "",
    val members: List<MemberDomain> = emptyList(),
    val personId: String? = null,
    val dinnerBook: DinnerBookDomain = DinnerBookDomain(),
    val bills: List<RecurringExpenseDomain> = emptyList(),
    val currency: String = "EUR",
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
    val deletingTasks: List<TaskDomain> = emptyList(),
    val hiddenIds: PersistentSet<String> = persistentSetOf(),
    val undoTaskId: String? = null,
    val selecting: Boolean = false,
    val selectedIds: PersistentSet<String> = persistentSetOf(),
    val completingSelection: Boolean = false,
    val selectionError: TextResource? = null,
    val deleteError: TextResource? = null,
    val successMessage: TextResource? = null,
    val loading: Boolean = true,
    val title: String = "",
    val chosenDate: LocalDate? = null,
    val time: LocalTime = LocalTime(hour = 18, minute = 0),
    val recurrence: TaskRecurrenceDomain = TaskRecurrenceDomain.NONE,
    val hasDueDate: Boolean = false,
    val notificationEnabled: Boolean = false,
    val showCompleted: Boolean = false,
    val showAdd: Boolean = false,
    val busy: Boolean = false,
    val error: TextResource? = null,
    val loadError: TextResource? = null,
    val formError: TextResource? = null,
    val formNotice: TextResource? = null,
) {
    // The day the form is on: the chosen one, or today.
    val date: LocalDate = chosenDate ?: LocalDate.parse(today)

    val deleteConfirmation: DestructiveConfirmationUi? = if (deletingTasks.isEmpty()) {
        null
    } else {
        DestructiveConfirmationUi(
            title = deleteTitle(),
            message = deleteMessage(),
            confirmText = TextResource.Resource(Res.string.task_delete_confirm),
            cancelText = TextResource.Resource(Res.string.ui_cancel),
        )
    }
    val deleting: Boolean = deletingTasks.any { it.id in removingIds }

    val undoMessage: TextResource? = if (undoTaskId != null) {
        TextResource.Resource(Res.string.task_removed)
    } else {
        null
    }
    val undoAction: TextResource? = undoMessage?.let {
        TextResource.Resource(Res.string.task_undo)
    }

    val orderedTasks: List<TaskDomain> = items
        .filterNot { it.id in hiddenIds }
        .sortedWith(
            compareBy<TaskDomain> { it.completed }
                .thenBy { it.dueAt == null }
                .thenBy { it.dueAt }
                .thenBy { it.id },
        )

    // People are worth showing once someone else shares the household.
    val showsPeople: Boolean = members.size > 1

    // Who the plan can be narrowed to, you first.
    val people: ImmutableList<MemberDomain> = if (showsPeople) {
        members.sortedByDescending { it.id == userId }.toImmutableList()
    } else {
        persistentListOf()
    }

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

    // The latest first, because only the first few show until the rest is asked for.
    private val completedRows: List<TaskRowUi> = rows
        .filter { it.task.completed && it.isFor(personId) }
        .sortedByDescending { it.task.dueAt }
    val doneCount: Int = completedRows.size
    val hidesDone: Boolean = doneCount > DONE_PREVIEW
    val doneRows: ImmutableList<TaskRowUi> = completedRows
        .take(if (showCompleted) doneCount else DONE_PREVIEW)
        .toImmutableList()

    // Clearing takes the ones not unfolded too. It never ends something that repeats.
    val clearableTasks: List<TaskDomain> = completedRows
        .map { it.task }
        .filter { it.recurrence == TaskRecurrenceDomain.NONE }

    // Only what is on show can be chosen. Later repeats are not chores to act on.
    private val selectableTasks: List<TaskDomain> = rows
        .filter { !it.task.completed && it.isFor(personId) }
        .plus(doneRows)
        .map { it.task }
    val selectableIds: PersistentSet<String> = selectableTasks.map { it.id }.toPersistentSet()
    val selectedTasks: List<TaskDomain> = if (selecting) {
        selectableTasks.filter { it.id in selectedIds }
    } else {
        emptyList()
    }
    val allSelected: Boolean = selectedTasks.isNotEmpty() &&
        selectedTasks.size == selectableTasks.size
    val canCompleteSelection: Boolean = selectedTasks.any { !it.completed }
    val selectionBusy: Boolean = completingSelection || deleting

    // The days dinners are asked for: those the calendar shows, the chosen one and the week ahead.
    private val shownDates = calendarDates(anchor = anchorDay, expanded = monthOpen)
    private val weekAhead = LocalDate.parse(today).weekAhead()
    private val firstDate = minOf(shownDates.first(), selectedDay, weekAhead.start)
    private val lastDate = maxOf(shownDates.last(), selectedDay, weekAhead.endInclusive)
    val planDates: ClosedRange<LocalDate> = firstDate..lastDate

    val plan: PlanUi = planUi(
        chores = rows.filterNot { it.task.completed },
        dinners = dinnerBook.toPlanItems(
            members = members,
            userId = userId,
            today = LocalDate.parse(today),
        ),
        bills = bills.flatMap {
            it.toPlanItems(
                until = planDates.endInclusive,
                today = LocalDate.parse(today),
                currency = currency,
            )
        },
        personId = personId,
        members = members,
        userId = userId,
        timeZone = timeZone,
        today = LocalDate.parse(today),
        selected = selectedDay,
        anchor = anchorDay,
        monthOpen = monthOpen,
    )
    val showsReturnToToday: Boolean = selectedDay != LocalDate.parse(today) ||
        !plan.calendar.showsToday
    val displayError: TextResource? = error ?: loadError
    val showEmpty: Boolean = plan.empty &&
        !loading &&
        !refreshing &&
        displayError == null

    private fun deleteTitle(): TextResource =
        if (deletingTasks.size == 1) TextResource.Resource(Res.string.task_delete_title)
        else
            TextResource.Plural(
                res = if (deletingTasks.all { it.completed }) {
                    Res.plurals.tasks_delete_done_title
                } else {
                    Res.plurals.tasks_delete_title
                },
                quantity = deletingTasks.size,
                args = listOf(deletingTasks.size),
            )

    private fun deleteMessage(): TextResource {
        val repeats = deletingTasks.any { it.recurrence != TaskRecurrenceDomain.NONE }
        if (deletingTasks.size > 1)
            return TextResource.Resource(
                if (repeats) Res.string.tasks_delete_recurring_message
                else Res.string.tasks_delete_message,
            )
        return TextResource.Resource(
            if (repeats) Res.string.task_delete_recurring_message
            else Res.string.task_delete_message,
            args = deletingTasks.map { it.title },
        )
    }

    private companion object {
        const val DONE_PREVIEW = 3
    }
}
