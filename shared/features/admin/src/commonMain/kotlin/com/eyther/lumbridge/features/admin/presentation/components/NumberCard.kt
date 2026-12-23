package com.eyther.lumbridge.features.admin.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/** One headline figure. [positive] shows the note as good news. */
@Composable
internal fun NumberCard(
    title: String,
    value: String,
    note: String,
    modifier: Modifier = Modifier,
    positive: Boolean = false,
) {
    GroupedSurface(modifier = modifier) {
        Column(
            modifier = Modifier.padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = value, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                color = if (positive) LoomColors.positive
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
