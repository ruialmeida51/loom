package com.eyther.lumbridge.games.sockmatch.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.buttons_label
import org.jetbrains.compose.resources.stringResource

/** Buttons are the money here. */
@Composable
internal fun ButtonCount(sprites: SpriteSheet, buttons: Int, modifier: Modifier = Modifier) {
    val count = gameNumber(buttons.toDouble())
    val label = stringResource(Res.string.buttons_label, count)
    Row(
        modifier = modifier
            .padding(end = LoomSpacing.content)
            .clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpriteImage(modifier = Modifier.size(20.dp), span = 16f) { middle ->
            drawSprite(sprite = sprites["button"], at = middle)
        }
        Text(text = count, style = MaterialTheme.typography.titleSmall)
    }
}
