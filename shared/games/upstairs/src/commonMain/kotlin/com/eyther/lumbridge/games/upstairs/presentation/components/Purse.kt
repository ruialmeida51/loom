package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.buttons
import org.jetbrains.compose.resources.pluralStringResource

private const val COUNTS_FOR = 500

/** How many buttons there are to spend. */
@Composable
internal fun Purse(buttons: Int, sprites: PixelSheet, modifier: Modifier = Modifier) {
    val spoken = pluralStringResource(Res.plurals.buttons, buttons, buttons)
    val shown by animateIntAsState(targetValue = buttons, animationSpec = tween(COUNTS_FOR))
    FloatingSurface(modifier.clearAndSetSemantics { contentDescription = spoken }) {
        Row(
            modifier = Modifier
                .height(FloatingControlSize)
                .padding(horizontal = LoomSpacing.content),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ButtonPicture(sprites)
            Text(text = shown.toString(), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun ButtonPicture(sprites: PixelSheet, modifier: Modifier = Modifier) {
    PixelPicture(modifier = Modifier.size(20.dp).then(modifier), name = "button", sprites = sprites)
}
