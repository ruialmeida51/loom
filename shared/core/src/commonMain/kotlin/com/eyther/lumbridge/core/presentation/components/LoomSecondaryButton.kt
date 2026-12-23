package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.core.presentation.components.button.DefaultLoomButton
import com.eyther.lumbridge.core.presentation.components.icon.Glyph

// Secondary actions share the primary button's shape and touch height.
// A visible but quiet edge on both white cards and the warm grey ground.
private const val SecondaryOutlineAlpha = 0.6f

@Composable
fun LoomSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    loading: Boolean = false,
    glyph: Glyph? = null,
    trailingGlyph: Glyph? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
) {
    DefaultLoomButton(
        modifier = modifier,
        text = text,
        onClick = onClick,
        enabled = enabled,
        loading = loading,
        glyph = glyph,
        trailingGlyph = trailingGlyph,
        leadingContent = leadingContent,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        compact = compact,
        outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = SecondaryOutlineAlpha),
    )
}

/** The quieter partner of a main button inside a card: a soft fill instead of an outline. */
@Composable
fun LoomSoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    compact: Boolean = false,
) {
    DefaultLoomButton(
        modifier = modifier,
        text = text,
        onClick = onClick,
        enabled = enabled,
        loading = loading,
        compact = compact,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )
}
