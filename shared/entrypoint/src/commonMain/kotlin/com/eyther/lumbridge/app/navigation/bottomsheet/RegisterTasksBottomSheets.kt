package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.TasksSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.settings.presentation.screen.NotificationsPrimeScreen
import com.eyther.lumbridge.features.settings.presentation.viewmodel.contracts.NotificationsPrimeScreenViewModelContract
import com.eyther.lumbridge.features.tasks.presentation.components.bottomsheet.TaskAssignBottomSheet
import com.eyther.lumbridge.features.tasks.presentation.components.bottomsheet.TaskBottomSheet
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksScreenViewModelContract
import kotlinx.datetime.LocalDate

/** A chore being written, who does it, and whether to be reminded. */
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
            onTime = viewModel::onTimeChanged,
            onDueDateEnabled = viewModel::onDueDateEnabledChanged,
            onNotificationEnabled = viewModel::onNotificationEnabledChanged,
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
            editing = state.editingTask != null,
        )
    }
    controller.registerBottomSheet<TasksSheets.Assign> {
        state.assigningTask?.let { task ->
            TaskAssignBottomSheet(
                task = task,
                members = state.members,
                userId = state.userId,
                assigneeId = state.assignDraftId,
                takesTurns = state.assignDraftTurns,
                canTakeTurns = state.assignCanTakeTurns,
                busy = state.assigning,
                onAssignee = viewModel::onAssignDraftChanged,
                onTakesTurns = viewModel::onAssignDraftTurnsChanged,
                onSave = viewModel::onAssignConfirmed,
                onDismiss = viewModel::onAssignDismissed,
            )
        }
    }
    controller.registerBottomSheet<TasksSheets.Notifications> {
        NotificationsPrimeScreen(viewModel = notificationViewModel)
    }
}
