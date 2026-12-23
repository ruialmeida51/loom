package com.eyther.lumbridge.features.dinner.presentation.mapper

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.dayText
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_and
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
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val WEEK_DAYS = 7
private const val COUNT_WEEKS_FROM = 14
private const val WRITE_DATE_FROM = 70

/** "30 minutes, last cooked 3 weeks ago". */
@Composable
internal fun mealSummaryText(meal: MealDomain, book: DinnerBookDomain, today: LocalDate): String {
    val last = book.timesCooked(meal = meal, today = today).firstOrNull()?.day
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
internal fun favouriteText(fans: List<MemberDomain>, people: Int, userId: String): String? =
    when {
        fans.isEmpty() -> null
        fans.size == people && people > 1 -> stringResource(Res.string.dinner_everyones)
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

/** "Rice", "Rice and onions" or "Rice, onions and garlic". */
@Composable
internal fun joinedText(parts: List<String>): String =
    if (parts.size < 2) parts.firstOrNull().orEmpty()
    else
        stringResource(Res.string.dinner_and, parts.dropLast(1).joinToString(), parts.last())

@Composable
internal fun cookText(cookId: String?, members: List<MemberDomain>, userId: String): String? {
    if (cookId == userId) return stringResource(Res.string.dinner_you_cook)
    return members
        .firstOrNull { it.id == cookId }
        ?.let { stringResource(Res.string.dinner_cooks, it.name) }
}
