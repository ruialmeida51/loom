package com.eyther.lumbridge.features.savings.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.AmountBar
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.resources.monthYearText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_add_money
import com.eyther.lumbridge.features.savings.generated.resources.savings_by_month
import com.eyther.lumbridge.features.savings.generated.resources.savings_of
import com.eyther.lumbridge.features.savings.generated.resources.savings_saved_of
import com.eyther.lumbridge.features.savings.generated.resources.savings_whenever
import com.eyther.lumbridge.features.savings.presentation.mapper.glyph
import com.eyther.lumbridge.features.savings.presentation.mapper.monthlyPlanText
import com.eyther.lumbridge.features.savings.presentation.mapper.toMoney
import com.eyther.lumbridge.features.savings.presentation.mapper.tone
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val GoalTileSize = 48.dp

/** The goal the home is working on now, with everything there is to know about it. */
@Composable
internal fun LeadingGoalCard(
    goal: SavingsGoalDomain,
    currency: String,
    today: LocalDate,
    people: Int,
    onOpen: () -> Unit,
    onAdd: () -> Unit,
) {
    LoomCard(
        modifier = Modifier.testTag("goal_${goal.name}"),
        onClick = onOpen,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            IconTile(glyph = goal.icon.glyph(), size = GoalTileSize, tone = goal.icon.tone())
            Column(modifier = Modifier.weight(1f)) {
                Text(text = goal.name, style = MaterialTheme.typography.titleLarge)
                goal.targetMonth?.let { month ->
                    Text(
                        text = stringResource(
                            Res.string.savings_by_month,
                            monthYearText(month),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            LoomIcon(
                modifier = Modifier.size(20.dp),
                glyph = Glyph.CHEVRON_RIGHT,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                decorative = true,
            )
        }
        SavedAmount(goal = goal, currency = currency)
        goal.progress?.let { progress ->
            AmountBar(
                fraction = progress,
                color = MaterialTheme.colorScheme.primary,
                height = 12.dp,
            )
        }
        Text(
            text = monthlyPlanText(
                goal = goal,
                currency = currency,
                today = today,
                people = people,
            )
                ?: stringResource(Res.string.savings_whenever),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("add_money_${goal.name}"),
            text = stringResource(Res.string.savings_add_money),
            onClick = onAdd,
        )
    }
}

@Composable
private fun SavedAmount(goal: SavingsGoalDomain, currency: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        Text(
            modifier = Modifier.alignByBaseline(),
            text = goal.savedMinor.toMoney(currency = currency).formattedShort(),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        goal.targetMinor?.let { target ->
            Text(
                modifier = Modifier.alignByBaseline(),
                text = stringResource(
                    Res.string.savings_of,
                    target.toMoney(currency = currency).formattedShort(),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Any other goal still being saved for, in one line and its bar. */
@Composable
internal fun GoalCard(goal: SavingsGoalDomain, currency: String, onOpen: () -> Unit) {
    val tone = LoomColors.tone(goal.icon.tone())
    val saved = goal.savedMinor.toMoney(currency = currency).formattedShort()
    LoomCard(modifier = Modifier.testTag("goal_${goal.name}"), onClick = onOpen) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            IconTile(glyph = goal.icon.glyph(), size = GoalTileSize, tone = goal.icon.tone())
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = goal.name,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = goal.targetMinor?.let { target ->
                            stringResource(
                                Res.string.savings_saved_of,
                                saved,
                                target.toMoney(currency = currency).formattedShort(),
                            )
                        }
                            ?: saved,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val progress = goal.progress
                if (progress == null)
                    Text(
                        text = stringResource(Res.string.savings_whenever),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                else AmountBar(fraction = progress, color = tone.content)
            }
        }
    }
}
