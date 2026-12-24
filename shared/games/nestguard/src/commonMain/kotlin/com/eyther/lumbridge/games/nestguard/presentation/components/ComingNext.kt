package com.eyther.lumbridge.games.nestguard.presentation.components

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
import com.eyther.lumbridge.games.nestguard.domain.battle.WaveGroup
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.coming_group
import com.eyther.lumbridge.games.nestguard.generated.resources.coming_label
import com.eyther.lumbridge.games.nestguard.generated.resources.coming_next
import com.eyther.lumbridge.games.nestguard.generated.resources.times
import com.eyther.lumbridge.games.nestguard.presentation.board.sprite
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

private val DustSize = 26.dp

/** What comes in with the next wave, for whoever wants to get ready. */
@Composable
internal fun ComingNext(
    groups: List<WaveGroup>,
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
) {
    val kinds = groups.map { group ->
        stringResource(Res.string.coming_group, stringResource(group.dust.nameText), group.count)
    }
    val label = stringResource(Res.string.coming_label, kinds.joinToString())
    FloatingSurface(
        modifier
            .height(FloatingControlSize)
            .clearAndSetSemantics { contentDescription = label },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = LoomSpacing.medium),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.coming_next),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            for (group in groups) Coming(group = group, sprites = sprites)
        }
    }
}

@Composable
private fun Coming(group: WaveGroup, sprites: SpriteSheet) = Row(
    verticalAlignment = Alignment.CenterVertically,
) {
    SpriteImage(
        modifier = Modifier.size(DustSize),
        span = if (group.dust.boss) 62f else 36f,
    ) { middle ->
        drawSprite(sprite = sprites[group.dust.sprite], at = middle)
    }
    Text(
        text = stringResource(Res.string.times, group.count),
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
    )
}
