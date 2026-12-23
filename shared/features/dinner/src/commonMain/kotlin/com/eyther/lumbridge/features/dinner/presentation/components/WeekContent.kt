package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.resources.dateRangeText
import com.eyther.lumbridge.core.presentation.resources.shortWeekdayText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_add_all
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_all_meals
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_cooked
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_fill
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_meals_count
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_next_week
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_nothing_planned
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_pick_meal
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_previous_week
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_things_to_buy
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_without_list
import com.eyther.lumbridge.features.dinner.presentation.mapper.cookText
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayDetailText
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayTitleText
import com.eyther.lumbridge.features.dinner.presentation.mapper.minutesText
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val DayColumnWidth = 34.dp
private val CookAvatarSize = 28.dp

/** Seven dinners, what they still need, and a way to fill the gaps. */
internal fun LazyListScope.weekItems(
    week: ImmutableList<LocalDate>,
    book: DinnerBookDomain,
    people: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    needs: ImmutableList<IngredientDomain>,
    hasEmptyDays: Boolean,
    listName: String?,
    acting: DinnerActionUi?,
    onWeek: (weeks: Int) -> Unit,
    onDay: (day: LocalDate) -> Unit,
    onAddToList: (ingredients: List<IngredientDomain>) -> Unit,
    onFill: () -> Unit,
    onMeals: () -> Unit,
) {
    item(key = "week_heading") {
        WeekHeading(first = week.first(), last = week.last(), onWeek = onWeek)
    }
    item(key = "week") {
        GroupedSurface {
            week.forEachIndexed { index, date ->
                val planned = book.day(date)
                if (index > 0) LoomDivider()
                DayRow(
                    date = date,
                    planned = planned,
                    meal = planned?.let { book.mealOn(day = it) },
                    people = people,
                    userId = userId,
                    today = today,
                    onClick = { onDay(date) },
                )
            }
        }
    }
    if (needs.isNotEmpty() && listName != null)
        item(key = "week_needs") {
            WeekNeedsCard(
                count = needs.size,
                listName = listName,
                loading = acting == DinnerActionUi.ADD_TO_LIST,
                enabled = acting == null,
                onAdd = { onAddToList(needs) },
            )
        }
    if (hasEmptyDays)
        item(key = "fill_week") {
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("fill_week"),
                text = stringResource(Res.string.dinner_fill),
                glyph = Glyph.SHUFFLE,
                loading = acting == DinnerActionUi.FILL_WEEK,
                enabled = acting == null,
                onClick = onFill,
            )
        }
    item(key = "all_meals") {
        GroupedSurface {
            NavigationRow(
                modifier = Modifier.testTag("all_meals"),
                title = stringResource(Res.string.dinner_all_meals),
                description = pluralStringResource(
                    Res.plurals.dinner_meals_count,
                    book.meals.size,
                    book.meals.size,
                ),
                glyph = Glyph.DOCUMENT,
                onClick = onMeals,
            )
        }
    }
}

@Composable
private fun WeekHeading(first: LocalDate, last: LocalDate, onWeek: (weeks: Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            modifier = Modifier.weight(1f).semantics { heading() },
            text = dateRangeText(first = first, last = last),
            style = MaterialTheme.typography.titleMedium,
        )
        HeadingAction(
            modifier = Modifier.testTag("previous_week"),
            glyph = Glyph.CHEVRON_LEFT,
            label = stringResource(Res.string.dinner_previous_week),
            onClick = { onWeek(-1) },
        )
        HeadingAction(
            modifier = Modifier.testTag("next_week"),
            glyph = Glyph.CHEVRON_RIGHT,
            label = stringResource(Res.string.dinner_next_week),
            onClick = { onWeek(1) },
        )
    }
}

@Composable
private fun DayRow(
    date: LocalDate,
    planned: DinnerDayDomain?,
    meal: MealDomain?,
    people: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isToday = date == today
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
            .testTag("dinner_day_$date"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        Column(
            modifier = Modifier.width(DayColumnWidth),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = shortWeekdayText(date.dayOfWeek),
                style = MaterialTheme.typography.labelMedium,
                color = if (isToday) colors.primary else colors.onSurfaceVariant,
            )
            Text(
                text = date.day.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = if (isToday) colors.primary else colors.onSurface,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            when {
                planned != null -> {
                    Text(
                        text = meal?.name ?: dayTitleText(day = planned),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = when {
                            planned.kind != DinnerKindDomain.MEAL ->
                                dayDetailText(day = planned).orEmpty()
                            date < today -> stringResource(Res.string.dinner_cooked)
                            else ->
                                toCookText(
                                    planned = planned,
                                    meal = meal,
                                    people = people,
                                    userId = userId,
                                )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                date < today ->
                    Text(
                        text = stringResource(Res.string.dinner_nothing_planned),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                    )
                else ->
                    Text(
                        text = stringResource(Res.string.dinner_pick_meal),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primary,
                    )
            }
        }
        val cook = people.firstOrNull { it.id == planned?.cookId }
        when {
            cook != null ->
                MemberAvatar(
                    memberId = cook.id,
                    name = cook.name,
                    picturePath = cook.avatarPath,
                    size = CookAvatarSize,
                )
            planned == null && date >= today ->
                LoomIcon(
                    modifier = Modifier.size(20.dp),
                    glyph = Glyph.PLUS,
                    tint = colors.primary,
                    decorative = true,
                )
        }
    }
}

/** "Alex cooks, 40 minutes". */
@Composable
private fun toCookText(
    planned: DinnerDayDomain,
    meal: MealDomain?,
    people: ImmutableList<MemberDomain>,
    userId: String,
): String =
    listOfNotNull(
        cookText(cookId = planned.cookId, members = people, userId = userId),
        meal?.minutes?.let { minutesText(minutes = it) },
    )
        .joinToString()

@Composable
private fun WeekNeedsCard(
    count: Int,
    listName: String,
    loading: Boolean,
    enabled: Boolean,
    onAdd: () -> Unit,
) {
    val tone = LoomColors.tone(LoomTone.MINT)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = tone.container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(LoomSpacing.content),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            LoomIcon(glyph = Glyph.SHOPPING, tint = tone.content, decorative = true)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pluralStringResource(Res.plurals.dinner_things_to_buy, count, count),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(Res.string.dinner_without_list, listName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LoomButton(
                modifier = Modifier.testTag("add_week_needs"),
                text = stringResource(Res.string.dinner_add_all),
                compact = true,
                loading = loading,
                enabled = enabled,
                onClick = onAdd,
            )
        }
    }
}
