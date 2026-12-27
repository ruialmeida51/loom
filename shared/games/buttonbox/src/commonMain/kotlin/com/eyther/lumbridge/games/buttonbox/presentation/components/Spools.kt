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
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import org.jetbrains.compose.resources.pluralStringResource

private const val UNKNOWN_ALPHA = 0.5f
private const val MOST = 3
private val SpoolNames = listOf("spool", "spool_mustard", "spool_sky")

/** Up to three spools of thread: how neatly a drawer was tidied. */
@Composable
internal fun Spools(count: Int, sprites: PixelSheet, size: Dp, modifier: Modifier = Modifier) {
    val label = pluralStringResource(Res.plurals.spools, count, count)
    Row(modifier.semantics(mergeDescendants = true) { contentDescription = label }) {
        repeat(MOST) { index ->
            PixelPicture(
                modifier = Modifier.size(size).alpha(if (index < count) 1f else UNKNOWN_ALPHA),
                name = if (index < count) SpoolNames[index] else "spool_none",
                sprites = sprites,
            )
        }
    }
}
