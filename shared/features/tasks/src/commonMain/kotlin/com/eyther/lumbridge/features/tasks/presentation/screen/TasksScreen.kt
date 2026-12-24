package com.eyther.lumbridge.features.tasks.presentation.screen

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import com.eyther.lumbridge.core.presentation.components.AddFab
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.DrawnEmptyState
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.components.SelectorButton
import com.eyther.lumbridge.core.presentation.components.calendar.CalendarActions
import com.eyther.lumbridge.core.presentation.components.calendar.CalendarCard
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.components.layout.RootHeading
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.plan_add_chore
import com.eyther.lumbridge.features.tasks.generated.resources.plan_any_time
import com.eyther.lumbridge.features.tasks.generated.resources.plan_coming_up
import com.eyther.lumbridge.features.tasks.generated.resources.plan_completed
import com.eyther.lumbridge.features.tasks.generated.resources.plan_day_empty
import com.eyther.lumbridge.features.tasks.generated.resources.plan_empty_message
import com.eyther.lumbridge.features.tasks.generated.resources.plan_empty_title
import com.eyther.lumbridge.features.tasks.generated.resources.plan_only_mine
import com.eyther.lumbridge.features.tasks.generated.resources.plan_overdue
import com.eyther.lumbridge.features.tasks.generated.resources.plan_title
import com.eyther.lumbridge.features.tasks.presentation.components.PlanBillRow
import com.eyther.lumbridge.features.tasks.presentation.components.PlanDayPlacement
import com.eyther.lumbridge.features.tasks.presentation.components.PlanKindChips
import com.eyther.lumbridge.features.tasks.presentation.components.PlanRepeatRow
import com.eyther.lumbridge.features.tasks.presentation.components.TaskListRow
import com.eyther.lumbridge.features.tasks.presentation.components.TaskSelectionActions
import com.eyther.lumbridge.features.tasks.presentation.components.TaskSelectionHeading
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanKindUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanUi
import com.eyther.lumbridge.features.tasks.presentation.model.TaskRowUi
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TasksScreen(viewModel: TasksScreenViewModelContract, onMoney: () -> Unit) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HandleUndoLeftBehind(onLeave = viewModel::onDismissUndo)
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        floatingActionButton = {
            if (!state.selecting)
                AddFab(
                    modifier = Modifier.testTag("add_task"),
                    label = stringResource(Res.string.plan_add_chore),
                    onClick = { viewModel.onAddSheetVisibilityChanged(true) },
                )
        },
    ) {
        InnerTasksScreen(
            plan = state.plan,
            kind = state.shownKind,
            showsKinds = state.showsKinds,
            onlyMine = state.onlyMine,
            showsPeople = state.showsPeople,
            showsReturnToToday = state.showsReturnToToday,
            selectedDay = state.selectedDay,
            completedRows = state.completedRows,
            showCompleted = state.showCompleted,
            completingIds = state.completingIds,
            removingIds = state.removingIds,
            userId = state.userId,
            loading = state.loading,
            showEmpty = state.showEmpty,
            error = state.displayError,
            onKind = viewModel::onKindChanged,
            onOnlyMine = viewModel::onOnlyMineChanged,
            onDay = viewModel::onDaySelected,
            onCalendarMoved = viewModel::onCalendarMoved,
            onMonthToggled = viewModel::onMonthToggled,
            onReturnToToday = viewModel::onReturnToToday,
            onShowCompleted = viewModel::onCompletedVisibilityChanged,
            onDismiss = viewModel::onDismissError,
            onComplete = viewModel::onCompleteTask,
            onRemove = viewModel::onRemoveTask,
            onAssign = viewModel::onAssignRequested,
            onEdit = viewModel::onEditRequested,
            onMoney = onMoney,
            onSwiped = viewModel::onTaskSwiped,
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

/** Undo cannot be reached from elsewhere, so leaving the screen settles the deletion. */
@Composable
private fun HandleUndoLeftBehind(onLeave: () -> Unit) {
    val leave by rememberUpdatedState(onLeave)
    LifecycleStartEffect(Unit) { onStopOrDispose { leave() } }
}

@Composable
private fun InnerTasksScreen(
    plan: PlanUi,
    kind: PlanKindUi,
    showsKinds: Boolean,
    onlyMine: Boolean,
    showsPeople: Boolean,
    showsReturnToToday: Boolean,
    selectedDay: LocalDate,
    completedRows: ImmutableList<TaskRowUi>,
    showCompleted: Boolean,
    completingIds: ImmutableSet<String>,
    removingIds: ImmutableSet<String>,
    userId: String,
    loading: Boolean,
    showEmpty: Boolean,
    error: TextResource?,
    onKind: (kind: PlanKindUi) -> Unit,
    onOnlyMine: (onlyMine: Boolean) -> Unit,
    onDay: (date: LocalDate) -> Unit,
    onCalendarMoved: (forward: Boolean) -> Unit,
    onMonthToggled: () -> Unit,
    onReturnToToday: () -> Unit,
    onShowCompleted: (show: Boolean) -> Unit,
    onDismiss: () -> Unit,
    onComplete: (task: TaskDomain) -> Unit,
    onRemove: (taskId: String) -> Unit,
    onAssign: (task: TaskDomain) -> Unit,
    onEdit: (task: TaskDomain) -> Unit,
    onMoney: () -> Unit,
    onSwiped: (taskId: String) -> Unit,
    selecting: Boolean,
    selectedIds: ImmutableSet<String>,
    selectedCount: Int,
    allSelected: Boolean,
    canCompleteSelection: Boolean,
    completingSelection: Boolean,
    selectionError: TextResource?,
    onSelect: (taskId: String) -> Unit,
    onSelectedToggled: (taskId: String) -> Unit,
    onSelectAll: () -> Unit,
    onSelectionClosed: () -> Unit,
    onSelectionCompleted: () -> Unit,
    onSelectionRemoved: () -> Unit,
) {
    val choreRow: @Composable (
        row: TaskRowUi,
        dayPlacement: PlanDayPlacement,
        first: Boolean,
        last: Boolean,
    ) -> Unit = { row, dayPlacement, first, last ->
        TaskListRow(
            row = row,
            completing = row.task.id in completingIds,
            removing = row.task.id in removingIds,
            onComplete = onComplete,
            onRemove = onRemove,
            onAssign = onAssign,
            onEdit = onEdit,
            onSwiped = onSwiped,
            onSelect = onSelect,
            onSelectedToggled = onSelectedToggled,
            selecting = selecting,
            selected = row.task.id in selectedIds,
            showsPeople = showsPeople,
            userId = userId,
            dayPlacement = dayPlacement,
            first = first,
            last = last,
            gap = PlanRowSpacing,
        )
    }
    val planRow: @Composable (
        item: PlanItemUi,
        dayPlacement: PlanDayPlacement,
        first: Boolean,
        last: Boolean,
    ) -> Unit = { item, dayPlacement, first, last ->
        when (item) {
            is PlanItemUi.Chore -> choreRow(item.row, dayPlacement, first, last)
            is PlanItemUi.Repeat ->
                PlanRepeatRow(
                    repeat = item,
                    userId = userId,
                    first = first,
                    last = last,
                    gap = PlanRowSpacing,
                    enabled = !selecting,
                )
            is PlanItemUi.Bill ->
                PlanBillRow(
                    bill = item,
                    first = first,
                    last = last,
                    gap = PlanRowSpacing,
                    showsDay = dayPlacement != PlanDayPlacement.NONE,
                    enabled = !selecting,
                    onClick = onMoney,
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
            verticalArrangement = Arrangement.spacedBy(PlanRowSpacing),
        ) {
            if (!selecting) {
                item(key = "header") {
                    RootHeading(title = stringResource(Res.string.plan_title)) {
                        if (showsPeople)
                            PillChip(
                                modifier = Modifier.testTag("tasks_filter_mine"),
                                text = stringResource(Res.string.plan_only_mine),
                                selected = onlyMine,
                                outlined = true,
                                role = Role.Checkbox,
                                onClick = { onOnlyMine(!onlyMine) },
                            )
                    }
                }
                if (showsKinds)
                    item(key = "kinds") {
                        PlanKindChips(
                            modifier = Modifier.padding(top = LoomSpacing.small),
                            selected = kind,
                            onKind = onKind,
                        )
                    }
                item(key = "calendar") {
                    CalendarCard(
                        modifier = Modifier.padding(top = LoomSpacing.small),
                        calendar = plan.calendar,
                        onDay = onDay,
                        onPrevious = { onCalendarMoved(false) },
                        onNext = { onCalendarMoved(true) },
                    )
                }
                item(key = "calendar_actions") {
                    CalendarActions(
                        modifier = Modifier.padding(top = LoomSpacing.extraSmall),
                        expanded = plan.calendar.expanded,
                        showsReturnToToday = showsReturnToToday,
                        onReturnToToday = onReturnToToday,
                        onToggle = onMonthToggled,
                    )
                }
            }
            error?.let { message ->
                item(key = "error") { ErrorNotice(message = message, onDismiss = onDismiss) }
            }
            if (loading) item(key = "loading") { LoadingCard() }
            if (showEmpty)
                item(key = "empty") {
                    DrawnEmptyState(
                        modifier = Modifier.padding(top = LoomSpacing.small).testTag("plan_empty"),
                        drawing = LoomDrawing.PLANT,
                        tone = LoomTone.SKY,
                        title = stringResource(Res.string.plan_empty_title),
                        description = stringResource(Res.string.plan_empty_message),
                    )
                }
            if (!loading) {
                planSection(
                    key = "overdue",
                    items = plan.overdue,
                    dayPlacement = PlanDayPlacement.DETAIL,
                    row = planRow,
                ) {
                    PlanSectionTitle(
                        text = stringResource(Res.string.plan_overdue),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (!plan.empty)
                    item(key = "day_title") {
                        PlanSectionTitle(text = weekdayDateText(selectedDay))
                    }
                if (!plan.empty && plan.onDay.isEmpty())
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
                planSection(
                    key = "day",
                    items = plan.onDay,
                    dayPlacement = PlanDayPlacement.NONE,
                    row = planRow,
                )
                planSection(
                    key = "coming",
                    items = plan.comingUp,
                    dayPlacement = PlanDayPlacement.END,
                    row = planRow,
                ) {
                    PlanSectionTitle(text = stringResource(Res.string.plan_coming_up))
                }
                planSection(
                    key = "anytime",
                    items = plan.anytime,
                    dayPlacement = PlanDayPlacement.NONE,
                    row = planRow,
                ) {
                    PlanSectionTitle(text = stringResource(Res.string.plan_any_time))
                }
                if (completedRows.isNotEmpty()) {
                    item(key = "completed_header") {
                        SelectorButton(
                            modifier = Modifier
                                .padding(top = LoomSpacing.small)
                                .testTag("tasks_completed"),
                            text = pluralStringResource(
                                Res.plurals.plan_completed,
                                completedRows.size,
                                completedRows.size,
                            ),
                            expanded = showCompleted,
                            onClick = { onShowCompleted(!showCompleted) },
                            textStyle = MaterialTheme.typography.labelLarge,
                        )
                    }
                    if (showCompleted)
                        itemsIndexed(
                            completedRows,
                            key = { _, row -> "completed-${row.task.id}" },
                            contentType = { _, _ -> "plan_row" },
                        ) { index, row ->
                            choreRow(
                                row,
                                PlanDayPlacement.NONE,
                                index == 0,
                                index == completedRows.lastIndex,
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

private val PlanRowSpacing = LoomSpacing.extraSmall

/** One joined card of plan rows under its [title]; nothing at all when there are no [items]. */
private fun LazyListScope.planSection(
    key: String,
    items: ImmutableList<PlanItemUi>,
    dayPlacement: PlanDayPlacement,
    row: @Composable (
        item: PlanItemUi,
        dayPlacement: PlanDayPlacement,
        first: Boolean,
        last: Boolean,
    ) -> Unit,
    title: (@Composable () -> Unit)? = null,
) {
    if (items.isEmpty()) return
    if (title != null) item(key = "${key}_title") { title() }
    itemsIndexed(
        items,
        key = { _, item -> item.key },
        contentType = { _, _ -> "plan_row" },
    ) { index, item ->
        row(item, dayPlacement, index == 0, index == items.lastIndex)
    }
}

@Composable
private fun PlanSectionTitle(
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    GroupHeading(
        modifier = Modifier.padding(top = LoomSpacing.medium, bottom = 2.dp),
        text = text,
        color = color,
    )
}
