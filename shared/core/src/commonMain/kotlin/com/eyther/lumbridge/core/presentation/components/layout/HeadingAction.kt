package com.eyther.lumbridge.core.presentation.components.layout

import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon

/** An icon action beside a [RootHeading]. [label] is all a screen reader has to go by. */
@Composable
fun HeadingAction(
    glyph: Glyph,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    IconButton(
        modifier = modifier.semantics { contentDescription = label },
        onClick = onClick,
        enabled = enabled,
    ) {
        LoomIcon(glyph = glyph, decorative = true)
    }
}
