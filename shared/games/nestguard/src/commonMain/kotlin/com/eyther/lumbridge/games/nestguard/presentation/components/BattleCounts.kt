package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.common.presentation.text.fittingSize
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.lives_label
import com.eyther.lumbridge.games.nestguard.generated.resources.wave
import com.eyther.lumbridge.games.nestguard.generated.resources.wave_of
import com.eyther.lumbridge.games.nestguard.presentation.board.HeartColour
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGlance
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ButtonsPill(glance: NestGlance, sprites: SpriteSheet, modifier: Modifier = Modifier) {
    CountPill(modifier) {
        ButtonCount(sprites = sprites, buttons = glance.buttons)
    }
}

@Composable
internal fun LivesPill(lives: Int, sprites: SpriteSheet, modifier: Modifier = Modifier) {
    val label = pluralStringResource(Res.plurals.lives_label, lives, lives)
    CountPill(modifier.clearAndSetSemantics { contentDescription = label }) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpriteImage(modifier = Modifier.size(20.dp), span = 22f) { middle ->
                drawSprite(sprite = sprites["heart"], at = middle)
            }
            val style = MaterialTheme.typography.titleMedium
            Text(
                text = lives.toString(),
                style = style,
                autoSize = style.fittingSize(),
                color = HeartColour,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun WavePill(glance: NestGlance, modifier: Modifier = Modifier) {
    val waves = glance.waves
    val style = MaterialTheme.typography.titleSmall
    CountPill(modifier) {
        Text(
            text = if (waves == null) {
                stringResource(Res.string.wave, glance.wavesCome)
            } else {
                stringResource(Res.string.wave_of, glance.wavesCome, waves)
            },
            style = style,
            autoSize = style.fittingSize(),
            maxLines = 1,
        )
    }
}

@Composable
private fun CountPill(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    FloatingSurface(modifier.height(FloatingControlSize)) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}
