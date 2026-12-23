package com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.presentation.model.PlanKindUi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

abstract class TasksScreenViewModelContract : LoomViewModel() {

    abstract val state: StateFlow<TasksState>

    abstract fun onRefresh()

    abstract fun onAddSheetVisibilityChanged(value: Boolean)

    abstract fun onTitleChanged(value: String)

    abstract fun onDateChanged(value: LocalDate)

    abstract fun onTimeChanged(value: LocalTime)

    abstract fun onRecurrenceChanged(value: TaskRecurrenceDomain)

    abstract fun onDueDateEnabledChanged(value: Boolean)

    abstract fun onNotificationEnabledChanged(value: Boolean)

    abstract fun onCompletedVisibilityChanged(value: Boolean)

    abstract fun onDismissError()

    /** Whose job the new task is; null for anyone. */
    abstract fun onAssigneeChanged(id: String?)

    abstract fun onTakesTurnsChanged(value: Boolean)

    abstract fun onKindChanged(value: PlanKindUi)

    abstract fun onOnlyMineChanged(value: Boolean)

    abstract fun onDaySelected(value: LocalDate)

    /** Looks at the week, or the open month, before or after the one on show. */
    abstract fun onCalendarMoved(forward: Boolean)

    abstract fun onMonthToggled()

    abstract fun onReturnToToday()

    /** Opens the Who sheet for an existing task. */
    abstract fun onAssignRequested(task: TaskDomain)

    abstract fun onAssignDraftChanged(id: String?)

    abstract fun onAssignDraftTurnsChanged(value: Boolean)

    abstract fun onAssignConfirmed()

    abstract fun onAssignDismissed()

    /** Opens the form on [task], filled in with what it is now. */
    abstract fun onEditRequested(task: TaskDomain)

    abstract fun onSaveTask()

    abstract fun onCompleteTask(item: TaskDomain)

    abstract fun onRemoveTask(id: String)

    abstract fun onRemoveTaskCancelled()

    abstract fun onRemoveTaskConfirmed()
}
