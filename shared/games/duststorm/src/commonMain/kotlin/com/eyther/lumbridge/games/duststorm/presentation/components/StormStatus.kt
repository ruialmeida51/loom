package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.in_a_row
import com.eyther.lumbridge.games.duststorm.generated.resources.level
import com.eyther.lumbridge.games.duststorm.generated.resources.pause
import com.eyther.lumbridge.games.duststorm.presentation.board.NightGold
import com.eyther.lumbridge.games.duststorm.presentation.board.NightGoldLight
import com.eyther.lumbridge.games.duststorm.presentation.board.NightPaper
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import com.eyther.lumbridge.games.duststorm.presentation.text.duration
import com.eyther.lumbridge.games.duststorm.presentation.text.newsText
import com.eyther.lumbridge.games.duststorm.presentation.text.nightTime
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormState
import org.jetbrains.compose.resources.stringResource

private val MaxWidth = 480.dp
private val HeldPicture = 34.dp

/** Everything that floats over the board while the hero walks. */
@Composable
internal fun StormStatus(
    state: StormState,
    tonight: StormNightDomain,
    sprites: SpriteSheet,
    onPause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.widthIn(max = MaxWidth).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
            FloatingControl(
                modifier = Modifier.testTag("storm_pause_button"),
                label = stringResource(Res.string.pause),
                onClick = onPause,
            ) {
                LoomIcon(
                    modifier = Modifier.size(22.dp),
                    glyph = Glyph.CHEVRON_LEFT,
                    decorative = true,
                )
            }
            LevelPill(modifier = Modifier.weight(1f), tonight = tonight)
            FloatingSurface(Modifier.height(FloatingControlSize)) {
                ButtonCount(
                    modifier = Modifier.padding(horizontal = LoomSpacing.medium),
                    sprites = sprites,
                    buttons = tonight.buttons,
                )
            }
        }
        Row {
            Held(modifier = Modifier.weight(1f), tonight = tonight, sprites = sprites)
            if (state.combo >= StormTuning.COMBO_SHOWN) Combo(state.combo)
        }
        state.news?.let { news ->
            News(text = newsText(news = news, bright = state.save?.bright == true))
        }
    }
}

@Composable
private fun LevelPill(tonight: StormNightDomain, modifier: Modifier = Modifier) {
    FloatingSurface(modifier.height(FloatingControlSize)) {
        Column(
            modifier = Modifier.padding(horizontal = LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(Res.string.level, tonight.level),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = if (tonight.endless) {
                        duration(tonight.seconds)
                    } else {
                        nightTime(tonight.seconds)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StormBar(
                part = tonight.crumbs / StormTuning.crumbsFor(tonight.level),
                colour = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun Held(
    tonight: StormNightDomain,
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for ((weapon, arm) in tonight.weapons) {
                HeldThing(size = HeldPicture, bright = arm.evolved) {
                    drawSprite(sprite = sprites[weapon.sprite], at = it, scale = 0.62f)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (item in tonight.items.keys) {
                HeldThing(size = HeldPicture * 0.75f, bright = false) {
                    val scale = if (item == StormItemDomain.LUCKY_BUTTON) 1.2f else 0.62f
                    drawSprite(sprite = sprites[item.sprite], at = it, scale = scale)
                }
            }
        }
    }
}

@Composable
private fun HeldThing(size: Dp, bright: Boolean, draw: DrawScope.(middle: Offset) -> Unit) {
    val ground = if (bright) NightGold else MaterialTheme.colorScheme.surfaceContainerHigh
    SpriteImage(
        modifier = Modifier.size(size).background(color = ground, shape = CircleShape),
        span = 36f,
        draw = draw,
    )
}

@Composable
private fun Combo(count: Int) {
    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineLarge,
            color = NightGoldLight,
        )
        Text(
            text = stringResource(Res.string.in_a_row),
            style = MaterialTheme.typography.labelMedium,
            color = NightPaper,
        )
    }
}

@Composable
private fun News(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
    ) {
        Text(
            modifier = Modifier.padding(horizontal = LoomSpacing.content, vertical = 10.dp),
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}
