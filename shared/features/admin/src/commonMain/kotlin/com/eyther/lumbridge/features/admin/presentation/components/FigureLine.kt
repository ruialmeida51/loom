package com.eyther.lumbridge.features.admin.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

/** A name with its figure at the other end. */
@Composable
internal fun FigureLine(title: String, value: String, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.bodyMedium
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            modifier = Modifier.weight(1f),
            text = title,
            style = style,
        )
        Text(
            text = value,
            style = style,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
