package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private val NoteIconSize = 18.dp

/** A line of small print with its icon, such as who can see what is on the page. */
@Composable
fun QuietNote(glyph: Glyph, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(horizontal = LoomSpacing.extraSmall),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        LoomIcon(
            modifier = Modifier.padding(top = 1.dp).size(NoteIconSize),
            glyph = glyph,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            decorative = true,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
