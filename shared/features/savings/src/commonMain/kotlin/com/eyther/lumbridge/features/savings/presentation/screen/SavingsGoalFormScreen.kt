package com.eyther.lumbridge.features.savings.presentation.screen

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoadingForm
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.ToneNotice
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.monthYearText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsIconDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_create
import com.eyther.lumbridge.features.savings.generated.resources.savings_field_amount
import com.eyther.lumbridge.features.savings.generated.resources.savings_field_name
import com.eyther.lumbridge.features.savings.generated.resources.savings_field_when
import com.eyther.lumbridge.features.savings.generated.resources.savings_hint_alone
import com.eyther.lumbridge.features.savings.generated.resources.savings_hint_shared
import com.eyther.lumbridge.features.savings.generated.resources.savings_no_date
import com.eyther.lumbridge.features.savings.generated.resources.savings_remind
import com.eyther.lumbridge.features.savings.generated.resources.savings_remind_text
import com.eyther.lumbridge.features.savings.generated.resources.savings_save
import com.eyther.lumbridge.features.savings.generated.resources.savings_shared_note
import com.eyther.lumbridge.features.savings.generated.resources.savings_two
import com.eyther.lumbridge.features.savings.generated.resources.ui_try_again
import com.eyther.lumbridge.features.savings.presentation.mapper.glyph
import com.eyther.lumbridge.features.savings.presentation.mapper.label
import com.eyther.lumbridge.features.savings.presentation.mapper.tone
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalFormScreenViewModelContract
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val IconChoiceSize = 48.dp
private val IconChoiceRing = 58.dp

/** Starts or edits a goal. Everyone at home sees it. */
@Composable
fun SavingsGoalFormScreen(
    viewModel: SavingsGoalFormScreenViewModelContract,
    onSaved: () -> Unit,
    onMonth: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    LaunchedEffect(state.redirectTo) {
        when (state.redirectTo) {
            SavingsGoalFormScreenViewModelContract.RedirectTo.Saved -> {
                viewModel.onNavigationHandled()
                onSaved()
            }
            null -> Unit
        }
    }
    InnerSavingsGoalFormScreen(
        ready = state.goal != null,
        isNew = state.isNew,
        name = state.name,
        amount = state.amount,
        icon = state.icon,
        targetMonth = state.targetMonth,
        remindMonthly = state.remindMonthly,
        monthlyMinor = state.monthlyMinor,
        peopleCount = state.peopleCount,
        currency = state.currency,
        loading = state.loading,
        busy = state.busy,
        canSave = state.canSave,
        error = state.error,
        notice = state.notice,
        onName = viewModel::onNameChanged,
        onAmount = viewModel::onAmountChanged,
        onIcon = viewModel::onIconChanged,
        onMonth = onMonth,
        onRemind = viewModel::onRemindChanged,
        onSave = viewModel::onSave,
        onRetry = viewModel::onRetry,
        onDismissError = viewModel::onDismissError,
    )
}

@Composable
private fun InnerSavingsGoalFormScreen(
    ready: Boolean,
    isNew: Boolean,
    name: String,
    amount: String,
    icon: SavingsIconDomain,
    targetMonth: LocalDate?,
    remindMonthly: Boolean,
    monthlyMinor: Long?,
    peopleCount: Int,
    currency: String,
    loading: Boolean,
    busy: Boolean,
    canSave: Boolean,
    error: TextResource?,
    notice: TextResource?,
    onName: (value: String) -> Unit,
    onAmount: (value: String) -> Unit,
    onIcon: (value: SavingsIconDomain) -> Unit,
    onMonth: () -> Unit,
    onRemind: (value: Boolean) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
) {
    Column(Modifier.fillMaxSize().imePadding().testTag("savings_goal_form_content")) {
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
                    GoalIcons(selected = icon, enabled = !busy, onSelected = onIcon)
                    LabelledTextField(
                        modifier = Modifier.testTag("goal_name"),
                        label = stringResource(Res.string.savings_field_name),
                        value = name,
                        enabled = !busy,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next,
                        ),
                        onValueChange = onName,
                    )
                    LabelledTextField(
                        modifier = Modifier.testTag("goal_amount"),
                        label = stringResource(Res.string.savings_field_amount),
                        value = amount,
                        enabled = !busy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        trailingIcon = {
                            Text(
                                text = MoneyDomain.symbol(currency),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        onValueChange = onAmount,
                    )
                    GroupedSurface {
                        NavigationRow(
                            modifier = Modifier.testTag("goal_month"),
                            title = stringResource(Res.string.savings_field_when),
                            value = targetMonth?.let { monthYearText(it) }
                                ?: stringResource(Res.string.savings_no_date),
                            glyph = Glyph.CALENDAR,
                            enabled = !busy,
                            onClick = onMonth,
                        )
                        LoomDivider()
                        SwitchRow(
                            modifier = Modifier.testTag("goal_remind"),
                            title = stringResource(Res.string.savings_remind),
                            description = stringResource(Res.string.savings_remind_text),
                            glyph = Glyph.BELL,
                            checked = remindMonthly,
                            enabled = !busy,
                            onCheckedChange = onRemind,
                        )
                    }
                    monthlyMinor?.let { monthly ->
                        ToneNotice(
                            tone = LoomTone.MINT,
                            glyph = Glyph.BULB,
                            text = planHintText(
                                monthlyMinor = monthly,
                                peopleCount = peopleCount,
                                currency = currency,
                            ),
                        )
                    }
                    QuietNote(
                        glyph = Glyph.HOUSEHOLD,
                        text = stringResource(Res.string.savings_shared_note),
                    )
                }
            }
            notice?.let { DraftNotice(message = it) }
            error?.let { message ->
                if (ready) ErrorNotice(message = message, onDismiss = onDismissError)
                else
                    RetryNotice(
                        message = message,
                        onRetry = onRetry,
                        retryText = stringResource(Res.string.ui_try_again),
                    )
            }
        }
        LoomButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
                .testTag("save_goal"),
            text = stringResource(
                if (isNew) Res.string.savings_create else Res.string.savings_save,
            ),
            enabled = canSave,
            loading = busy,
            onClick = onSave,
        )
    }
}

@Composable
private fun planHintText(monthlyMinor: Long, peopleCount: Int, currency: String): String {
    val monthly = monthlyMinor.toMoney(currency = currency).formattedShort()
    if (peopleCount < 2) return stringResource(Res.string.savings_hint_alone, monthly)
    return stringResource(
        Res.string.savings_hint_shared,
        monthly,
        SavingsGoalDomain.shareMinor(monthlyMinor = monthlyMinor, people = peopleCount)
            .toMoney(currency = currency)
            .formattedShort(),
        if (peopleCount == 2) stringResource(Res.string.savings_two) else peopleCount.toString(),
    )
}

@Composable
private fun GoalIcons(
    selected: SavingsIconDomain,
    enabled: Boolean,
    onSelected: (value: SavingsIconDomain) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SavingsIconDomain.entries.forEach { icon ->
            val label = stringResource(icon.label())
            val ring = if (icon == selected) MaterialTheme.colorScheme.primary
            else Color.Transparent
            Box(
                modifier = Modifier
                    .size(IconChoiceRing)
                    .clip(MaterialTheme.shapes.large)
                    .border(2.dp, ring, MaterialTheme.shapes.large)
                    .selectable(
                        selected = icon == selected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onSelected(icon) },
                    )
                    .semantics { contentDescription = label }
                    .testTag("goal_icon_${icon.name}"),
                contentAlignment = Alignment.Center,
            ) {
                IconTile(glyph = icon.glyph(), size = IconChoiceSize, tone = icon.tone())
            }
        }
    }
}
