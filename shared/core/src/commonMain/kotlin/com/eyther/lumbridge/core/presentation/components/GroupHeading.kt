package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/** The name of a group within a page, such as a day in Plan. Quieter than a [SectionTitle]. */
@Composable
fun GroupHeading(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    Text(
        modifier = modifier
            .padding(horizontal = LoomSpacing.extraSmall)
            .semantics { heading() },
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontSize = HeadingTextSize,
        color = color,
    )
}

private val HeadingTextSize = 17.sp
