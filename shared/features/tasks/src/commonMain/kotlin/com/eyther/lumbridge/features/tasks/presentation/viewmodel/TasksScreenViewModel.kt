package com.eyther.lumbridge.features.tasks.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.todayIso
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.calendar.calendarDates
import com.eyther.lumbridge.core.presentation.components.calendar.calendarStep
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ACTION_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.viewmodel.SavedDraft
import com.eyther.lumbridge.core.viewmodel.lifecycle.launch
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetActiveBillsStreamUseCase
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.domain.usecase.AddTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.AssignTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.CompleteTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.GetTasksStreamUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.RemoveTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.UpdateTaskUseCase
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_added
import com.eyther.lumbridge.features.tasks.generated.resources.task_completed
import com.eyther.lumbridge.features.tasks.generated.resources.task_removed
import com.eyther.lumbridge.features.tasks.generated.resources.task_reopened
import com.eyther.lumbridge.features.tasks.generated.resources.task_updated
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_deleted
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_done
import com.eyther.lumbridge.features.tasks.presentation.mapper.toTasksTextResource
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksScreenViewModelContract
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksState
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable

private const val TAG = "TasksScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class TasksScreenViewModel(
    private val context: HouseholdContextDomain,
    private val getTasksStreamUseCase: GetTasksStreamUseCase,
    private val addTaskUseCase: AddTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val completeTaskUseCase: CompleteTaskUseCase,
    private val removeTaskUseCase: RemoveTaskUseCase,
    private val assignTaskUseCase: AssignTaskUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
    private val getActiveBillsStreamUseCase: GetActiveBillsStreamUseCase,
    private val logManager: LogManager,
    savedStateHandle: SavedStateHandle,
) : TasksScreenViewModelContract() {

    /** @param date The chosen day; null until there is one, when the form offers today. */
    @Serializable
    private data class InnerInputState(
        val title: String = "",
        val date: LocalDate? = null,
        val time: LocalTime = LocalTime(hour = 18, minute = 0),
        val recurrence: TaskRecurrenceDomain = TaskRecurrenceDomain.NONE,
        val hasDueDate: Boolean = false,
        val notificationEnabled: Boolean = false,
        val assigneeId: String? = null,
        val takesTurns: Boolean = false,
    )

    private val refreshRequests = MutableStateFlow(0)
    private val planShown = MutableStateFlow(false)
    private var feedbackJob: Job? = null
    private var undoExpiryJob: Job? = null

    // One id for every try, so a lost answer never adds the chore twice.
    private var formTaskId: String = newId()
    private val inputState = MutableStateFlow(InnerInputState())
    private val savedDraft = SavedDraft(
        savedStateHandle = savedStateHandle,
        serializer = InnerInputState.serializer(),
        linkedFields = listOf(
            setOf(
                InnerInputState::hasDueDate,
                InnerInputState::date,
                InnerInputState::time,
                InnerInputState::recurrence,
                InnerInputState::notificationEnabled,
            ),
            setOf(InnerInputState::assigneeId, InnerInputState::takesTurns),
        ),
        currentInput = { if (state.value.showAdd) inputState.value else null },
    )

    private val mutableState = MutableStateFlow(
        TasksState(
            timeZone = context.timeZone,
            today = todayIso(context.timeZone),
            userId = context.userId,
            currency = context.currency,
        ),
    )
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    title = input.title,
                    chosenDate = input.date,
                    time = input.time,
                    recurrence = input.recurrence,
                    hasDueDate = input.hasDueDate,
                    notificationEnabled = input.notificationEnabled,
                    assigneeId = input.assigneeId,
                    takesTurns = input.takesTurns,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            // Names are a nicety; a failure leaves tasks usable without them.
            refreshRequests
                .flatMapLatest { getMembersStreamUseCase(householdId = context.id) }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success -> withMembers(members = result.value)
                        is AppResult.Failure -> this
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getTasksStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .onEach { result -> result.getOrNull()?.let(::restoreForm) }
                .map { it to todayIso(context.timeZone) }
                .updateState(state) { (result, currentDate) ->
                    val current = withToday(currentDate)
                    when (result) {
                        is AppResult.Success ->
                            current.copy(
                                items = result.value,
                                loading = false,
                                refreshing = false,
                                loadError = null,
                            )
                        is AppResult.Failure ->
                            current.copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toTasksTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            // Dinners and bills are a glance at other pages; chores stand without them.
            planRequests()
                .combine(
                    state.map { it.planDates.loaded }.distinctUntilChanged(),
                ) { _, dates -> dates }
                .flatMapLatest { dates -> getDinnerBookStreamUseCase(dates = dates) }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success -> copy(
                            dinnerBook = result.value,
                        )
                        is AppResult.Failure -> this
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            planRequests()
                .flatMapLatest { getActiveBillsStreamUseCase(accountId = context.id) }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success -> copy(
                            bills = result.value,
                        )
                        is AppResult.Failure -> this
                    }
                }
        }

    override val state = mutableState.asStateFlow()

    /** Asks for Plan's own data once it is on show, and again with every refresh. */
    private fun planRequests(): Flow<Int> =
        planShown.filter { it }.flatMapLatest { refreshRequests }

    override fun onAddRequested() {
        logManager.debug(TAG, "📝 onAddRequested()")

        showCurrentDay()
        val waiting = savedDraft.waitingRecord
        when {
            // Under one person's plan, a chore starts as theirs, or saving it would hide it.
            waiting == null ->
                addTask(
                    id = newId(),
                    date = plannedDay(),
                    assigneeId = state.value.personId,
                )
            // What was typed before the app was closed comes first.
            waiting.isNew -> restoreForm(items = state.value.items)
            else -> loadWaitingRecord()
        }
    }

    /** Adding while a later day is open means adding to that day. */
    private fun plannedDay(): LocalDate? {
        val today = LocalDate.parse(todayIso(context.timeZone))
        return if (state.value.selectedDay > today) state.value.selectedDay else null
    }

    /** The form opens by itself with the list, so a list that failed is asked for again. */
    private fun loadWaitingRecord() {
        if (!state.value.loading) onRefresh()
    }

    override fun onFormClosed() {
        logManager.debug(TAG, "📝 onFormClosed()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                showAdd = false,
                formError = null,
                formNotice = null,
                editingTask = null,
            )
        }
    }

    override fun onEditRequested(task: TaskDomain) {
        logManager.debug(TAG, "📝 onEditRequested(task(${task.id}))")

        if (state.value.busy) return
        editTask(task = task)
    }

    private fun addTask(id: String, date: LocalDate?, assigneeId: String?) {
        openForm(
            id = id,
            task = null,
            initial = InnerInputState(
                date = date,
                hasDueDate = date != null,
                assigneeId = assigneeId,
            ),
        )
    }

    private fun editTask(task: TaskDomain) {
        showCurrentDay()
        openForm(id = task.id, task = task, initial = task.toInput())
    }

    /** Opens the form with [initial], or with what was typed before the app was closed. */
    private fun openForm(id: String, task: TaskDomain?, initial: InnerInputState) {
        val draft = savedDraft.open(recordId = id, isNew = task == null, initial = initial)
        formTaskId = id
        inputState.value = draft.input
        mutableState.update { oldState ->
            oldState.copy(
                showAdd = true,
                formError = null,
                formNotice = draft.notice,
                editingTask = task,
            )
        }
    }

    /** A chore deleted in the meantime leaves just the page. */
    private fun restoreForm(items: List<TaskDomain>) {
        val kept = savedDraft.restoredInput
        val waiting = savedDraft.takeWaitingRecord() ?: return
        val task = items.firstOrNull { it.id == waiting.id }
        when {
            task != null -> editTask(task = task)
            // The day and the person it was being added to stay the ones the form starts from.
            waiting.isNew ->
                addTask(
                    id = waiting.id,
                    date = if (kept?.hasDueDate == true) kept.date else null,
                    assigneeId = kept?.assigneeId,
                )
        }
    }

    private fun TaskDomain.toInput(): InnerInputState {
        val due = dueAt?.toLocalDateTime(TimeZone.of(context.timeZone))
        return InnerInputState(
            title = title,
            date = due?.date,
            // The form picks hours and minutes; a stored due time can carry seconds.
            time = due?.time?.let { LocalTime(hour = it.hour, minute = it.minute) }
                ?: InnerInputState().time,
            recurrence = recurrence,
            hasDueDate = due != null,
            notificationEnabled = notificationEnabled,
            assigneeId = assigneeId,
            takesTurns = takesTurns,
        )
    }

    override fun onTitleChanged(value: String) {
        logManager.debug(TAG, "📝 onTitleChanged()")

        inputState.update { oldState ->
            oldState.copy(
                title = value,
            )
        }
    }

    override fun onDateChanged(value: LocalDate) {
        logManager.debug(TAG, "📝 onDateChanged()")

        inputState.update { oldState ->
            oldState.copy(
                date = value,
                hasDueDate = true,
            )
        }
    }

    override fun onTimeChanged(value: LocalTime) {
        logManager.debug(TAG, "📝 onTimeChanged()")

        inputState.update { oldState ->
            oldState.copy(
                time = value,
            )
        }
    }

    override fun onRecurrenceChanged(value: TaskRecurrenceDomain) {
        logManager.debug(TAG, "📝 onRecurrenceChanged(value($value))")

        inputState.update { oldState ->
            // Repeating needs a day to start from; the form already holds one to offer.
            oldState.copy(
                recurrence = value,
                hasDueDate = oldState.hasDueDate || value != TaskRecurrenceDomain.NONE,
            )
        }
    }

    override fun onDueDateEnabledChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onDueDateEnabledChanged(value($value))")

        inputState.update { oldState ->
            oldState.copy(
                hasDueDate = value,
                notificationEnabled = value && oldState.notificationEnabled,
                recurrence = if (value) oldState.recurrence else TaskRecurrenceDomain.NONE,
            )
        }
    }

    override fun onNotificationEnabledChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onNotificationEnabledChanged(value($value))")

        inputState.update { oldState ->
            oldState.copy(
                notificationEnabled = value,
            )
        }
    }

    override fun onShowAllDoneChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onShowAllDoneChanged(value($value))")

        mutableState.update { oldState ->
            oldState.copy(
                showAllDone = value,
            )
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
                loadError = null,
                formError = null,
            )
        }
    }

    override fun onAssigneeChanged(id: String?) {
        logManager.debug(TAG, "📝 onAssigneeChanged(id($id))")

        inputState.update { oldState ->
            oldState.copy(
                assigneeId = id,
                takesTurns = id != null && oldState.takesTurns,
            )
        }
    }

    override fun onTakesTurnsChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onTakesTurnsChanged(value($value))")

        inputState.update { oldState ->
            oldState.copy(
                takesTurns = value,
            )
        }
    }

    override fun onPersonSelected(id: String?) {
        logManager.debug(TAG, "📝 onPersonSelected(id($id))")

        mutableState.update { oldState ->
            oldState.copy(
                personId = id,
            )
        }
    }

    override fun onDaySelected(value: LocalDate) {
        logManager.debug(TAG, "📝 onDaySelected()")

        mutableState.update { oldState ->
            oldState.copy(
                selectedDay = value,
                anchorDay = value,
            )
        }
    }

    override fun onCalendarMoved(forward: Boolean) {
        logManager.debug(TAG, "📝 onCalendarMoved(forward($forward))")

        mutableState.update { oldState ->
            oldState.copy(
                anchorDay = calendarStep(
                    anchor = oldState.anchorDay,
                    expanded = oldState.monthOpen,
                    forward = forward,
                ),
            )
        }
    }

    override fun onMonthToggled() {
        logManager.debug(TAG, "📝 onMonthToggled()")

        mutableState.update { oldState ->
            // Folding keeps the chosen day in sight when it belongs to the month on show.
            val showsSelected = oldState.selectedDay in calendarDates(
                anchor = oldState.anchorDay,
                expanded = oldState.monthOpen,
            )
            oldState.copy(
                monthOpen = !oldState.monthOpen,
                anchorDay = if (showsSelected) oldState.selectedDay else oldState.anchorDay,
            )
        }
    }

    override fun onReturnToToday() {
        logManager.debug(TAG, "📝 onReturnToToday()")

        mutableState.update { oldState ->
            val today = LocalDate.parse(oldState.today)
            oldState.copy(
                selectedDay = today,
                anchorDay = today,
            )
        }
    }

    override fun onAssignRequested(task: TaskDomain) {
        logManager.debug(TAG, "📝 onAssignRequested(task(${task.id}))")

        mutableState.update { oldState ->
            oldState.copy(
                assigningTask = task,
                assignDraftId = task.assigneeId,
                assignDraftTurns = task.takesTurns,
                error = null,
            )
        }
    }

    override fun onAssignDraftChanged(id: String?) {
        logManager.debug(TAG, "📝 onAssignDraftChanged(id($id))")

        mutableState.update { oldState ->
            oldState.copy(
                assignDraftId = id,
                assignDraftTurns = id != null && oldState.assignDraftTurns,
            )
        }
    }

    override fun onAssignDraftTurnsChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onAssignDraftTurnsChanged(value($value))")

        mutableState.update { oldState ->
            oldState.copy(
                assignDraftTurns = value,
            )
        }
    }

    override fun onAssignDismissed() {
        logManager.debug(TAG, "📝 onAssignDismissed()")

        if (state.value.assigning) return
        mutableState.update { oldState ->
            oldState.copy(
                assigningTask = null,
            )
        }
    }

    override fun onAssignConfirmed() {
        logManager.debug(TAG, "📝 onAssignConfirmed()")

        val current = state.value
        val task = current.assigningTask ?: return
        if (current.assigning) return
        mutableState.update { oldState ->
            oldState.copy(
                assigning = true,
            )
        }
        launch {
            val result = assignTaskUseCase(
                task = task,
                assigneeId = current.assignDraftId,
                takesTurns = current.assignDraftTurns && current.assignCanTakeTurns,
                memberIds = current.members.map { it.id },
            )
            if (result is AppResult.Success)
                showSuccess(TextResource.Resource(Res.string.task_updated))
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            assigning = false,
                            assigningTask = null,
                            items = oldState.items.map {
                                if (it.id == result.value.id) result.value else it
                            },
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            assigning = false,
                            assigningTask = null,
                            error = result.error.toTasksTextResource(),
                        )
                }
            }
            result.errorOrNull()?.let { reloadIfChanged(error = it) }
        }
    }

    override fun onSaveTask() {
        logManager.debug(TAG, "📝 onSaveTask()")

        if (state.value.busy) return
        val input = inputState.value

        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                formError = null,
            )
        }

        launch {
            val editing = state.value.editingTask
            val takesTurns = input.takesTurns && state.value.canTakeTurns
            val memberIds = state.value.members.map { it.id }
            val date = if (input.hasDueDate) state.value.date else null
            when (
                val result = if (editing != null) {
                    updateTaskUseCase(
                        task = editing,
                        title = input.title,
                        date = date,
                        time = input.time,
                        recurrence = input.recurrence,
                        notificationEnabled = input.notificationEnabled,
                        assigneeId = input.assigneeId,
                        takesTurns = takesTurns,
                        memberIds = memberIds,
                    )
                } else {
                    addTaskUseCase(
                        id = formTaskId,
                        title = input.title,
                        date = date,
                        time = input.time,
                        recurrence = input.recurrence,
                        notificationEnabled = input.notificationEnabled,
                        assigneeId = input.assigneeId,
                        takesTurns = takesTurns,
                        memberIds = memberIds,
                    )
                }
            ) {
                is AppResult.Success -> {
                    mutableState.update { oldState ->
                        oldState.copy(
                            items = oldState.items.filterNot { it.id == result.value.id } +
                                result.value,
                            showAdd = false,
                            editingTask = null,
                            notificationPrimeRequest = oldState.notificationPrimeRequest +
                                if (input.hasDueDate && input.notificationEnabled) 1 else 0,
                            busy = false,
                        )
                    }
                    showSuccess(
                        TextResource.Resource(
                            if (editing != null) Res.string.task_updated else Res.string.task_added,
                        ),
                    )
                }

                is AppResult.Failure -> {
                    mutableState.update { oldState ->
                        oldState.copy(
                            busy = false,
                            formError = result.error.toTasksTextResource(),
                        )
                    }
                    reloadIfChanged(error = result.error)
                }
            }
        }
    }

    /** Opening the chore again then starts from what somebody else made of it. */
    private fun reloadIfChanged(error: AppError) {
        if (error is TaskError.Changed) refreshRequests.update { oldState -> oldState + 1 }
    }

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing) return
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
                loadError = null,
            )
        }
        refreshRequests.update { oldState -> oldState + 1 }
    }

    override fun onPlanShown() {
        logManager.debug(TAG, "📝 onPlanShown()")

        planShown.value = true
    }

    override fun onCompleteTask(item: TaskDomain) {
        logManager.debug(TAG, "📝 onCompleteTask(item(${item.id}))")

        if (item.id in state.value.completingIds || item.id in state.value.removingIds) return
        deleteSwipedTask()
        mutableState.update { oldState ->
            oldState.copy(
                completingIds = oldState.completingIds.add(item.id),
                error = null,
            )
        }
        launch {
            val result = completeTaskUseCase(task = item)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            completingIds = oldState.completingIds.remove(item.id),
                            items = oldState.items.withCompletion(
                                ids = setOf(item.id),
                                completed = !item.completed,
                            ),
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            completingIds = oldState.completingIds.remove(item.id),
                            error = result.error.toTasksTextResource(),
                        )
                }
            }
            if (result is AppResult.Success) {
                showSuccess(
                    TextResource.Resource(
                        if (item.completed) Res.string.task_reopened else Res.string.task_completed,
                        args = listOf(item.title),
                    ),
                )
            }
            if (result.needsReload()) refreshRequests.update { oldState -> oldState + 1 }
        }
    }

    override fun onRemoveTask(id: String) {
        logManager.debug(TAG, "📝 onRemoveTask(id($id))")

        if (id in state.value.completingIds || id in state.value.removingIds) return
        val task = state.value.items.firstOrNull { it.id == id } ?: return
        confirmDeletion(tasks = listOf(task))
    }

    override fun onRemoveTaskCancelled() {
        logManager.debug(TAG, "📝 onRemoveTaskCancelled()")

        if (state.value.deleting) return
        confirmDeletion(tasks = emptyList())
    }

    override fun onRemoveTaskConfirmed() {
        logManager.debug(TAG, "📝 onRemoveTaskConfirmed()")

        val clearingDone = state.value.clearingDone
        val ids = state.value.deletingTasks.map { it.id }
        if (ids.isEmpty() || state.value.deleting) return
        if (ids.any { it in state.value.completingIds }) return

        deleteSwipedTask()
        mutableState.update { oldState ->
            oldState.copy(
                removingIds = oldState.removingIds.addAll(ids),
                deleteError = null,
                error = null,
            )
        }
        launch {
            val results = if (clearingDone) {
                removeTaskUseCase.clearAll(ids)
            } else {
                removeTaskUseCase.removeAll(ids)
            }
            mutableState.update { oldState -> oldState.withDeleted(results) }

            val changed = results.changedIds()
            val deleted = results.size - changed.size
            if (deleted > 0 && results.failedIds() == changed)
                showSuccess(deletedMessage(count = deleted))
            if (changed.isNotEmpty()) refreshRequests.update { oldState -> oldState + 1 }
        }
    }

    override fun onTaskSwiped(id: String) {
        logManager.debug(TAG, "📝 onTaskSwiped(id($id))")

        if (id in state.value.completingIds || id in state.value.removingIds) return
        if (id in state.value.hiddenIds || state.value.items.none { it.id == id }) return

        deleteSwipedTask()
        mutableState.update { oldState ->
            oldState.copy(
                hiddenIds = oldState.hiddenIds.add(id),
                undoTaskId = id,
                error = null,
            )
        }
        undoExpiryJob = launch {
            delay(DEFAULT_ACTION_ALERT_DURATION)
            deleteSwipedTask()
        }
    }

    override fun onUndo() {
        logManager.debug(TAG, "📝 onUndo()")

        undoExpiryJob?.cancel()
        val id = state.value.undoTaskId ?: return
        mutableState.update { oldState ->
            oldState.copy(
                hiddenIds = oldState.hiddenIds.remove(id),
                undoTaskId = null,
            )
        }
    }

    override fun onDismissUndo() {
        logManager.debug(TAG, "📝 onDismissUndo()")

        deleteSwipedTask()
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                successMessage = null,
            )
        }
    }

    override fun onCleared() {
        logManager.debug(TAG, "📝 onCleared()")

        deleteSwipedTask()
    }

    override fun onSelectionStarted(id: String?) {
        logManager.debug(TAG, "📝 onSelectionStarted(id($id))")

        if (state.value.selecting) return
        mutableState.update { oldState ->
            oldState.copy(
                selecting = true,
                selectedIds = listOfNotNull(id).toPersistentSet(),
                selectionError = null,
            )
        }
    }

    override fun onSelectionToggled(id: String) {
        logManager.debug(TAG, "📝 onSelectionToggled(id($id))")

        if (!state.value.selecting || state.value.selectionBusy) return
        mutableState.update { oldState ->
            oldState.copy(
                selectedIds = if (id in oldState.selectedIds) {
                    oldState.selectedIds.remove(id)
                } else {
                    oldState.selectedIds.add(id)
                },
                selectionError = null,
            )
        }
    }

    override fun onSelectAllToggled() {
        logManager.debug(TAG, "📝 onSelectAllToggled()")

        if (!state.value.selecting || state.value.selectionBusy) return
        mutableState.update { oldState ->
            oldState.copy(
                selectedIds = if (oldState.allSelected) {
                    persistentSetOf()
                } else {
                    oldState.selectableIds
                },
                selectionError = null,
            )
        }
    }

    override fun onSelectionClosed() {
        logManager.debug(TAG, "📝 onSelectionClosed()")

        if (state.value.selectionBusy) return
        mutableState.update { oldState -> oldState.withSelection(ids = emptySet()) }
    }

    override fun onSelectionCompleted() {
        logManager.debug(TAG, "📝 onSelectionCompleted()")

        val tasks = state.value.selectedTasks.filter { task ->
            !task.completed && task.id !in state.value.completingIds
        }
        if (tasks.isEmpty() || state.value.selectionBusy) return

        deleteSwipedTask()
        mutableState.update { oldState ->
            oldState.copy(
                completingSelection = true,
                completingIds = oldState.completingIds.addAll(tasks.map { it.id }),
                selectionError = null,
            )
        }
        launch {
            val results = completeTaskUseCase.completeAll(tasks)
            mutableState.update { oldState -> oldState.withCompleted(results) }

            val completed = tasks.size - results.failedIds().size
            if (completed > 0) {
                showSuccess(
                    TextResource.Plural(
                        res = Res.plurals.tasks_done,
                        quantity = completed,
                        args = listOf(completed),
                    ),
                )
            }
            if (results.values.any { it.needsReload() })
                refreshRequests.update { oldState -> oldState + 1 }
        }
    }

    override fun onSelectionRemoved() {
        logManager.debug(TAG, "📝 onSelectionRemoved()")

        if (state.value.selectionBusy) return
        confirmDeletion(
            tasks = state.value.selectedTasks.filter { it.id !in state.value.completingIds },
        )
    }

    override fun onDoneCleared() {
        logManager.debug(TAG, "📝 onDoneCleared()")

        if (state.value.deleting) return
        confirmDeletion(
            tasks = state.value.clearableTasks.filter { it.id !in state.value.completingIds },
            clearingDone = true,
        )
    }

    private fun confirmDeletion(tasks: List<TaskDomain>, clearingDone: Boolean = false) {
        mutableState.update { oldState ->
            oldState.copy(
                deletingTasks = tasks,
                clearingDone = clearingDone,
                deleteError = null,
            )
        }
    }

    /**
     * Ends Undo by deleting the swiped chore on the server. The user already saw it go, so the
     * write starts and finishes even when the screen is being closed.
     */
    private fun deleteSwipedTask() {
        undoExpiryJob?.cancel()
        val id = state.value.undoTaskId ?: return

        mutableState.update { oldState ->
            oldState.copy(
                undoTaskId = null,
            )
        }
        launch(start = CoroutineStart.UNDISPATCHED) {
            withContext(NonCancellable) {
                val result = removeTaskUseCase(id)
                if (result is AppResult.Failure)
                    mutableState.update { oldState ->
                        oldState.copy(
                            hiddenIds = oldState.hiddenIds.remove(id),
                            error = result.error.toTasksTextResource(),
                        )
                    }
            }
        }
    }

    /** The chore was changed on the server, by this tick or by somebody else before it. */
    private fun AppResult<Unit>.needsReload(): Boolean =
        this is AppResult.Success || errorOrNull() is TaskError.Changed

    private fun deletedMessage(count: Int): TextResource =
        if (count == 1) TextResource.Resource(Res.string.task_removed)
        else
            TextResource.Plural(
                res = Res.plurals.tasks_deleted,
                quantity = count,
                args = listOf(count),
            )

    // The app can stay open past midnight, and the form offers Today and Tomorrow.
    private fun showCurrentDay() {
        mutableState.update { oldState ->
            oldState.withToday(todayIso(context.timeZone))
        }
    }

    private fun showSuccess(message: TextResource) {
        feedbackJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                successMessage = message,
            )
        }
        feedbackJob = launch {
            delay(DEFAULT_ALERT_DURATION)
            mutableState.update { oldState ->
                oldState.copy(
                    successMessage = null,
                )
            }
        }
    }
}
