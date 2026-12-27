package com.eyther.lumbridge.features.admin.presentation.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.admin.generated.resources.Res
import com.eyther.lumbridge.features.admin.generated.resources.admin_all_well
import com.eyther.lumbridge.features.admin.generated.resources.admin_all_well_detail
import com.eyther.lumbridge.features.admin.generated.resources.admin_attention
import com.eyther.lumbridge.features.admin.generated.resources.admin_attention_detail
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val RowTileSize = 40.dp

/** The answer first: whether anything needs someone. */
@Composable
internal fun HealthSummaryCard(attentionCount: Int, modifier: Modifier = Modifier) {
    val healthy = attentionCount == 0
    val tone = if (healthy) LoomTone.MINT else LoomTone.PEACH
    val colors = LoomColors.tone(tone)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color = colors.container, shape = MaterialTheme.shapes.large)
            .padding(LoomSpacing.content)
            .testTag("admin_health_summary"),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(
            glyph = if (healthy) Glyph.CHECK else Glyph.BELL,
            tone = tone,
            size = RowTileSize,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (healthy) stringResource(Res.string.admin_all_well)
                else pluralStringResource(
                    Res.plurals.admin_attention,
                    attentionCount,
                    attentionCount,
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(
                    if (healthy) Res.string.admin_all_well_detail
                    else Res.string.admin_attention_detail,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
