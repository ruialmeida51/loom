package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import kotlin.String

/** The name above one field of a form. A group of rows takes a [GroupHeading] instead. */
@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier.padding(horizontal = LoomSpacing.extraSmall),
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
