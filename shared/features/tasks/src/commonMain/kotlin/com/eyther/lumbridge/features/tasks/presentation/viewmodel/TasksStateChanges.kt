package com.eyther.lumbridge.features.tasks.presentation.viewmodel

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.presentation.mapper.toTasksTextResource
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksState
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.datetime.LocalDate

/** Moves on to a new day, taking the calendar along unless the user is looking at another one. */
internal fun TasksState.withToday(value: String): TasksState {
    val old = LocalDate.parse(today)
    val new = LocalDate.parse(value)
    return copy(
        today = value,
        selectedDay = if (selectedDay == old) new else selectedDay,
        anchorDay = if (anchorDay == old) new else anchorDay,
    )
}

/** Goes back to everyone's chores once the chosen person has left, or nobody else is there. */
internal fun TasksState.withMembers(members: List<MemberDomain>): TasksState {
    val canStay = members.size > 1 && members.any { it.id == personId }
    return copy(
        members = members,
        personId = if (canStay) personId else null,
    )
}

internal fun Map<String, AppResult<Unit>>.failedIds(): Set<String> =
    filterValues { it is AppResult.Failure }.keys

/** What somebody else changed meanwhile. Trying again would not help, so it is let go. */
internal fun Map<String, AppResult<Unit>>.changedIds(): Set<String> =
    filterValues { it.errorOrNull() is TaskError.Changed }.keys

private fun Map<String, AppResult<Unit>>.firstError(): TextResource? =
    values.firstNotNullOfOrNull { it.errorOrNull() }?.toTasksTextResource()

/** A repeating chore moves on to its next day instead of staying completed. */
internal fun List<TaskDomain>.withCompletion(
    ids: Set<String>,
    completed: Boolean,
): List<TaskDomain> =
    map { task ->
        if (task.id in ids && task.recurrence == TaskRecurrenceDomain.NONE)
            task.copy(
                completed = completed,
            )
        else task
    }

/** Keeps only [ids] chosen, and stops choosing when none are left. */
internal fun TasksState.withSelection(ids: Set<String>): TasksState =
    copy(
        selecting = selecting && ids.isNotEmpty(),
        selectedIds = ids.toPersistentSet(),
        selectionError = null,
    )

/**
 * The confirmation closes once everything is gone; what failed stays in it to try again. A chore
 * that was reopened before it could be cleared stays in the plan, and is only an error when there
 * is nothing else to tell.
 */
internal fun TasksState.withDeleted(results: Map<String, AppResult<Unit>>): TasksState {
    val changed = results.changedIds()
    val failed = results.failedIds() - changed
    val deleted = results.keys - failed - changed
    return withSelection(ids = failed).copy(
        items = items.filterNot { it.id in deleted },
        removingIds = removingIds.removeAll(results.keys),
        deletingTasks = deletingTasks.filter { it.id in failed },
        deleteError = results.filterKeys { it in failed }.firstError(),
        error = if (changed == results.keys) results.firstError() else error,
    )
}

internal fun TasksState.withCompleted(results: Map<String, AppResult<Unit>>): TasksState {
    val failed = results.failedIds()
    return withSelection(ids = failed).copy(
        items = items.withCompletion(ids = results.keys - failed, completed = true),
        completingIds = completingIds.removeAll(results.keys),
        completingSelection = false,
        selectionError = results.firstError(),
    )
}
