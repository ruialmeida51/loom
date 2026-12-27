package com.eyther.lumbridge.features.tasks.presentation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.ViewModel
import com.eyther.lumbridge.core.presentation.components.AddFab
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.DrawnEmptyState
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.SelectorButton
import com.eyther.lumbridge.core.presentation.components.calendar.CalendarStrip
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.components.layout.RootHeading
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.plan_add_chore
import com.eyther.lumbridge.features.tasks.generated.resources.plan_any_time
import com.eyther.lumbridge.features.tasks.generated.resources.plan_clear_done
import com.eyther.lumbridge.features.tasks.generated.resources.plan_day_empty
import com.eyther.lumbridge.features.tasks.generated.resources.plan_done_all
import com.eyther.lumbridge.features.tasks.generated.resources.plan_done_fewer
import com.eyther.lumbridge.features.tasks.generated.resources.plan_empty_message
import com.eyther.lumbridge.features.tasks.generated.resources.plan_empty_title
import com.eyther.lumbridge.features.tasks.generated.resources.plan_overdue
import com.eyther.lumbridge.features.tasks.generated.resources.plan_title
import com.eyther.lumbridge.features.tasks.generated.resources.task_select_action
import com.eyther.lumbridge.features.tasks.presentation.components.PlanDayHeading
import com.eyther.lumbridge.features.tasks.presentation.components.PlanDoneHeading
import com.eyther.lumbridge.features.tasks.presentation.components.PlanPersonMenu
import com.eyther.lumbridge.features.tasks.presentation.components.PlanRepeatRow
import com.eyther.lumbridge.features.tasks.presentation.components.TaskListRow
import com.eyther.lumbridge.features.tasks.presentation.components.TaskSelectionActions
import com.eyther.lumbridge.features.tasks.presentation.components.TaskSelectionHeading
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanUi
import com.eyther.lumbridge.features.tasks.presentation.model.TaskRowUi
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun TasksScreen(
    viewModel: TasksScreenViewModelContract,
    accountAction: @Composable () -> Unit,
    onDinner: () -> Unit,
    onBills: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HandlePlanShown(viewModel = viewModel)
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        floatingActionButton = {
            if (!state.selecting)
                AddFab(
                    modifier = Modifier.testTag("add_task"),
                    label = stringResource(Res.string.plan_add_chore),
                    onClick = viewModel::onAddRequested,
                )
        },
    ) {
        InnerTasksScreen(
            accountAction = accountAction,
            plan = state.plan,
            people = state.people,
            personId = state.personId,
            showsPeople = state.showsPeople,
            showsReturnToToday = state.showsReturnToToday,
            shownDoneRows = state.shownDoneRows,
            doneCount = state.doneCount,
            hasMoreDone = state.hasMoreDone,
            canClearDone = state.clearableTasks.isNotEmpty(),
            deleting = state.deleting,
            canSelect = state.selectableIds.isNotEmpty(),
            showAllDone = state.showAllDone,
            completingIds = state.completingIds,
            removingIds = state.removingIds,
            userId = state.userId,
            loading = state.loading,
            showEmpty = state.showEmpty,
            error = state.displayError,
            onPerson = viewModel::onPersonSelected,
            onDay = viewModel::onDaySelected,
            onCalendarMoved = viewModel::onCalendarMoved,
            onMonthToggled = viewModel::onMonthToggled,
            onReturnToToday = viewModel::onReturnToToday,
            onShowAllDone = viewModel::onShowAllDoneChanged,
            onDismiss = viewModel::onDismissError,
            onComplete = viewModel::onCompleteTask,
            onEdit = viewModel::onEditRequested,
            selecting = state.selecting,
            selectedIds = state.selectedIds,
            selectedCount = state.selectedTasks.size,
            allSelected = state.allSelected,
            canCompleteSelection = state.canCompleteSelection,
            completingSelection = state.completingSelection,
            selectionError = state.selectionError,
            onSelect = viewModel::onSelectionStarted,
            onSelectedToggled = viewModel::onSelectionToggled,
            onSelectAll = viewModel::onSelectAllToggled,
            onSelectionClosed = viewModel::onSelectionClosed,
            onSelectionCompleted = viewModel::onSelectionCompleted,
            onSelectionRemoved = viewModel::onSelectionRemoved,
            onDoneCleared = viewModel::onDoneCleared,
            onDinner = onDinner,
            onBills = onBills,
        )
    }
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.deleting,
            error = state.deleteError,
            confirmationTag = "confirm_delete_task",
            onConfirm = viewModel::onRemoveTaskConfirmed,
            onDismiss = viewModel::onRemoveTaskCancelled,
        )
    }
}

/** Home borrows the same ViewModel, so only the plan itself asks for dinners and bills. */
@Composable
private fun HandlePlanShown(viewModel: TasksScreenViewModelContract) {
    LaunchedEffect(viewModel) { viewModel.onPlanShown() }
}

@Composable
private fun InnerTasksScreen(
    accountAction: @Composable () -> Unit,
    plan: PlanUi,
    people: ImmutableList<MemberDomain>,
    personId: String?,
    showsPeople: Boolean,
    showsReturnToToday: Boolean,
    shownDoneRows: ImmutableList<TaskRowUi>,
    doneCount: Int,
    hasMoreDone: Boolean,
    canClearDone: Boolean,
    deleting: Boolean,
    canSelect: Boolean,
    showAllDone: Boolean,
    completingIds: ImmutableSet<String>,
    removingIds: ImmutableSet<String>,
    userId: String,
    loading: Boolean,
    showEmpty: Boolean,
    error: TextResource?,
    onPerson: (memberId: String?) -> Unit,
    onDay: (date: LocalDate) -> Unit,
    onCalendarMoved: (forward: Boolean) -> Unit,
    onMonthToggled: () -> Unit,
    onReturnToToday: () -> Unit,
    onShowAllDone: (show: Boolean) -> Unit,
    onDismiss: () -> Unit,
    onComplete: (task: TaskDomain) -> Unit,
    onEdit: (task: TaskDomain) -> Unit,
    selecting: Boolean,
    selectedIds: ImmutableSet<String>,
    selectedCount: Int,
    allSelected: Boolean,
    canCompleteSelection: Boolean,
    completingSelection: Boolean,
    selectionError: TextResource?,
    onSelect: (taskId: String?) -> Unit,
    onSelectedToggled: (taskId: String) -> Unit,
    onSelectAll: () -> Unit,
    onSelectionClosed: () -> Unit,
    onSelectionCompleted: () -> Unit,
    onSelectionRemoved: () -> Unit,
    onDoneCleared: () -> Unit,
    onDinner: () -> Unit,
    onBills: () -> Unit,
) {
    val planRow: @Composable (
        item: PlanItemUi.Row,
        showsDay: Boolean,
        first: Boolean,
        last: Boolean,
    ) -> Unit = { item, showsDay, first, last ->
        when (item) {
            is PlanItemUi.Chore ->
                TaskListRow(
                    row = item.row,
                    completing = item.row.task.id in completingIds,
                    removing = item.row.task.id in removingIds,
                    selecting = selecting,
                    selected = item.row.task.id in selectedIds,
                    showsPeople = showsPeople,
                    showsDay = showsDay,
                    first = first,
                    last = last,
                    onComplete = onComplete,
                    onEdit = onEdit,
                    onSelect = onSelect,
                    onSelectedToggled = onSelectedToggled,
                )
            is PlanItemUi.Repeat ->
                PlanRepeatRow(
                    repeat = item,
                    userId = userId,
                    first = first,
                    last = last,
                    enabled = !selecting,
                )
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        if (selecting)
            TaskSelectionHeading(
                count = selectedCount,
                allSelected = allSelected,
                enabled = !completingSelection,
                onClose = onSelectionClosed,
                onSelectAll = onSelectAll,
            )
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f).testTag("tasks_content"),
            contentPadding = rootContentPadding(
                bottom = if (selecting) LoomSpacing.content else FloatingActionContentPadding,
            ),
        ) {
            if (!selecting) {
                item(key = "header") {
                    RootHeading(title = stringResource(Res.string.plan_title)) {
                        PlanMenu(
                            canSelect = canSelect,
                            canClearDone = canClearDone && !deleting,
                            onSelect = { onSelect(null) },
                            onDoneCleared = onDoneCleared,
                        )
                        accountAction()
                    }
                }
                item(key = "calendar") {
                    CalendarStrip(
                        modifier = Modifier.padding(top = LoomSpacing.small),
                        calendar = plan.calendar,
                        onDay = onDay,
                        onPrevious = { onCalendarMoved(false) },
                        onNext = { onCalendarMoved(true) },
                        onToggle = onMonthToggled,
                        showsReturnToToday = showsReturnToToday,
                        onReturnToToday = onReturnToToday,
                    ) {
                        if (people.isNotEmpty())
                            PlanPersonMenu(
                                people = people,
                                userId = userId,
                                personId = personId,
                                onPerson = onPerson,
                            )
                    }
                }
            }
            error?.let { message ->
                item(key = "error") {
                    ErrorNotice(
                        modifier = Modifier.padding(top = LoomSpacing.content),
                        message = message,
                        onDismiss = onDismiss,
                    )
                }
            }
            if (loading)
                item(key = "loading") {
                    LoadingCard(modifier = Modifier.padding(top = LoomSpacing.section))
                }
            if (showEmpty)
                item(key = "empty") {
                    DrawnEmptyState(
                        modifier = Modifier
                            .padding(top = LoomSpacing.section)
                            .testTag("plan_empty"),
                        drawing = LoomDrawing.PLANT,
                        tone = LoomTone.SKY,
                        title = stringResource(Res.string.plan_empty_title),
                        description = stringResource(Res.string.plan_empty_message),
                    )
                }
            if (!loading) {
                if (plan.overdue.isNotEmpty())
                    item(key = "overdue_title") {
                        GroupHeading(
                            modifier = Modifier.headsAGroup(),
                            text = stringResource(Res.string.plan_overdue),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                planRows(items = plan.overdue, showsDay = true, row = planRow)
                if (!plan.empty)
                    plan.days.forEach { group ->
                        item(key = "day_${group.day.date}", contentType = "plan_day") {
                            PlanDayHeading(
                                // The lines under a day bring their own room.
                                modifier = if (group.glances.isEmpty()) Modifier.headsAGroup()
                                else Modifier.padding(top = LoomSpacing.section),
                                group = group,
                                enabled = !selecting,
                                onDinner = onDinner,
                                onBills = onBills,
                            )
                        }
                        if (group.empty)
                            item(key = "day_empty") {
                                Text(
                                    modifier = Modifier
                                        .padding(start = LoomSpacing.extraSmall)
                                        .testTag("plan_day_empty"),
                                    text = stringResource(Res.string.plan_day_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        planRows(items = group.chores, showsDay = false, row = planRow)
                    }
                if (plan.anytime.isNotEmpty())
                    item(key = "anytime_title") {
                        GroupHeading(
                            modifier = Modifier.headsAGroup(),
                            text = stringResource(Res.string.plan_any_time),
                        )
                    }
                planRows(items = plan.anytime, showsDay = false, row = planRow)
                if (shownDoneRows.isNotEmpty()) {
                    item(key = "done_title") {
                        PlanDoneHeading(
                            modifier = Modifier.headsAGroup(),
                            canClear = canClearDone && !selecting,
                            enabled = !deleting,
                            onClear = onDoneCleared,
                        )
                    }
                    itemsIndexed(
                        shownDoneRows,
                        key = { _, row -> "done-${row.task.id}" },
                        contentType = { _, _ -> "plan_row" },
                    ) { index, row ->
                        planRow(
                            PlanItemUi.Chore(row = row),
                            false,
                            index == 0,
                            index == shownDoneRows.lastIndex,
                        )
                    }
                    if (hasMoreDone)
                        item(key = "done_toggle") {
                            SelectorButton(
                                modifier = Modifier.testTag("tasks_done_toggle"),
                                text = if (showAllDone) {
                                    stringResource(Res.string.plan_done_fewer)
                                } else {
                                    stringResource(Res.string.plan_done_all, doneCount)
                                },
                                expanded = showAllDone,
                                onClick = { onShowAllDone(!showAllDone) },
                                textStyle = MaterialTheme.typography.labelLarge,
                            )
                        }
                }
            }
        }
        if (selecting)
            TaskSelectionActions(
                count = selectedCount,
                canComplete = canCompleteSelection,
                completing = completingSelection,
                error = selectionError,
                onComplete = onSelectionCompleted,
                onRemove = onSelectionRemoved,
            )
    }
}

/** The room above and below every heading of the plan. */
private fun Modifier.headsAGroup(): Modifier =
    padding(top = LoomSpacing.section, bottom = LoomSpacing.small)

/** One joined card of plan rows; nothing at all when there are no [items]. */
private fun LazyListScope.planRows(
    items: ImmutableList<PlanItemUi.Row>,
    showsDay: Boolean,
    row: @Composable (
        item: PlanItemUi.Row,
        showsDay: Boolean,
        first: Boolean,
        last: Boolean,
    ) -> Unit,
) {
    itemsIndexed(
        items,
        key = { _, item -> item.key },
        contentType = { _, _ -> "plan_row" },
    ) { index, item ->
        row(item, showsDay, index == 0, index == items.lastIndex)
    }
}

/** What can be done to the whole plan. Without anything to do there are no dots. */
@Composable
private fun PlanMenu(
    canSelect: Boolean,
    canClearDone: Boolean,
    onSelect: () -> Unit,
    onDoneCleared: () -> Unit,
) {
    val items = buildList {
        if (canSelect)
            add(
                ActionMenuItem(
                    text = TextResource.Resource(Res.string.task_select_action),
                    onClick = onSelect,
                ),
            )
        if (canClearDone)
            add(
                ActionMenuItem(
                    text = TextResource.Resource(Res.string.plan_clear_done),
                    onClick = onDoneCleared,
                    destructive = true,
                ),
            )
    }
    if (items.isNotEmpty())
        ActionMenu(modifier = Modifier.testTag("plan_menu"), heading = true, items = items)
}
