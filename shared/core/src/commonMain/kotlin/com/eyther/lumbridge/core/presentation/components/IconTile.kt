package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSquircle
import com.eyther.lumbridge.core.presentation.theme.LoomTone

/**
 * The one icon background in the app: a tinted squircle. Pass [tint] for a semantic colour (the
 * tile then uses it at 12%, or the error container when it is the error colour) or [tone] for one
 * of the soft card colours; otherwise it uses the primary container. [raised] tiles are plain, to
 * stand on a card that already has the colour.
 */
@Composable
fun IconTile(
    glyph: Glyph,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    tint: Color? = null,
    tone: LoomTone? = null,
    raised: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val toneColors = tone?.let { LoomColors.tone(it) }
    Box(
        modifier = modifier
            .size(size)
            .background(
                color = when {
                    raised -> colors.surfaceContainerLow
                    toneColors != null -> toneColors.container
                    tint == colors.error -> colors.errorContainer
                    tint != null -> tint.copy(alpha = 0.12f)
                    else -> colors.primaryContainer
                },
                shape = LoomSquircle,
            ),
        contentAlignment = Alignment.Center,
    ) {
        LoomIcon(
            modifier = Modifier.size(size * 0.5f),
            glyph = glyph,
            tint = toneColors?.content ?: tint ?: colors.onPrimaryContainer,
            decorative = true,
        )
    }
}
