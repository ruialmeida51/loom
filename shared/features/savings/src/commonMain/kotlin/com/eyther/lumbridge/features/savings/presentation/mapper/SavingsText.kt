package com.eyther.lumbridge.features.savings.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_monthly_alone
import com.eyther.lumbridge.features.savings.generated.resources.savings_monthly_between
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/** "€276 a month between you gets you there", or null when there is no plan to speak of. */
@Composable
internal fun monthlyPlanText(
    goal: SavingsGoalDomain,
    currency: String,
    today: LocalDate,
    people: Int,
): String? =
    goal.monthlyMinor(today = today)?.let { monthly ->
        stringResource(
            if (people > 1) Res.string.savings_monthly_between
            else Res.string.savings_monthly_alone,
            MoneyDomain(minorUnits = monthly, currency = currency).formattedShort(),
        )
    }

internal fun Long.toMoney(currency: String): MoneyDomain =
    MoneyDomain(minorUnits = this, currency = currency)
