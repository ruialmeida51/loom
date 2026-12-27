package com.eyther.lumbridge.games.duststorm.presentation.components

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
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.buttons_label
import com.eyther.lumbridge.games.duststorm.presentation.board.BUTTON_SPRITE
import org.jetbrains.compose.resources.pluralStringResource

/** Buttons are the money here. */
@Composable
internal fun ButtonCount(sprites: PixelSheet, buttons: Int, modifier: Modifier = Modifier) {
    val count = gameNumber(buttons.toDouble())
    val label = pluralStringResource(Res.plurals.buttons_label, buttons, count)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PixelPicture(modifier = Modifier.size(20.dp), name = BUTTON_SPRITE, sprites = sprites)
        Text(text = count, style = MaterialTheme.typography.titleSmall)
    }
}
