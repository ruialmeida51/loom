package com.eyther.lumbridge.features.savings.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomSoftButton
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.SectionTitle
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.resources.dayText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_add_money
import com.eyther.lumbridge.features.savings.generated.resources.savings_added
import com.eyther.lumbridge.features.savings.generated.resources.savings_delete
import com.eyther.lumbridge.features.savings.generated.resources.savings_entry_note
import com.eyther.lumbridge.features.savings.generated.resources.savings_entry_options
import com.eyther.lumbridge.features.savings.generated.resources.savings_former
import com.eyther.lumbridge.features.savings.generated.resources.savings_goal_reached
import com.eyther.lumbridge.features.savings.generated.resources.savings_gone
import com.eyther.lumbridge.features.savings.generated.resources.savings_in_and_out
import com.eyther.lumbridge.features.savings.generated.resources.savings_monthly_by
import com.eyther.lumbridge.features.savings.generated.resources.savings_no_entries
import com.eyther.lumbridge.features.savings.generated.resources.savings_of
import com.eyther.lumbridge.features.savings.generated.resources.savings_schedule_next
import com.eyther.lumbridge.features.savings.generated.resources.savings_take_out
import com.eyther.lumbridge.features.savings.generated.resources.savings_took
import com.eyther.lumbridge.features.savings.generated.resources.savings_whenever
import com.eyther.lumbridge.features.savings.generated.resources.savings_you_added
import com.eyther.lumbridge.features.savings.generated.resources.savings_you_took
import com.eyther.lumbridge.features.savings.generated.resources.savings_your_schedule
import com.eyther.lumbridge.features.savings.generated.resources.ui_try_again
import com.eyther.lumbridge.features.savings.presentation.components.SavingsPeopleCard
import com.eyther.lumbridge.features.savings.presentation.components.SavingsRing
import com.eyther.lumbridge.features.savings.presentation.mapper.monthInYearText
import com.eyther.lumbridge.features.savings.presentation.mapper.overdueText
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalScreenViewModelContract.RedirectTo
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val PersonAvatarSize = 32.dp

/** One goal: how far along it is, who put what aside, and every time money went in or out. */
@Composable
fun SavingsGoalScreen(
    viewModel: SavingsGoalScreenViewModelContract,
    onAddMoney: () -> Unit,
    onTakeOut: () -> Unit,
    onDeleted: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HandleRedirects(
        redirectTo = state.redirectTo,
        onDeleted = onDeleted,
        onHandled = viewModel::onNavigationHandled,
    )
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            SuccessSnackbar(message = state.feedback, onDismiss = viewModel::onFeedbackDismissed)
        },
    ) {
        InnerSavingsGoalScreen(
            goal = state.goal,
            members = state.members,
            userId = state.userId,
            currency = state.currency,
            today = state.today,
            loading = state.loading,
            busy = state.busy,
            loadError = state.loadError,
            error = state.scheduleError,
            onRetry = viewModel::onRefresh,
            onAddMoney = onAddMoney,
            onTakeOut = onTakeOut,
            onStopSchedule = viewModel::onStopSchedule,
            onDeleteEntry = viewModel::onDeleteEntry,
            onDismissError = viewModel::onDismissScheduleError,
        )
    }
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            confirmationTag = "confirm_delete_savings",
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete,
            error = state.deleteError,
        )
    }
}

@Composable
private fun HandleRedirects(
    redirectTo: RedirectTo?,
    onDeleted: () -> Unit,
    onHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        when (redirectTo) {
            is RedirectTo.Deleted -> {
                onDeleted()
                onHandled()
            }
            null -> Unit
        }
    }
}

@Composable
private fun InnerSavingsGoalScreen(
    goal: SavingsGoalDomain?,
    members: ImmutableList<MemberDomain>,
    userId: String,
    currency: String,
    today: LocalDate,
    loading: Boolean,
    busy: Boolean,
    loadError: TextResource?,
    error: TextResource?,
    onRetry: () -> Unit,
    onAddMoney: () -> Unit,
    onTakeOut: () -> Unit,
    onStopSchedule: () -> Unit,
    onDeleteEntry: (entry: SavingsEntryDomain) -> Unit,
    onDismissError: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f).testTag("savings_goal_content"),
            contentPadding = PaddingValues(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            loadError?.let { message ->
                item(key = "load_error") {
                    RetryNotice(
                        message = message,
                        onRetry = onRetry,
                        retryText = stringResource(Res.string.ui_try_again),
                    )
                }
            }
            if (goal == null) {
                item(key = "missing") {
                    when {
                        loading -> LoadingRows()
                        // It may well be there; the notice above says why it isn't shown.
                        loadError != null -> Unit
                        else ->
                            Text(
                                text = stringResource(Res.string.savings_gone),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                    }
                }
                return@LazyColumn
            }
            item(key = "progress") {
                GoalProgress(goal = goal, currency = currency, today = today)
            }
            error?.let { message ->
                item(key = "error") { ErrorNotice(message = message, onDismiss = onDismissError) }
            }
            val shares = goal.savedByMember()
            if (shares.isNotEmpty())
                item(key = "people") {
                    SavingsPeopleCard(
                        shares = shares.toImmutableList(),
                        members = members,
                        userId = userId,
                        currency = currency,
                    )
                }
            goal.schedules
                .firstOrNull { it.memberId == userId }
                ?.let { schedule ->
                    item(key = "schedule") {
                        GroupedSurface {
                            SwitchRow(
                                modifier = Modifier.testTag("savings_schedule"),
                                title = stringResource(
                                    Res.string.savings_your_schedule,
                                    schedule.amountMinor
                                        .toMoney(currency = currency)
                                        .formattedShort(),
                                ),
                                description = stringResource(
                                    Res.string.savings_schedule_next,
                                    calendarDateText(
                                        day = schedule.nextOn.day,
                                        month = schedule.nextOn.month,
                                    ),
                                ),
                                glyph = Glyph.REPEAT,
                                checked = true,
                                enabled = !busy,
                                onCheckedChange = { onStopSchedule() },
                            )
                        }
                    }
                }
            item(key = "entries_title") {
                SectionTitle(title = stringResource(Res.string.savings_in_and_out))
            }
            if (goal.entries.isEmpty())
                item(key = "no_entries") {
                    Text(
                        text = stringResource(Res.string.savings_no_entries),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            else
                item(key = "entries") {
                    GroupedSurface {
                        goal.entries.forEachIndexed { index, entry ->
                            if (index > 0) LoomDivider()
                            EntryRow(
                                entry = entry,
                                member = members.firstOrNull { it.id == entry.memberId },
                                isYou = entry.memberId == userId,
                                currency = currency,
                                today = today,
                                onDelete = { onDeleteEntry(entry) },
                            )
                        }
                    }
                }
        }
        if (goal != null)
            Row(
                modifier = Modifier.padding(
                    horizontal = LoomSpacing.content,
                    vertical = LoomSpacing.medium,
                ),
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            ) {
                LoomButton(
                    modifier = Modifier.weight(1f).testTag("goal_add_money"),
                    text = stringResource(Res.string.savings_add_money),
                    onClick = onAddMoney,
                )
                LoomSoftButton(
                    modifier = Modifier.testTag("goal_take_out"),
                    text = stringResource(Res.string.savings_take_out),
                    enabled = goal.savedMinor > 0,
                    onClick = onTakeOut,
                )
            }
    }
}

@Composable
private fun GoalProgress(goal: SavingsGoalDomain, currency: String, today: LocalDate) {
    val monthly = goal.monthlyMinor(today = today)
    val month = goal.targetMonth
    val overdue = overdueText(goal = goal, currency = currency, today = today)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        SavingsRing(
            progress = goal.progress ?: 0f,
            saved = goal.savedMinor.toMoney(currency = currency).formattedShort(),
            of = goal.targetMinor?.let { target ->
                stringResource(
                    Res.string.savings_of,
                    target.toMoney(currency = currency).formattedShort(),
                )
            },
        )
        Text(
            text = when {
                goal.reached -> stringResource(Res.string.savings_goal_reached)
                overdue != null -> overdue
                monthly != null && month != null ->
                    stringResource(
                        Res.string.savings_monthly_by,
                        monthly.toMoney(currency = currency).formattedShort(),
                        monthInYearText(date = month, today = today),
                    )
                else -> stringResource(Res.string.savings_whenever)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun EntryRow(
    entry: SavingsEntryDomain,
    member: MemberDomain?,
    isYou: Boolean,
    currency: String,
    today: LocalDate,
    onDelete: () -> Unit,
) {
    val tookOut = entry.amountMinor < 0
    val name = member?.name ?: stringResource(Res.string.savings_former)
    val day = dayText(day = entry.happenedOn, today = today)
    val title = when {
        isYou && tookOut -> stringResource(Res.string.savings_you_took)
        isYou -> stringResource(Res.string.savings_you_added)
        tookOut -> stringResource(Res.string.savings_took, name)
        else -> stringResource(Res.string.savings_added, name)
    }
    Row(
        modifier = Modifier.padding(
            start = LoomSpacing.content,
            top = LoomSpacing.small,
            bottom = LoomSpacing.small,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        MemberAvatar(
            memberId = entry.memberId,
            name = member?.name,
            picturePath = member?.avatarPath,
            size = PersonAvatarSize,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (entry.note.isEmpty()) day
                else stringResource(Res.string.savings_entry_note, day, entry.note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = entry.amountMinor.toMoney(currency = currency).formatted(),
            style = MaterialTheme.typography.titleMedium,
            color = if (tookOut) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary,
        )
        ActionMenu(
            contentDescription = stringResource(Res.string.savings_entry_options, title),
            items = listOf(
                ActionMenuItem(
                    text = TextResource.Resource(Res.string.savings_delete),
                    onClick = onDelete,
                    destructive = true,
                ),
            ),
        )
    }
}
