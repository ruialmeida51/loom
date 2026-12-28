package com.eyther.lumbridge.games.sockmatch.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.sockmatch.domain.model.RareSockDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_unknown
import com.eyther.lumbridge.games.sockmatch.generated.resources.rares
import com.eyther.lumbridge.games.sockmatch.generated.resources.rares_text
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawUnknownSock
import com.eyther.lumbridge.games.sockmatch.presentation.board.sprite
import com.eyther.lumbridge.games.sockmatch.presentation.text.nameText
import com.eyther.lumbridge.games.sockmatch.presentation.text.storyText
import org.jetbrains.compose.resources.stringResource

private const val ACROSS = 4
private const val SPAN = 52f
private const val SHADOW_ALPHA = 0.18f

/** The odd socks. Those still to find are only shadows. */
@Composable
internal fun RareSocksCard(
    found: Set<RareSockDomain>,
    chosen: RareSockDomain?,
    sprites: PixelSheet,
    onRare: (rare: RareSockDomain) -> Unit,
) {
    LoomCard {
        Text(
            text = stringResource(chosen?.nameText ?: Res.string.rares),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(chosen?.storyText ?: Res.string.rares_text),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        for (row in RareSockDomain.entries.chunked(ACROSS)) {
            Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                for (rare in row) {
                    RarePicture(
                        modifier = Modifier.weight(1f),
                        rare = rare,
                        known = rare in found,
                        sprites = sprites,
                        onClick = { onRare(rare) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RarePicture(
    rare: RareSockDomain,
    known: Boolean,
    sprites: PixelSheet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(if (known) rare.nameText else Res.string.rare_unknown)
    val shadow = MaterialTheme.colorScheme.onSurface.copy(alpha = SHADOW_ALPHA)
    SpriteImage(
        modifier = modifier
            .height(76.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = known, onClick = onClick)
            .semantics { contentDescription = label },
        span = SPAN,
    ) { middle ->
        if (known) {
            drawPixels(sheet = sprites, sprite = sprites[rare.sprite], at = middle, scale = 1f)
        } else {
            drawUnknownSock(sprites = sprites, at = middle, colour = shadow)
        }
    }
}
