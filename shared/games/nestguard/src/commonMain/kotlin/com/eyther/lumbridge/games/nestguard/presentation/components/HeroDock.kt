package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.nestguard.domain.battle.NestRules
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroProgressDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.level_up_for
import com.eyther.lumbridge.games.nestguard.generated.resources.level_value
import com.eyther.lumbridge.games.nestguard.generated.resources.move_charging
import com.eyther.lumbridge.games.nestguard.generated.resources.move_ready
import com.eyther.lumbridge.games.nestguard.presentation.board.ReadyColour
import com.eyther.lumbridge.games.nestguard.presentation.board.colour
import com.eyther.lumbridge.games.nestguard.presentation.text.moveText
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardState
import org.jetbrains.compose.resources.stringResource

// Everything here without the safe area below it. The board keeps clear of it.
internal val HeroDockHeight = 142.dp
private val ControlWidth = 80.dp
private val PortraitHeight = 76.dp
private val PortraitCorner = 19.dp

/** One control for each hero's big move and one for their next level. */
@Composable
internal fun HeroDock(
    state: NestGuardState,
    rules: NestRules,
    sprites: SpriteSheet,
    onBigMove: (hero: HeroDomain) -> Unit,
    onLevelUp: (hero: HeroDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .height(HeroDockHeight)
                .padding(top = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(
                space = 10.dp,
                alignment = Alignment.CenterHorizontally,
            ),
        ) {
            for (hero in state.progress.team) {
                Column(
                    modifier = Modifier.width(ControlWidth),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    BigMoveControl(
                        hero = hero,
                        progress = state.progress.hero(hero),
                        charge = state.charges[hero] ?: 0f,
                        sprites = sprites,
                        onClick = { onBigMove(hero) },
                    )
                    LevelControl(
                        hero = hero,
                        level = state.progress.hero(hero).level,
                        cost = rules.levelCost(hero),
                        buttons = state.progress.buttons,
                        sprites = sprites,
                        onClick = { onLevelUp(hero) },
                    )
                }
            }
        }
    }
}

@Composable
private fun BigMoveControl(
    hero: HeroDomain,
    progress: HeroProgressDomain,
    charge: Float,
    sprites: SpriteSheet,
    onClick: () -> Unit,
) {
    val ready = charge >= 1f
    val move = stringResource(hero.moveText)
    val label = stringResource(
        if (ready) Res.string.move_ready else Res.string.move_charging,
        move,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(PortraitHeight)
            .chargeRing(part = charge, colour = if (ready) ReadyColour else hero.colour)
            .padding(5.dp)
            .clip(RoundedCornerShape(PortraitCorner))
            .background(
                if (ready) {
                    LoomColors.tone(LoomTone.BUTTER).container
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
            )
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("nest_move_${hero.name.lowercase()}")
            .semantics { contentDescription = label },
    ) {
        HeroPicture(
            modifier = Modifier.fillMaxSize(),
            sprites = sprites,
            hero = hero,
            gear = progress.gear,
            span = 58f,
        )
    }
}

@Composable
private fun LevelControl(
    hero: HeroDomain,
    level: Int,
    cost: Int,
    buttons: Double,
    sprites: SpriteSheet,
    onClick: () -> Unit,
) {
    val affordable = buttons >= cost
    val label = stringResource(
        Res.string.level_up_for,
        stringResource(hero.nameText),
        gameNumber(cost.toDouble()),
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(FloatingControlSize)
            .testTag("nest_level_${hero.name.lowercase()}")
            .semantics { contentDescription = label },
        onClick = onClick,
        shape = CircleShape,
        color = if (affordable) {
            LoomColors.action
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = if (affordable) {
            LoomColors.onAction
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(Res.string.level_value, level),
                style = MaterialTheme.typography.labelMedium,
            )
            ButtonCount(
                sprites = sprites,
                buttons = cost.toDouble(),
                size = 14.dp,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
