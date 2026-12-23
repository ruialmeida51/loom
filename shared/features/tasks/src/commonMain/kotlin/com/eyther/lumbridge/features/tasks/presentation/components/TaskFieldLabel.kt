package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/** What a group of chips in the chore form decides. */
@Composable
internal fun TaskFieldLabel(text: String) {
    Text(
        modifier = Modifier.padding(horizontal = LoomSpacing.extraSmall),
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
