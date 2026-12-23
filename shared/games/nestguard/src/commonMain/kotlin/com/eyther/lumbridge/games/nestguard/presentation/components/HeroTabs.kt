package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.battle.NestRules
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.presentation.board.ReadyColour
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

private val TabHeight = 88.dp

/** The four heroes to choose from. A dot means there is a trick to learn. */
@Composable
internal fun HeroTabs(
    progress: NestProgressDomain,
    rules: NestRules,
    selected: HeroDomain,
    sprites: SpriteSheet,
    onSelect: (hero: HeroDomain) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        for (hero in HeroDomain.entries) {
            val here = hero in progress.team
            val shape = MaterialTheme.shapes.large
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(TabHeight)
                    .alpha(if (here) 1f else 0.4f)
                    .clip(shape)
                    .selectable(
                        selected = hero == selected,
                        role = Role.Tab,
                        onClick = { onSelect(hero) },
                    )
                    .testTag("nest_hero_${hero.name.lowercase()}"),
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = shape,
                    color = if (hero == selected) {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    } else {
                        Color.Transparent
                    },
                    border = if (hero == selected) {
                        BorderStroke(width = 2.dp, color = MaterialTheme.colorScheme.primary)
                    } else {
                        null
                    },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        HeroPicture(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            sprites = sprites,
                            hero = hero,
                            gear = progress.hero(hero).gear,
                        )
                        Text(
                            modifier = Modifier.padding(bottom = 6.dp),
                            text = stringResource(hero.nameText),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                if (here && rules.openPair(hero) != null) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(10.dp)
                            .background(color = ReadyColour, shape = CircleShape),
                    )
                }
            }
        }
    }
}
