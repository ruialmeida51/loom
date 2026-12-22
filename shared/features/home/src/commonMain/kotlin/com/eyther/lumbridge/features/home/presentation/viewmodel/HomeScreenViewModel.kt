package com.eyther.lumbridge.features.home.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.todayIso
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ACTION_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.usecase.GetNextBillStreamUseCase
import com.eyther.lumbridge.features.expenses.presentation.mapper.toExpensesTextResource
import com.eyther.lumbridge.features.feed.domain.usecase.GetFeedStreamUseCase
import com.eyther.lumbridge.features.feed.presentation.mapper.toFeedTextResource
import com.eyther.lumbridge.features.home.domain.usecase.GetHomeBalanceStreamUseCase
import com.eyther.lumbridge.features.home.domain.usecase.GetHomeShoppingStreamUseCase
import com.eyther.lumbridge.features.home.domain.usecase.GetHomeTasksStreamUseCase
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_item_in_basket
import com.eyther.lumbridge.features.home.generated.resources.home_task_done
import com.eyther.lumbridge.features.home.presentation.model.HomeGreetingUi
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HomeScreenViewModelContract
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HomeState
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.usecase.SaveShoppingItemUseCase
import com.eyther.lumbridge.features.shopping.presentation.mapper.toShoppingTextResource
import com.eyther.lumbridge.features.tasks.domain.usecase.CompleteTaskUseCase
import com.eyther.lumbridge.features.tasks.presentation.mapper.toTasksTextResource
import kotlin.time.Clock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class HomeScreenViewModel(
    private val getHomeTasksStreamUseCase: GetHomeTasksStreamUseCase,
    private val getHomeShoppingStreamUseCase: GetHomeShoppingStreamUseCase,
    private val getFeedStreamUseCase: GetFeedStreamUseCase,
    private val getHomeBalanceStreamUseCase: GetHomeBalanceStreamUseCase,
    private val getNextBillStreamUseCase: GetNextBillStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val completeTaskUseCase: CompleteTaskUseCase,
    private val saveShoppingItemUseCase: SaveShoppingItemUseCase,
    context: HouseholdContextDomain,
) : HomeScreenViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private var undoItems: List<ShoppingItemDomain> = emptyList()

    private val mutableState = MutableStateFlow(
        HomeState(
            today = todayIso(context.timeZone),
            timeZone = context.timeZone,
            userId = context.userId,
            currency = context.currency,
            greeting = HomeGreetingUi.forHour(
                Clock.System.now().toLocalDateTime(TimeZone.of(context.timeZone)).hour,
            ),
        ),
    )
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getHomeBalanceStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.balanceLoading || state.value.balanceRefreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                balances = result.value,
                                balanceLoading = false,
                                balanceRefreshing = false,
                                balanceError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                balanceLoading = false,
                                balanceRefreshing = false,
                                balanceError = result.error.toExpensesTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getNextBillStreamUseCase(accountId = context.id)
                        .delayFirstAtLeast(
                            enabled = state.value.billLoading || state.value.billRefreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                nextBill = result.value,
                                billLoading = false,
                                billRefreshing = false,
                            )
                        // The bill is a glance at Money; without it Home simply leaves it out.
                        is AppResult.Failure ->
                            copy(
                                billLoading = false,
                                billRefreshing = false,
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getMembersStreamUseCase(householdId = context.id, includeInactive = true)
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success -> copy(
                            members = result.value,
                        )
                        // Names are optional decoration; balances still show without them.
                        is AppResult.Failure -> this
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getHomeTasksStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.tasksLoading || state.value.tasksRefreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                taskItems = result.value.tasks,
                                today = result.value.today,
                                tasksLoading = false,
                                tasksRefreshing = false,
                                tasksError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                tasksLoading = false,
                                tasksRefreshing = false,
                                tasksError = result.error.toTasksTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getHomeShoppingStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.shoppingLoading || state.value.shoppingRefreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                shoppingPreview = result.value,
                                shoppingLoading = false,
                                shoppingRefreshing = false,
                                shoppingError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                shoppingLoading = false,
                                shoppingRefreshing = false,
                                shoppingError = result.error.toShoppingTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getFeedStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.feedLoading || state.value.feedRefreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                feedItems = result.value,
                                feedLoading = false,
                                feedRefreshing = false,
                                feedError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                feedLoading = false,
                                feedRefreshing = false,
                                feedError = result.error.toFeedTextResource(),
                            )
                    }
                }
        }
    override val state = mutableState.asStateFlow()

    override fun onRetry() {
        if (state.value.refreshing) return
        mutableState.update { oldState ->
            oldState.copy(
                tasksRefreshing = true,
                shoppingRefreshing = true,
                feedRefreshing = true,
                balanceRefreshing = true,
                billRefreshing = true,
                balanceLoading = oldState.balances == null,
                balanceError = null,
                tasksLoading = oldState.taskItems == null,
                shoppingLoading = oldState.shoppingPreview == null,
                feedLoading = oldState.feedItems == null,
                tasksError = null,
                shoppingError = null,
                feedError = null,
            )
        }
        refreshRequests.update { oldState -> oldState + 1 }
    }

    override fun onCompleteTask(taskId: String) {
        val task = state.value.taskItems?.firstOrNull { it.id == taskId } ?: return
        if (taskId in state.value.completingTaskIds) return
        mutableState.update { oldState ->
            oldState.copy(
                completingTaskIds = oldState.completingTaskIds.add(taskId),
                tasksError = null,
            )
        }
        launch {
            val result = completeTaskUseCase(task = task)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            completingTaskIds = oldState.completingTaskIds.remove(taskId),
                            // A repeat may already be back with its next date; keep that one.
                            taskItems = oldState.taskItems?.filterNot {
                                it.id == taskId && it.dueAt == task.dueAt
                            },
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            completingTaskIds = oldState.completingTaskIds.remove(taskId),
                            tasksError = result.error.toTasksTextResource(),
                        )
                }
            }
            if (result is AppResult.Success)
                showFeedback(
                    message = TextResource.Resource(
                        Res.string.home_task_done,
                        args = listOf(task.title),
                    ),
                )
        }
    }

    override fun onTickItem(item: ShoppingItemDomain) {
        val tick = state.value.shoppingPreview?.tick(item) ?: return
        val ids = tick.after.map { it.id }.toSet()
        if (state.value.undoing || ids.any { it in state.value.tickingItemIds }) return
        mutableState.update { oldState ->
            oldState.copy(
                tickingItemIds = oldState.tickingItemIds.addAll(ids),
                shoppingError = null,
            )
        }
        launch {
            val result = saveShoppingItemUseCase.saveGroup(items = tick.after)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            tickingItemIds = oldState.tickingItemIds.removeAll(ids),
                            shoppingPreview = oldState.shoppingPreview?.withoutItems(
                                ids = result.value.filter { it.checked }.map { it.id }.toSet(),
                            ),
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            tickingItemIds = oldState.tickingItemIds.removeAll(ids),
                            shoppingError = result.error.toShoppingTextResource(),
                        )
                }
            }
            if (result is AppResult.Success)
                showFeedback(
                    message = TextResource.Resource(
                        Res.string.home_item_in_basket,
                        args = listOf(item.displayName()),
                    ),
                    undo = tick.undo(saved = result.value),
                )
        }
    }

    override fun onUndo() {
        val items = undoItems.ifEmpty { return }
        if (state.value.undoing) return
        feedbackJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                undoing = true,
            )
        }
        launch {
            val result = saveShoppingItemUseCase.saveGroup(items = items)
            undoItems = emptyList()
            mutableState.update { oldState ->
                oldState.copy(
                    undoing = false,
                    undoMessage = null,
                    shoppingError = when (result) {
                        is AppResult.Success -> null
                        is AppResult.Failure -> result.error.toShoppingTextResource()
                    },
                )
            }
        }
    }

    override fun onDismissUndo() {
        if (state.value.undoing) return
        feedbackJob?.cancel()
        clearFeedback()
    }

    /** Shows [message], offering to take back [undo] when there is something to take back. */
    private fun showFeedback(
        message: TextResource,
        undo: List<ShoppingItemDomain> = emptyList(),
    ) {
        feedbackJob?.cancel()
        undoItems = undo
        mutableState.update { oldState ->
            oldState.copy(
                successMessage = if (undo.isEmpty()) message else null,
                undoMessage = if (undo.isEmpty()) null else message,
            )
        }
        feedbackJob = launch {
            delay(if (undo.isEmpty()) DEFAULT_ALERT_DURATION else DEFAULT_ACTION_ALERT_DURATION)
            clearFeedback()
        }
    }

    private fun clearFeedback() {
        undoItems = emptyList()
        mutableState.update { oldState ->
            oldState.copy(
                successMessage = null,
                undoMessage = null,
            )
        }
    }

    override fun onTasksErrorDismissed() {
        mutableState.update { oldState ->
            oldState.copy(
                tasksError = null,
            )
        }
    }

    override fun onShoppingErrorDismissed() {
        mutableState.update { oldState ->
            oldState.copy(
                shoppingError = null,
            )
        }
    }

    override fun onBalanceErrorDismissed() {
        mutableState.update { oldState ->
            oldState.copy(
                balanceError = null,
            )
        }
    }

    override fun onFeedErrorDismissed() {
        mutableState.update { oldState ->
            oldState.copy(
                feedError = null,
            )
        }
    }
}
