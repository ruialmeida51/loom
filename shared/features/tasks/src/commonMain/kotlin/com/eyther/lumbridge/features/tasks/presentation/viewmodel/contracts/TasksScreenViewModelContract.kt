package com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

abstract class TasksScreenViewModelContract : LoomViewModel() {

    abstract val state: StateFlow<TasksState>

    abstract fun onRefresh()

    /** Plan itself is on show, so its dinners and bills load; Home only adds chores. */
    abstract fun onPlanShown()

    abstract fun onAddRequested()

    abstract fun onFormClosed()

    abstract fun onTitleChanged(value: String)

    abstract fun onDateChanged(value: LocalDate)

    /** Whoever does it is told at this time on the day; null for no reminder. */
    abstract fun onReminderChanged(time: LocalTime?)

    abstract fun onRecurrenceChanged(value: TaskRecurrenceDomain)

    abstract fun onDueDateEnabledChanged(value: Boolean)

    abstract fun onShowAllDoneChanged(value: Boolean)

    abstract fun onDismissError()

    /** Whose job the new task is; null for anyone. */
    abstract fun onAssigneeChanged(id: String?)

    abstract fun onTakesTurnsChanged(value: Boolean)

    /** Shows only what this person does, or what everyone does when [id] is null. */
    abstract fun onPersonSelected(id: String?)

    abstract fun onDaySelected(value: LocalDate)

    /** Looks at the week, or the open month, before or after the one on show. */
    abstract fun onCalendarMoved(forward: Boolean)

    abstract fun onMonthToggled()

    abstract fun onReturnToToday()

    /** Opens the form on [task], filled in with what it is now. */
    abstract fun onEditRequested(task: TaskDomain)

    abstract fun onSaveTask()

    /** Ticks, or reopens, the chore the form is on and closes the form. */
    abstract fun onEditedTaskCompleted()

    /** Starts choosing several chores with the one the form is on. */
    abstract fun onEditedTaskSelected()

    /** Asks before deleting the chore the form is on. */
    abstract fun onEditedTaskRemoved()

    abstract fun onCompleteTask(item: TaskDomain)

    abstract fun onRemoveTask(id: String)

    abstract fun onRemoveTaskCancelled()

    abstract fun onRemoveTaskConfirmed()

    abstract fun onFeedbackDismissed()

    /** Starts choosing several chores, beginning with this one or, when [id] is null, with none. */
    abstract fun onSelectionStarted(id: String?)

    abstract fun onSelectionToggled(id: String)

    /** Chooses every chore on show, or none when they all are. */
    abstract fun onSelectAllToggled()

    abstract fun onSelectionClosed()

    abstract fun onSelectionCompleted()

    /** Asks before deleting everything chosen. */
    abstract fun onSelectionRemoved()

    /** Asks before deleting the finished chores of whoever's plan is on show. */
    abstract fun onDoneCleared()
}
