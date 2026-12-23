package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.games.nestguard.presentation.text.text

/** Something worth knowing about the house. There is nothing to press. */
@Composable
internal fun HouseNote(glyph: Glyph, tone: LoomTone, title: String, text: String) {
    LoomCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(glyph = glyph, tone = tone)
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
