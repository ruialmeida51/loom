package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.games.nestguard.domain.battle.NestRules
import com.eyther.lumbridge.games.nestguard.domain.model.GoalDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.carry_on
import com.eyther.lumbridge.games.nestguard.generated.resources.start
import com.eyther.lumbridge.games.nestguard.generated.resources.status_clean
import com.eyther.lumbridge.games.nestguard.generated.resources.status_stairs
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import com.eyther.lumbridge.games.nestguard.presentation.text.text
import com.eyther.lumbridge.games.nestguard.presentation.text.waveText
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardState
import org.jetbrains.compose.resources.stringResource

/** Where you are in the house, and the way back into it. */
@Composable
internal fun PlaceCard(
    state: NestGuardState,
    rules: NestRules,
    onGoal: (goal: GoalDomain) -> Unit,
    onCarryOn: () -> Unit,
) {
    val progress = state.progress
    val climb = progress.climb
    LoomCard {
        Column {
            Text(
                text = stringResource(rules.landing?.nameText ?: progress.room.nameText),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = when {
                    climb != null && climb.climbing ->
                        stringResource(Res.string.status_stairs, climb.floor)
                    progress.finished -> stringResource(Res.string.status_clean)
                    else -> stringResource(progress.room.waveText, progress.wave)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        WaveDots(rules.wave)
        state.goal?.let { goal ->
            if (goal is GoalDomain.TryOn || goal is GoalDomain.LearnTrick) {
                GoalRow(goal = goal, onClick = { onGoal(goal) })
            }
        }
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("nest_carry_on"),
            text = stringResource(
                if (progress.scene == StorySceneDomain.OPENING) {
                    Res.string.start
                } else {
                    Res.string.carry_on
                },
            ),
            onClick = onCarryOn,
        )
    }
}

@Composable
private fun GoalRow(goal: GoalDomain, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LoomIcon(
            modifier = Modifier.size(18.dp),
            glyph = Glyph.STAR,
            tint = LoomColors.tone(LoomTone.BUTTER).content,
            decorative = true,
        )
        Text(
            modifier = Modifier.weight(1f),
            text = goal.text(),
            style = MaterialTheme.typography.titleSmall,
        )
        LoomIcon(
            modifier = Modifier.size(18.dp),
            glyph = Glyph.CHEVRON_RIGHT,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            decorative = true,
        )
    }
}
