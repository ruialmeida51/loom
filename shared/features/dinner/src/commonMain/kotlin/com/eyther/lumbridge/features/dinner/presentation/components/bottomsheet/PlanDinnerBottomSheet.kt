package com.eyther.lumbridge.features.dinner.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupLabel
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.components.PillRow
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.shortWeekdayText
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_away
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_kind_meal
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_kind_nothing
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_leftovers
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_minutes_short
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_plan_title
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_title_away
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_title_leftovers
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_tonight
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_which_day
import com.eyther.lumbridge.features.dinner.presentation.mapper.cookText
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPlanUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.MemberPickerRow
import kotlin.time.Duration.Companion.minutes
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource

private val MealListHeight = 300.dp
private const val DAYS_AHEAD = 14

/** Decides one evening: which meal and who cooks it, leftovers, a night away, or nothing. */
@Composable
fun PlanDinnerBottomSheet(
    plan: DinnerPlanUi,
    book: DinnerBookDomain,
    people: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    busy: Boolean,
    error: TextResource?,
    onPlan: (plan: DinnerPlanUi) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
) {
    FormBottomSheet(
        title = if (plan.choosesDay)
            stringResource(
                Res.string.dinner_plan_title,
                plan.mealKey?.let { book.meal(key = it) }?.name.orEmpty(),
            )
        else weekdayDateText(plan.day),
        onAction = onSave,
        onDismiss = onClose,
        actionEnabled = plan.complete,
        busy = busy,
        actionModifier = Modifier.testTag("save_plan"),
    ) {
        if (plan.choosesDay)
            DayChoice(selected = plan.day, today = today, busy = busy) { day ->
                onPlan(plan.copy(day = day))
            }
        else
            KindChoice(selected = plan.kind, busy = busy) { kind -> onPlan(plan.copy(kind = kind)) }
        when (plan.kind) {
            DinnerKindDomain.MEAL -> {
                GroupedSurface {
                    MemberPickerRow(
                        modifier = Modifier.testTag("plan_cook"),
                        label = null,
                        title = cookText(cookId = plan.cookId, members = people, userId = userId),
                        members = people,
                        selectedId = plan.cookId,
                        currentUserId = userId,
                        enabled = !busy,
                        onSelected = { onPlan(plan.copy(cookId = it)) },
                    )
                }
                if (!plan.choosesDay)
                    MealChoice(
                        meals = book.meals.toImmutableList(),
                        selectedKey = plan.mealKey,
                        busy = busy,
                        onSelected = { onPlan(plan.copy(mealKey = it)) },
                    )
            }
            DinnerKindDomain.LEFTOVERS, DinnerKindDomain.AWAY ->
                LabelledTextField(
                    modifier = Modifier.testTag("plan_title"),
                    label = stringResource(
                        if (plan.kind == DinnerKindDomain.AWAY) Res.string.dinner_title_away
                        else Res.string.dinner_title_leftovers,
                    ),
                    value = plan.title,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                    ),
                    onValueChange = { onPlan(plan.copy(title = it)) },
                )
            null -> Unit
        }
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
    }
}

@Composable
private fun DayChoice(
    selected: LocalDate,
    today: LocalDate,
    busy: Boolean,
    onSelected: (day: LocalDate) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        GroupLabel(text = stringResource(Res.string.dinner_which_day))
        PillRow {
            repeat(DAYS_AHEAD) { index ->
                val day = today.plus(index, DateTimeUnit.DAY)
                PillChip(
                    modifier = Modifier.testTag("plan_day_$day"),
                    text = if (index == 0) stringResource(Res.string.dinner_tonight)
                    else "${shortWeekdayText(day.dayOfWeek)} ${day.day}",
                    selected = day == selected,
                    role = Role.RadioButton,
                    enabled = !busy,
                    onClick = { onSelected(day) },
                )
            }
        }
    }
}

@Composable
private fun KindChoice(
    selected: DinnerKindDomain?,
    busy: Boolean,
    onSelected: (kind: DinnerKindDomain?) -> Unit,
) {
    PillRow {
        (DinnerKindDomain.entries + null).forEach { kind ->
            PillChip(
                modifier = Modifier.testTag("plan_kind_${kind?.name ?: "NOTHING"}"),
                text = stringResource(
                    when (kind) {
                        DinnerKindDomain.MEAL -> Res.string.dinner_kind_meal
                        DinnerKindDomain.LEFTOVERS -> Res.string.dinner_leftovers
                        DinnerKindDomain.AWAY -> Res.string.dinner_away
                        null -> Res.string.dinner_kind_nothing
                    },
                ),
                selected = kind == selected,
                role = Role.RadioButton,
                enabled = !busy,
                onClick = { onSelected(kind) },
            )
        }
    }
}

@Composable
private fun MealChoice(
    meals: ImmutableList<MealDomain>,
    selectedKey: String?,
    busy: Boolean,
    onSelected: (mealKey: String) -> Unit,
) {
    GroupedSurface {
        LazyColumn(Modifier.heightIn(max = MealListHeight).selectableGroup()) {
            itemsIndexed(items = meals, key = { _, meal -> meal.key }) { index, meal ->
                if (index > 0) LoomDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = meal.key == selectedKey,
                            enabled = !busy,
                            role = Role.RadioButton,
                            onClick = { onSelected(meal.key) },
                        )
                        .testTag("plan_meal_${meal.name}")
                        .padding(end = LoomSpacing.content),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CheckCircle(
                        checked = meal.key == selectedKey,
                        onCheckedChange = null,
                        muted = false,
                    )
                    Text(
                        modifier = Modifier.weight(1f),
                        text = meal.name,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    meal.minutes?.let { minutes ->
                        Text(
                            text = stringResource(Res.string.dinner_minutes_short, minutes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
