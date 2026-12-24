package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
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
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.buttons
import org.jetbrains.compose.resources.pluralStringResource

/** How many buttons there are to spend. */
@Composable
internal fun Purse(buttons: Int, sprites: SpriteSheet, modifier: Modifier = Modifier) {
    val spoken = pluralStringResource(Res.plurals.buttons, buttons, buttons)
    FloatingSurface(modifier.clearAndSetSemantics { contentDescription = spoken }) {
        Row(
            modifier = Modifier
                .height(FloatingControlSize)
                .padding(horizontal = LoomSpacing.content),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ButtonPicture(sprites)
            Text(text = buttons.toString(), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun ButtonPicture(sprites: SpriteSheet, modifier: Modifier = Modifier) {
    SpriteImage(modifier = modifier.size(20.dp), span = 24f) { middle ->
        drawSprite(sprite = sprites["button"], at = middle)
    }
}
