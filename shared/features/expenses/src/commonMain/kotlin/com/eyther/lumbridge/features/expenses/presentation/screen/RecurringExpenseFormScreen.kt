package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingForm
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.generated.resources.bill_future_only
import com.eyther.lumbridge.features.expenses.generated.resources.bill_next_on
import com.eyther.lumbridge.features.expenses.generated.resources.bill_resume_hint
import com.eyther.lumbridge.features.expenses.generated.resources.form_save
import com.eyther.lumbridge.features.expenses.generated.resources.split_each
import com.eyther.lumbridge.features.expenses.generated.resources.split_participant_count
import com.eyther.lumbridge.features.expenses.generated.resources.ui_paused
import com.eyther.lumbridge.features.expenses.presentation.components.ExpenseCaptureFields
import com.eyther.lumbridge.features.expenses.presentation.components.guestQualifier
import com.eyther.lumbridge.features.expenses.presentation.mapper.billDayText
import com.eyther.lumbridge.features.expenses.presentation.mapper.paysText
import com.eyther.lumbridge.features.expenses.presentation.mapper.splitMethodTitle
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.MemberPickerRow
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RecurringExpenseFormScreen(
    viewModel: RecurringExpenseFormScreenViewModelContract,
    onSaved: () -> Unit,
    onDeleted: () -> Unit,
    onDate: () -> Unit,
    onSplit: (amountMinor: Long) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    LaunchedEffect(state.redirectTo) {
        when (state.redirectTo) {
            RecurringExpenseFormScreenViewModelContract.RedirectTo.Saved -> {
                viewModel.onNavigationHandled()
                onSaved()
            }
            RecurringExpenseFormScreenViewModelContract.RedirectTo.Deleted -> {
                viewModel.onNavigationHandled()
                onDeleted()
            }
            null -> Unit
        }
    }
    InnerRecurringExpenseFormScreen(
        title = state.title,
        amount = state.amount,
        currency = state.currency,
        paidBy = state.paidBy,
        userId = state.userId,
        members = state.payerMembers,
        split = state.split,
        nextOn = state.nextOn,
        billDay = state.billDay,
        equalShare = state.equalShare,
        loading = state.loading,
        ready = state.rule != null,
        busy = state.busy,
        canEdit = state.canEdit,
        isPaused = state.isPaused,
        canSave = state.canSave,
        error = state.error,
        notice = state.notice,
        splitEnabled = state.amountMinor != null,
        onTitle = viewModel::onTitleChanged,
        onAmount = viewModel::onAmountChanged,
        onPayer = viewModel::onPayerChanged,
        onDate = onDate,
        onSplit = { state.amountMinor?.let(onSplit) },
        onSave = viewModel::onSave,
        onRetry = viewModel::onRetry,
        onDismiss = viewModel::onDismissError,
    )
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            confirmationTag = "confirm_delete_recurring",
            error = state.deleteError,
            onConfirm = viewModel::onDeleteConfirmed,
            onDismiss = viewModel::onDeleteDismissed,
        )
    }
}

@Composable
private fun InnerRecurringExpenseFormScreen(
    title: String,
    amount: String,
    currency: String,
    paidBy: String,
    userId: String,
    members: ImmutableList<MemberDomain>,
    split: ExpenseSplitSelectionDomain,
    nextOn: LocalDate?,
    billDay: Int?,
    equalShare: String?,
    loading: Boolean,
    ready: Boolean,
    busy: Boolean,
    canEdit: Boolean,
    isPaused: Boolean,
    canSave: Boolean,
    splitEnabled: Boolean,
    error: TextResource?,
    notice: TextResource?,
    onTitle: (title: String) -> Unit,
    onAmount: (amount: String) -> Unit,
    onPayer: (memberId: String) -> Unit,
    onDate: () -> Unit,
    onSplit: () -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(Modifier.fillMaxSize().imePadding().testTag("recurring_form_content")) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            when {
                loading -> LoadingForm()
                ready -> {
                    ExpenseCaptureFields(
                        tone = LoomTone.SKY,
                        amount = amount,
                        title = title,
                        currency = currency,
                        enabled = canEdit,
                        onAmount = onAmount,
                        onTitle = onTitle,
                    )
                    GroupedSurface {
                        MemberPickerRow(
                            label = null,
                            title = paysText(
                                name = members.firstOrNull { it.id == paidBy }?.name,
                                isYou = paidBy == userId,
                            ),
                            currentUserId = userId,
                            members = members,
                            qualifier = guestQualifier(),
                            selectedId = paidBy,
                            onSelected = onPayer,
                            enabled = canEdit,
                        )
                        LoomDivider()
                        NavigationRow(
                            modifier = Modifier.testTag("recurring_split"),
                            title = splitMethodTitle(split.method),
                            description = equalShare
                                ?.let { stringResource(Res.string.split_each, it) }
                                ?: pluralStringResource(
                                    Res.plurals.split_participant_count,
                                    split.participants.size,
                                    split.participants.size,
                                ),
                            glyph = Glyph.HOUSEHOLD,
                            onClick = onSplit,
                            enabled = canEdit && splitEnabled,
                        )
                        LoomDivider()
                        NavigationRow(
                            modifier = Modifier.testTag("recurring_date"),
                            title = billDay?.let { billDayText(it) }.orEmpty(),
                            description = if (isPaused) {
                                stringResource(Res.string.ui_paused)
                            } else {
                                nextOn?.let {
                                    stringResource(
                                        Res.string.bill_next_on,
                                        calendarDateText(day = it.day, month = it.month),
                                    )
                                }
                            },
                            glyph = Glyph.CALENDAR,
                            onClick = onDate,
                            enabled = canEdit,
                        )
                    }
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = LoomSpacing.content),
                        text = stringResource(
                            if (isPaused) {
                                Res.string.bill_resume_hint
                            } else {
                                Res.string.bill_future_only
                            },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            notice?.let { DraftNotice(message = it) }
            error?.let { ErrorNotice(message = it, onDismiss = if (ready) onDismiss else null) }
            if (!ready && !loading)
                LoomSecondaryButton(
                    text = stringResource(Res.string.balance_retry),
                    onClick = onRetry,
                )
        }
        LoomButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
                .testTag("save_recurring"),
            text = stringResource(Res.string.form_save),
            onClick = onSave,
            enabled = canSave,
            loading = busy,
        )
    }
}
