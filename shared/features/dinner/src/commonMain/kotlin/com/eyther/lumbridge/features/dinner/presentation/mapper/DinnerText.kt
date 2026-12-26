package com.eyther.lumbridge.features.dinner.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.dayText
import com.eyther.lumbridge.core.presentation.resources.joinedText
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_cooks
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_days_ago
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_everyones
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_favourite_of
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_last_cooked
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_loved_by
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_minutes
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_never
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_weeks_ago
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_yesterday
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_you_cook
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_you_inside
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_your_favourite
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val COUNT_WEEKS_FROM = 14
private const val WRITE_DATE_FROM = 70

/** "30 minutes, last cooked 3 weeks ago". */
@Composable
internal fun mealSummaryText(meal: MealDomain, book: DinnerBookDomain, today: LocalDate): String {
    val last = book.cookedOn(meal = meal, today = today).firstOrNull()?.day
    return listOfNotNull(
        meal.minutes?.let { minutesText(minutes = it) },
        if (last == null) stringResource(Res.string.dinner_never)
        else stringResource(Res.string.dinner_last_cooked, agoText(day = last, today = today)),
    )
        .joinToString()
}

@Composable
internal fun minutesText(minutes: Int): String =
    pluralStringResource(Res.plurals.dinner_minutes, minutes, minutes)

@Composable
private fun agoText(day: LocalDate, today: LocalDate): String {
    val days = day.daysUntil(today)
    return when {
        days <= 1 -> stringResource(Res.string.dinner_yesterday)
        days < COUNT_WEEKS_FROM -> pluralStringResource(Res.plurals.dinner_days_ago, days, days)
        days < WRITE_DATE_FROM -> {
            val weeks = days / WEEK_DAYS
            pluralStringResource(Res.plurals.dinner_weeks_ago, weeks, weeks)
        }
        else -> dayText(day = day, today = today)
    }
}

/** Whose favourite it is, or null when nobody said so. */
@Composable
internal fun favouriteText(fans: List<MemberDomain>, peopleCount: Int, userId: String): String? =
    when {
        fans.isEmpty() -> null
        fans.size == peopleCount && peopleCount > 1 -> stringResource(Res.string.dinner_everyones)
        fans.size > 1 ->
            stringResource(
                Res.string.dinner_loved_by,
                joinedText(
                    fans.map { fan ->
                        if (fan.id == userId) stringResource(Res.string.dinner_you_inside)
                        else fan.name
                    },
                ),
            )
        fans.first().id == userId -> stringResource(Res.string.dinner_your_favourite)
        else -> stringResource(Res.string.dinner_favourite_of, fans.first().name)
    }

@Composable
internal fun cookText(cookId: String?, members: List<MemberDomain>, userId: String): String? =
    cookText(cook = members.firstOrNull { it.id == cookId }, isMine = cookId == userId)

/** "Alex cooks", or null when nobody does. [isMine] says the user does. */
@Composable
fun cookText(cook: MemberDomain?, isMine: Boolean): String? =
    when {
        isMine -> stringResource(Res.string.dinner_you_cook)
        cook != null -> stringResource(Res.string.dinner_cooks, cook.name)
        else -> null
    }

/** "Alex cooks, 40 minutes". */
@Composable
internal fun toCookText(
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
