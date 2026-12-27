package com.eyther.lumbridge.features.savings.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.eyther.lumbridge.core.presentation.components.AmountBar
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoadingForm
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.MenuRow
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.dayText
import com.eyther.lumbridge.core.presentation.resources.monthYearText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.expenses.presentation.components.MoneyEntryCard
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.MemberPickerRow
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_add_amount
import com.eyther.lumbridge.features.savings.generated.resources.savings_add_money
import com.eyther.lumbridge.features.savings.generated.resources.savings_after_this
import com.eyther.lumbridge.features.savings.generated.resources.savings_every_month
import com.eyther.lumbridge.features.savings.generated.resources.savings_every_month_forever
import com.eyther.lumbridge.features.savings.generated.resources.savings_every_month_until
import com.eyther.lumbridge.features.savings.generated.resources.savings_field_note
import com.eyther.lumbridge.features.savings.generated.resources.savings_from
import com.eyther.lumbridge.features.savings.generated.resources.savings_from_you
import com.eyther.lumbridge.features.savings.generated.resources.savings_not_ledger
import com.eyther.lumbridge.features.savings.generated.resources.savings_pick_date
import com.eyther.lumbridge.features.savings.generated.resources.savings_saved_of
import com.eyther.lumbridge.features.savings.generated.resources.savings_take_amount
import com.eyther.lumbridge.features.savings.generated.resources.savings_take_out
import com.eyther.lumbridge.features.savings.generated.resources.savings_usual_amounts
import com.eyther.lumbridge.features.savings.generated.resources.savings_when
import com.eyther.lumbridge.features.savings.generated.resources.ui_try_again
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.stringResource

/** Puts money aside for a goal, or takes some back out. Nothing moves between banks. */
@Composable
fun SavingsEntryFormScreen(
    viewModel: SavingsEntryFormScreenViewModelContract,
    onSaved: () -> Unit,
    onDate: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    LaunchedEffect(state.redirectTo) {
        when (state.redirectTo) {
            SavingsEntryFormScreenViewModelContract.RedirectTo.Saved -> {
                viewModel.onNavigationHandled()
                onSaved()
            }
            null -> Unit
        }
    }
    InnerSavingsEntryFormScreen(
        goal = state.goal,
        people = state.people,
        userId = state.userId,
        currency = state.currency,
        today = state.today,
        takingOut = state.takingOut,
        amount = state.amount,
        amountMinor = state.amountMinor,
        savedAfterMinor = state.savedAfterMinor,
        suggestions = state.suggestions,
        memberId = state.memberId,
        happenedOn = state.happenedOn,
        canRepeat = state.canRepeat,
        monthly = state.monthly,
        note = state.note,
        loading = state.loading,
        busy = state.busy,
        canSave = state.canSave,
        error = state.error,
        onAmount = viewModel::onAmountChanged,
        onAmountPicked = viewModel::onAmountPicked,
        onMember = viewModel::onMemberChanged,
        onDate = viewModel::onDateChanged,
        onOtherDate = onDate,
        onMonthly = viewModel::onMonthlyChanged,
        onNote = viewModel::onNoteChanged,
        onSave = viewModel::onSave,
        onRetry = viewModel::onRetry,
        onDismissError = viewModel::onDismissError,
    )
}

@Composable
private fun InnerSavingsEntryFormScreen(
    goal: SavingsGoalDomain?,
    people: ImmutableList<MemberDomain>,
    userId: String,
    currency: String,
    today: LocalDate,
    takingOut: Boolean,
    amount: String,
    amountMinor: Long?,
    savedAfterMinor: Long,
    suggestions: ImmutableList<Long>,
    memberId: String,
    happenedOn: LocalDate,
    canRepeat: Boolean,
    monthly: Boolean,
    note: String,
    loading: Boolean,
    busy: Boolean,
    canSave: Boolean,
    error: TextResource?,
    onAmount: (value: String) -> Unit,
    onAmountPicked: (amountMinor: Long) -> Unit,
    onMember: (memberId: String) -> Unit,
    onDate: (date: LocalDate) -> Unit,
    onOtherDate: () -> Unit,
    onMonthly: (value: Boolean) -> Unit,
    onNote: (value: String) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
) {
    Column(Modifier.fillMaxSize().imePadding().testTag("savings_entry_form_content")) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            when {
                loading -> LoadingForm()
                goal != null -> {
                    MoneyEntryCard(
                        tone = if (takingOut) LoomTone.PEACH else LoomTone.MINT,
                        amount = amount,
                        currency = currency,
                        enabled = !busy,
                        imeAction = ImeAction.Done,
                        onAmount = onAmount,
                        amountModifier = Modifier.testTag("savings_amount"),
                        header = {
                            Text(
                                text = goal.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                    GroupedSurface {
                        UsualAmountRow(
                            suggestions = suggestions,
                            amountMinor = amountMinor,
                            currency = currency,
                            enabled = !busy,
                            onAmount = onAmountPicked,
                        )
                        LoomDivider()
                        MemberPickerRow(
                            label = null,
                            title = if (memberId == userId) {
                                stringResource(Res.string.savings_from_you)
                            } else {
                                stringResource(
                                    Res.string.savings_from,
                                    people.firstOrNull { it.id == memberId }?.name.orEmpty(),
                                )
                            },
                            currentUserId = userId,
                            members = people,
                            selectedId = memberId,
                            enabled = !busy,
                            onSelected = onMember,
                        )
                        LoomDivider()
                        DayRow(
                            day = happenedOn,
                            today = today,
                            enabled = !busy,
                            onDay = onDate,
                            onOtherDay = onOtherDate,
                        )
                        if (canRepeat) {
                            LoomDivider()
                            SwitchRow(
                                modifier = Modifier.testTag("savings_monthly"),
                                title = stringResource(Res.string.savings_every_month),
                                description = goal.targetMonth?.let { month ->
                                    stringResource(
                                        Res.string.savings_every_month_until,
                                        monthYearText(month),
                                    )
                                }
                                    ?: stringResource(Res.string.savings_every_month_forever),
                                glyph = Glyph.REPEAT,
                                checked = monthly,
                                enabled = !busy,
                                onCheckedChange = onMonthly,
                            )
                        }
                    }
                    LabelledTextField(
                        modifier = Modifier.testTag("savings_note"),
                        label = stringResource(Res.string.savings_field_note),
                        value = note,
                        enabled = !busy,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                        ),
                        onValueChange = onNote,
                    )
                    AfterThisCard(
                        goal = goal,
                        savedAfterMinor = savedAfterMinor,
                        currency = currency,
                    )
                    QuietNote(
                        glyph = Glyph.MONEY,
                        text = stringResource(Res.string.savings_not_ledger),
                    )
                }
            }
            error?.let { message ->
                if (goal != null) ErrorNotice(message = message, onDismiss = onDismissError)
                else
                    RetryNotice(
                        message = message,
                        onRetry = onRetry,
                        retryText = stringResource(Res.string.ui_try_again),
                    )
            }
        }
        val label = amountMinor?.toMoney(currency = currency)?.formatted()
        LoomButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
                .testTag("save_entry"),
            text = when {
                label == null && takingOut -> stringResource(Res.string.savings_take_out)
                label == null -> stringResource(Res.string.savings_add_money)
                takingOut -> stringResource(Res.string.savings_take_amount, label)
                else -> stringResource(Res.string.savings_add_amount, label)
            },
            enabled = canSave,
            loading = busy,
            onClick = onSave,
        )
    }
}

/** Fills in a round sum, or this person's part of the plan, without typing it. */
@Composable
private fun UsualAmountRow(
    suggestions: ImmutableList<Long>,
    amountMinor: Long?,
    currency: String,
    enabled: Boolean,
    onAmount: (amountMinor: Long) -> Unit,
) {
    MenuRow(
        title = stringResource(Res.string.savings_usual_amounts),
        tag = "savings_usual",
        glyph = Glyph.MONEY,
        enabled = enabled,
    ) { onDismiss ->
        suggestions.forEach { suggestion ->
            LoomMenuItem(
                text = suggestion.toMoney(currency = currency).formattedShort(),
                selected = suggestion == amountMinor,
                onClick = {
                    onDismiss()
                    onAmount(suggestion)
                },
            )
        }
    }
}

@Composable
private fun DayRow(
    day: LocalDate,
    today: LocalDate,
    enabled: Boolean,
    onDay: (day: LocalDate) -> Unit,
    onOtherDay: () -> Unit,
) {
    val usual = listOf(today, today.minus(1, DateTimeUnit.DAY))
    MenuRow(
        title = stringResource(Res.string.savings_when),
        tag = "savings_date",
        value = dayText(day = day, today = today),
        glyph = Glyph.CALENDAR,
        enabled = enabled,
    ) { onDismiss ->
        usual.forEach { choice ->
            LoomMenuItem(
                text = dayText(day = choice, today = today),
                selected = choice == day,
                onClick = {
                    onDismiss()
                    onDay(choice)
                },
            )
        }
        LoomMenuItem(
            text = stringResource(Res.string.savings_pick_date),
            selected = day !in usual,
            onClick = {
                onDismiss()
                onOtherDay()
            },
        )
    }
}

@Composable
private fun AfterThisCard(goal: SavingsGoalDomain, savedAfterMinor: Long, currency: String) {
    val saved = maxOf(savedAfterMinor, 0).toMoney(currency = currency).formattedShort()
    val target = goal.targetMinor
    LoomCard {
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(Res.string.savings_after_this),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = if (target == null) saved
                else
                    stringResource(
                        Res.string.savings_saved_of,
                        saved,
                        target.toMoney(currency = currency).formattedShort(),
                    ),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (target != null)
            AmountBar(
                fraction = savedAfterMinor.toFloat() / target,
                color = MaterialTheme.colorScheme.primary,
            )
    }
}
