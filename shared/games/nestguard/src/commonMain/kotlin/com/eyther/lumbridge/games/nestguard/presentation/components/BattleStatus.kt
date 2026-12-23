package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.battle.NestRules
import com.eyther.lumbridge.games.nestguard.domain.model.GoalDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.floor
import com.eyther.lumbridge.games.nestguard.generated.resources.leave
import com.eyther.lumbridge.games.nestguard.generated.resources.wave_of
import com.eyther.lumbridge.games.nestguard.presentation.board.ReadyColour
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import com.eyther.lumbridge.games.nestguard.presentation.text.text
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardState
import org.jetbrains.compose.resources.stringResource

/** The way out, where you are and what to do next, over the top of the board. */
@Composable
internal fun BattleStatus(
    state: NestGuardState,
    rules: NestRules,
    sprites: SpriteSheet,
    onLeave: () -> Unit,
    onGoal: (goal: GoalDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
            FloatingControl(
                modifier = Modifier.testTag("nest_leave"),
                label = stringResource(Res.string.leave),
                onClick = onLeave,
            ) {
                LoomIcon(
                    modifier = Modifier.size(22.dp),
                    glyph = Glyph.CHEVRON_LEFT,
                    decorative = true,
                )
            }
            FloatingSurface(Modifier.weight(1f).height(FloatingControlSize)) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    PlaceRow(state = state, rules = rules, sprites = sprites)
                    WaveDots(modifier = Modifier.padding(top = 3.dp), wave = rules.wave)
                }
            }
        }
        state.goal?.let { goal -> GoalPill(goal = goal, onGoal = onGoal) }
    }
}

@Composable
private fun PlaceRow(state: NestGuardState, rules: NestRules, sprites: SpriteSheet) {
    val landing = rules.landing
    val climb = state.progress.climb
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(weight = 1f, fill = false),
            text = stringResource(landing?.nameText ?: state.progress.room.nameText),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            modifier = Modifier.weight(1f),
            text = if (landing != null && climb != null) {
                stringResource(Res.string.floor, climb.floor)
            } else {
                stringResource(Res.string.wave_of, state.progress.wave)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        ButtonCount(sprites = sprites, buttons = state.progress.buttons, size = 15.dp)
    }
}

@Composable
private fun GoalPill(goal: GoalDomain, onGoal: (goal: GoalDomain) -> Unit) {
    val leads = when (goal) {
        is GoalDomain.PickHelper, is GoalDomain.TryOn, is GoalDomain.LearnTrick -> true
        is GoalDomain.ReachLevel, is GoalDomain.BeatBoss, is GoalDomain.ReachFloor,
        is GoalDomain.NewBestFloor -> false
    }
    FloatingSurface(
        Modifier
            .fillMaxWidth()
            .height(FloatingControlSize)
            .testTag("nest_goal")
            .clip(CircleShape)
            .clickable(enabled = leads, onClick = { onGoal(goal) }),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LoomIcon(
                modifier = Modifier.size(18.dp),
                glyph = Glyph.STAR,
                tint = LoomColors.tone(LoomTone.BUTTER).content,
                decorative = true,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(
                    text = goal.text(),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                PartBar(modifier = Modifier.padding(top = 3.dp), part = goal.part)
            }
            if (leads) {
                LoomIcon(
                    modifier = Modifier.size(18.dp),
                    glyph = Glyph.CHEVRON_RIGHT,
                    decorative = true,
                )
            }
        }
    }
}

@Composable
private fun PartBar(part: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            ),
    ) {
        Box(
            Modifier
                .fillMaxWidth(part.coerceIn(0.04f, 1f))
                .height(4.dp)
                .background(color = ReadyColour, shape = CircleShape),
        )
    }
}
