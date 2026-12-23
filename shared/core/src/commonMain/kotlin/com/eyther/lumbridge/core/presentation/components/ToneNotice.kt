package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomTone

private val NoticeIconSize = 22.dp

/** Something the page wants you to know, on a soft card. It is read, not tapped. */
@Composable
fun ToneNotice(
    tone: LoomTone,
    glyph: Glyph,
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = LoomColors.tone(tone).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LoomIcon(
                modifier = Modifier.size(NoticeIconSize),
                glyph = glyph,
                tint = LoomColors.tone(tone).content,
                decorative = true,
            )
            Column {
                title?.let { Text(text = it, style = MaterialTheme.typography.titleMedium) }
                Text(text = text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
