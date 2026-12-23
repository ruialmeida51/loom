package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun GameHeading(
    title: String,
    text: String,
    large: Boolean,
    colour: Color = MaterialTheme.colorScheme.onSurface,
    softColour: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val type = MaterialTheme.typography
    Text(
        modifier = Modifier.fillMaxWidth().semantics { heading() },
        text = title,
        style = if (large) type.headlineMedium else type.headlineSmall,
        color = colour,
        textAlign = TextAlign.Center,
    )
    Text(
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        text = text,
        style = type.bodyLarge,
        color = softColour,
        textAlign = TextAlign.Center,
    )
}
