package com.eyther.lumbridge.features.savings.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.calendarMonthText
import com.eyther.lumbridge.core.presentation.resources.monthYearText
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_monthly_alone
import com.eyther.lumbridge.features.savings.generated.resources.savings_monthly_between
import com.eyther.lumbridge.features.savings.generated.resources.savings_overdue
import com.eyther.lumbridge.features.savings.generated.resources.savings_saved_of
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/** "€276 a month between you gets you there", or null when there is no plan to speak of. */
@Composable
internal fun monthlyPlanText(
    goal: SavingsGoalDomain,
    currency: String,
    today: LocalDate,
    peopleCount: Int,
): String? =
    goal.monthlyMinor(today = today)?.let { monthly ->
        stringResource(
            if (peopleCount > 1) Res.string.savings_monthly_between
            else Res.string.savings_monthly_alone,
            monthly.toMoney(currency = currency).formattedShort(),
        )
    }

/** "€640 of €4,000", or just what is saved for a goal without an amount. */
@Composable
internal fun savedOfText(goal: SavingsGoalDomain, currency: String): String {
    val saved = goal.savedMinor.toMoney(currency = currency).formattedShort()
    val target = goal.targetMinor ?: return saved
    return stringResource(
        Res.string.savings_saved_of,
        saved,
        target.toMoney(currency = currency).formattedShort(),
    )
}

/** "June was the plan. You still need €300.", once the month has passed. */
@Composable
internal fun overdueText(goal: SavingsGoalDomain, currency: String, today: LocalDate): String? {
    val month = goal.targetMonth ?: return null
    if (!goal.isOverdue(today = today)) return null
    return stringResource(
        Res.string.savings_overdue,
        monthInYearText(date = month, today = today),
        (goal.remainingMinor ?: 0).toMoney(currency = currency).formattedShort(),
    )
}

/** "June", or "June 2025" when it isn't this year's. */
@Composable
internal fun monthInYearText(date: LocalDate, today: LocalDate): String =
    if (date.year == today.year) calendarMonthText(date) else monthYearText(date)
