package com.eyther.lumbridge.features.admin.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain
import com.eyther.lumbridge.features.admin.generated.resources.Res
import com.eyther.lumbridge.features.admin.generated.resources.admin_active
import com.eyther.lumbridge.features.admin.generated.resources.admin_chores
import com.eyther.lumbridge.features.admin.generated.resources.admin_decimal
import com.eyther.lumbridge.features.admin.generated.resources.admin_households
import com.eyther.lumbridge.features.admin.generated.resources.admin_money
import com.eyther.lumbridge.features.admin.generated.resources.admin_new_this_month
import com.eyther.lumbridge.features.admin.generated.resources.admin_news
import com.eyther.lumbridge.features.admin.generated.resources.admin_of_people
import com.eyther.lumbridge.features.admin.generated.resources.admin_on_average
import com.eyther.lumbridge.features.admin.generated.resources.admin_people
import com.eyther.lumbridge.features.admin.generated.resources.admin_per_household
import com.eyther.lumbridge.features.admin.generated.resources.admin_percent
import com.eyther.lumbridge.features.admin.generated.resources.admin_shopping
import com.eyther.lumbridge.features.admin.generated.resources.admin_trend_description
import com.eyther.lumbridge.features.admin.generated.resources.admin_usage
import com.eyther.lumbridge.features.admin.generated.resources.admin_weeks
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NumbersContent(statistics: AdminStatisticsDomain, modifier: Modifier = Modifier) {
    val tenths = statistics.peoplePerHouseholdTenths
    Column(
        modifier = modifier.testTag("admin_numbers"),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
            NumberCard(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.admin_people),
                value = statistics.people.toString(),
                note = stringResource(Res.string.admin_new_this_month, statistics.newPeople),
                positive = statistics.newPeople > 0,
            )
            NumberCard(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.admin_households),
                value = statistics.households.toString(),
                note = stringResource(Res.string.admin_new_this_month, statistics.newHouseholds),
                positive = statistics.newHouseholds > 0,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
            NumberCard(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.admin_active),
                value = statistics.activePeople.toString(),
                note = stringResource(
                    Res.string.admin_of_people,
                    statistics.activePeoplePercent,
                ),
            )
            NumberCard(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.admin_per_household),
                value = stringResource(Res.string.admin_decimal, tenths / 10, tenths % 10),
                note = stringResource(Res.string.admin_on_average),
            )
        }
        HouseholdTrendCard(statistics = statistics)
        UsageCard(statistics = statistics)
    }
}

@Composable
private fun HouseholdTrendCard(statistics: AdminStatisticsDomain) {
    val weeks = statistics.weeklyHouseholds
    AdminCard(
        title = stringResource(Res.string.admin_households),
        note = pluralStringResource(Res.plurals.admin_weeks, weeks.size, weeks.size),
    ) {
        TrendLine(
            values = weeks.toImmutableList(),
            description = stringResource(
                Res.string.admin_trend_description,
                weeks.firstOrNull() ?: 0L,
                weeks.lastOrNull() ?: 0L,
            ),
        )
    }
}

@Composable
private fun UsageCard(statistics: AdminStatisticsDomain) {
    val using = statistics.householdsUsing
    AdminCard(title = stringResource(Res.string.admin_usage)) {
        listOf(
            stringResource(Res.string.admin_shopping) to using.shopping,
            stringResource(Res.string.admin_money) to using.money,
            stringResource(Res.string.admin_chores) to using.tasks,
            stringResource(Res.string.admin_news) to using.news,
        )
            .forEach { (title, count) ->
                val percent = statistics.usagePercent(count)
                ShareBar(
                    title = title,
                    value = stringResource(Res.string.admin_percent, percent),
                    percent = percent,
                )
            }
    }
}
