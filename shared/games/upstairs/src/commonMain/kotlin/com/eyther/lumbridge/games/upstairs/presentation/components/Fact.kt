package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.games.upstairs.presentation.text.name

/** One number worth remembering. */
@Composable
internal fun RowScope.Fact(name: String, value: String) {
    LoomCard(modifier = Modifier.weight(1f)) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.titleLarge)
    }
}
