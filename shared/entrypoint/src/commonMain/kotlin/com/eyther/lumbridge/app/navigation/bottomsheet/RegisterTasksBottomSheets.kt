package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.TasksSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.settings.presentation.screen.NotificationsPrimeScreen
import com.eyther.lumbridge.features.settings.presentation.viewmodel.contracts.NotificationsPrimeScreenViewModelContract
import com.eyther.lumbridge.features.tasks.presentation.components.bottomsheet.TaskBottomSheet
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksScreenViewModelContract
import kotlinx.datetime.LocalDate

/** A chore being written, and whether to be reminded. */
@Composable
internal fun RegisterTasksBottomSheets(
    controller: BottomSheetController,
    viewModel: TasksScreenViewModelContract,
    notificationViewModel: NotificationsPrimeScreenViewModelContract,
    timeZone: String,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<TasksSheets.Task> {
        TaskBottomSheet(
            title = state.title,
            today = LocalDate.parse(state.today),
            date = state.date,
            time = state.time,
            hasDueDate = state.hasDueDate,
            notificationEnabled = state.notificationEnabled,
            recurrence = state.recurrence,
            busy = state.busy,
            formError = state.formError,
            formNotice = state.formNotice,
            timeZone = timeZone,
            onClose = viewModel::onFormClosed,
            onTitle = viewModel::onTitleChanged,
            onDate = viewModel::onDateChanged,
            onAnyTime = { viewModel.onDueDateEnabledChanged(false) },
            onReminder = viewModel::onReminderChanged,
            onRecurrence = viewModel::onRecurrenceChanged,
            onDismiss = viewModel::onDismissError,
            onAdd = viewModel::onSaveTask,
            members = state.members,
            userId = state.userId,
            assigneeId = state.assigneeId,
            takesTurns = state.takesTurns,
            canTakeTurns = state.canTakeTurns,
            onAssignee = viewModel::onAssigneeChanged,
            onTakesTurns = viewModel::onTakesTurnsChanged,
            editingTask = state.editingTask,
            onEditedCompleted = viewModel::onEditedTaskCompleted,
            onEditedSelected = viewModel::onEditedTaskSelected,
            onEditedRemoved = viewModel::onEditedTaskRemoved,
        )
    }
    controller.registerBottomSheet<TasksSheets.Notifications> {
        NotificationsPrimeScreen(viewModel = notificationViewModel)
    }
}
