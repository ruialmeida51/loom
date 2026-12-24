package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.common.presentation.text.fittingSize
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.buttons_label
import org.jetbrains.compose.resources.pluralStringResource

/** Buttons are the money here. */
@Composable
internal fun ButtonCount(
    sprites: SpriteSheet,
    buttons: Int,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    style: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val label = pluralStringResource(Res.plurals.buttons_label, buttons, buttons)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpriteImage(modifier = Modifier.size(size), span = 16f) { middle ->
            drawSprite(sprite = sprites["button"], at = middle)
        }
        Text(
            text = gameNumber(buttons.toDouble()),
            style = style,
            autoSize = style.fittingSize(),
            maxLines = 1,
        )
    }
}
