package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.button.DefaultLoomButton
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomTone

@Composable
fun LoomButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    loading: Boolean = false,
    glyph: Glyph? = null,
    compact: Boolean = false,
) {
    DefaultLoomButton(
        modifier = modifier,
        text = text,
        onClick = onClick,
        enabled = enabled,
        loading = loading,
        glyph = glyph,
        compact = compact,
        containerColor = LoomColors.action,
        contentColor = LoomColors.onAction,
    )
}

/**
 * A second action worth taking, such as Shuffle beside Cook this: green too, but soft.
 * [compact] tightens the sides for short labels that share a row.
 */
@Composable
fun LoomTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    loading: Boolean = false,
    glyph: Glyph? = null,
    compact: Boolean = false,
) {
    DefaultLoomButton(
        modifier = modifier,
        text = text,
        onClick = onClick,
        enabled = enabled,
        loading = loading,
        glyph = glyph,
        compact = compact,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    )
}

/** The main action on a [ToneCard], in that card's own colour. */
@Composable
fun LoomToneButton(
    tone: LoomTone,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    compact: Boolean = false,
) {
    val colors = LoomColors.tone(tone)
    DefaultLoomButton(
        modifier = modifier,
        text = text,
        onClick = onClick,
        compact = compact,
        containerColor = colors.content,
        contentColor = colors.container,
    )
}
