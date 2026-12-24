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
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.stars_count
import org.jetbrains.compose.resources.pluralStringResource

@Composable
internal fun StarCount(
    stars: Int,
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
) {
    val label = pluralStringResource(Res.plurals.stars_count, stars, stars)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpriteImage(modifier = Modifier.size(26.dp), span = STAR_SPAN) { middle ->
            drawSprite(sprite = sprites["star"], at = middle)
        }
        Text(text = stars.toString(), style = MaterialTheme.typography.titleMedium)
    }
}
