package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.resources.shortWeekdayText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_cooked
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_nothing_planned
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_pick_meal
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayDetailText
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayTitleText
import com.eyther.lumbridge.features.dinner.presentation.mapper.toCookText
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val DayColumnWidth = 34.sp // Grows with the text, so a weekday never breaks.
private val CookAvatarSize = 28.dp

/** A dinner a day in one card. Tapping a day plans it. */
@Composable
internal fun DinnerDays(
    days: ImmutableList<LocalDate>,
    book: DinnerBookDomain,
    people: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    onDay: (day: LocalDate) -> Unit,
) {
    GroupedSurface {
        days.forEachIndexed { index, date ->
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
            modifier = Modifier.width(with(LocalDensity.current) { DayColumnWidth.toDp() }),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = shortWeekdayText(date.dayOfWeek),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = date.day.toString(),
                style = MaterialTheme.typography.titleMedium,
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
