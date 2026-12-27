package com.eyther.lumbridge.features.admin.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.admin.generated.resources.Res
import com.eyther.lumbridge.features.admin.generated.resources.admin_look
import com.eyther.lumbridge.features.admin.generated.resources.admin_ok
import org.jetbrains.compose.resources.stringResource

private val RowTileSize = 40.dp

/** One thing Loom keeps an eye on. The words on the right say the same as the colour. */
@Composable
internal fun HealthRow(
    title: String,
    description: String,
    glyph: Glyph,
    healthy: Boolean,
    modifier: Modifier = Modifier,
) {
    val tone = if (healthy) LoomTone.MINT else LoomTone.PEACH
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(glyph = glyph, tone = tone, size = RowTileSize)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(if (healthy) Res.string.admin_ok else Res.string.admin_look),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = LoomColors.tone(tone).content,
        )
    }
}
