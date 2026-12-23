package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.spools
import com.eyther.lumbridge.games.buttonbox.presentation.board.sprite
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import org.jetbrains.compose.resources.pluralStringResource

private const val SPAN = 44f
private const val MOST = 3
private val SpoolNames = listOf("spool", "spool_mustard", "spool_sky")

/** Up to three spools of thread: how neatly a drawer was tidied. */
@Composable
internal fun Spools(count: Int, sprites: SpriteSheet, size: Dp, modifier: Modifier = Modifier) {
    val label = pluralStringResource(Res.plurals.spools, count, count)
    Row(modifier.semantics(mergeDescendants = true) { contentDescription = label }) {
        repeat(MOST) { index ->
            SpriteImage(modifier = Modifier.size(size), span = SPAN) { middle ->
                drawSprite(
                    sprite = sprites[if (index < count) SpoolNames[index] else "spool_none"],
                    at = middle,
                    alpha = if (index < count) 1f else 0.5f,
                )
            }
        }
    }
}
