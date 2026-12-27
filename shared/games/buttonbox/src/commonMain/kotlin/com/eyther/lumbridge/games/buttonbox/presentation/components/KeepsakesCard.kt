package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.keepsake_unknown
import com.eyther.lumbridge.games.buttonbox.generated.resources.keepsakes
import com.eyther.lumbridge.games.buttonbox.generated.resources.keepsakes_text
import com.eyther.lumbridge.games.buttonbox.presentation.board.sprite
import com.eyther.lumbridge.games.buttonbox.presentation.text.nameText
import com.eyther.lumbridge.games.buttonbox.presentation.text.text
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import org.jetbrains.compose.resources.stringResource

private const val SPAN = 50f
private const val ACROSS = 4
private const val UNKNOWN_ALPHA = 0.16f

/** The buttons Aunt Odile kept apart. Those still to find are only shadows. */
@Composable
internal fun KeepsakesCard(
    found: List<KeepsakeDomain>,
    chosen: KeepsakeDomain?,
    sprites: PixelSheet,
    onKeepsake: (keepsake: KeepsakeDomain) -> Unit,
) {
    LoomCard {
        Text(
            text = stringResource(Res.string.keepsakes),
            style = MaterialTheme.typography.titleMedium,
        )
        for (row in KeepsakeDomain.entries.chunked(ACROSS)) {
            Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                for (keepsake in row) {
                    KeepsakePicture(
                        modifier = Modifier.weight(1f),
                        keepsake = keepsake,
                        known = keepsake in found,
                        sprites = sprites,
                        onClick = { onKeepsake(keepsake) },
                    )
                }
            }
        }
        if (chosen == null) {
            Text(
                text = stringResource(Res.string.keepsakes_text),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            KeepsakeRow(
                keepsake = chosen,
                sprites = sprites,
                title = stringResource(chosen.nameText),
            )
        }
    }
}

@Composable
private fun KeepsakePicture(
    keepsake: KeepsakeDomain,
    known: Boolean,
    sprites: PixelSheet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(if (known) keepsake.nameText else Res.string.keepsake_unknown)
    val shadow = MaterialTheme.colorScheme.onSurface
    SpriteImage(
        modifier = modifier
            .height(60.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = known, onClick = onClick)
            .semantics { contentDescription = label },
        span = SPAN,
    ) { middle ->
        drawPixels(
            sheet = sprites,
            sprite = sprites[keepsake.sprite],
            at = middle,
            scale = 1f,
            alpha = if (known) 1f else UNKNOWN_ALPHA,
            tint = if (known) null else shadow,
        )
    }
}
