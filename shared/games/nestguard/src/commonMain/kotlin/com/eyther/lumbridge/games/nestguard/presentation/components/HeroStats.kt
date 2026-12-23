package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.common.presentation.text.oneDecimal
import com.eyther.lumbridge.games.nestguard.domain.battle.NestRoad
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroPowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroProgressDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.damage
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_title
import com.eyther.lumbridge.games.nestguard.generated.resources.hits_every
import com.eyther.lumbridge.games.nestguard.generated.resources.reach
import com.eyther.lumbridge.games.nestguard.generated.resources.seconds
import com.eyther.lumbridge.games.nestguard.generated.resources.tiles
import com.eyther.lumbridge.games.nestguard.presentation.text.jobText
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

private val StageSize = 124.dp

@Composable
internal fun HeroStats(
    hero: HeroDomain,
    progress: HeroProgressDomain,
    power: HeroPowerDomain,
    sprites: SpriteSheet,
) {
    LoomCard(contentPadding = PaddingValues(LoomSpacing.medium)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                HeroPicture(
                    modifier = Modifier.size(StageSize),
                    sprites = sprites,
                    hero = hero,
                    gear = progress.gear,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(
                        Res.string.hero_title,
                        stringResource(hero.nameText),
                        progress.level,
                    ),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(hero.jobText),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatRow(
                    name = stringResource(Res.string.damage),
                    value = damageNumber(power.damage),
                )
                StatRow(
                    name = stringResource(Res.string.hits_every),
                    value = stringResource(Res.string.seconds, oneDecimal(power.pause.toDouble())),
                )
                StatRow(
                    name = stringResource(Res.string.reach),
                    value = stringResource(
                        Res.string.tiles,
                        oneDecimal(power.reach.toDouble() / NestRoad.TILE),
                    ),
                )
            }
        }
    }
}

/** Small damage needs the decimal: the first levels add less than one. */
@Composable
internal fun damageNumber(damage: Double): String =
    if (damage < 100) oneDecimal(damage) else gameNumber(damage)

@Composable
private fun StatRow(name: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            modifier = Modifier.weight(1f),
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.titleSmall)
    }
}
