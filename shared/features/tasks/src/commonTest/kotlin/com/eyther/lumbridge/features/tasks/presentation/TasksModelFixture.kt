package com.eyther.lumbridge.features.tasks.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.tasks.data.fixtures.MemberFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.PlanExtrasFixture
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.tasks.domain.usecase.AddTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.CompleteTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.GetTasksStreamUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.RemoveTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.UpdateTaskUseCase
import com.eyther.lumbridge.features.tasks.presentation.model.PlanGroupUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanUi
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.TasksScreenViewModel
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/** Runs [test] on a Plan that has loaded [source]; the store lets it close the screen. */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun runTasksTest(
    source: TaskDataSource,
    savedStateHandle: SavedStateHandle = SavedStateHandle(),
    members: MemberFixtureDataSource = MemberFixtureDataSource(),
    extras: PlanExtrasFixture = PlanExtrasFixture(),
    test: suspend TestScope.(model: TasksScreenViewModel, store: ViewModelStore) -> Unit,
) = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    val context = HouseholdContextDomain(
        id = "home",
        userId = "you",
        name = "Home",
        currency = "EUR",
        timeZone = "UTC",
    )
    val store = ViewModelStore()
    val model = TasksScreenViewModel(
        context = context,
        getTasksStreamUseCase = GetTasksStreamUseCase(source),
        addTaskUseCase = AddTaskUseCase(taskDataSource = source, context = context),
        updateTaskUseCase = UpdateTaskUseCase(taskDataSource = source, context = context),
        completeTaskUseCase = CompleteTaskUseCase(source),
        removeTaskUseCase = RemoveTaskUseCase(source),
        getMembersStreamUseCase = members.useCase,
        getDinnerBookStreamUseCase = extras.dinnerBook,
        getActiveBillsStreamUseCase = extras.activeBills,
        logManager = LogManager(),
        savedStateHandle = savedStateHandle,
    )
    store.put("tasks", model)
    try {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect() }
        runCurrent()
        advanceTimeBy(301)
        runCurrent()
        test(model, store)
    } finally {
        store.clear()
        Dispatchers.resetMain()
    }
}

/** What the chosen day holds: its lines first, then its chores. */
internal val PlanUi.onDay: List<PlanItemUi>
    get() = days.first().items

/** What the days after the chosen one hold. */
internal val PlanUi.later: List<PlanItemUi>
    get() = days.drop(1).flatMap { it.items }

private val PlanGroupUi.items: List<PlanItemUi>
    get() = glances + chores

/** The open chores on show, by id. */
internal val TasksState.shownIds: Set<String>
    get() = (plan.overdue + plan.onDay + plan.later + plan.anytime)
        .filterIsInstance<PlanItemUi.Chore>()
        .map { it.row.task.id }
        .toSet()
