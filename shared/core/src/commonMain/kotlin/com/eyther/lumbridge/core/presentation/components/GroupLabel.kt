package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/** A quiet name above a grouped card, on screens made of several of them. */
@Composable
fun GroupLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier
            .padding(horizontal = LoomSpacing.extraSmall)
            .semantics { heading() },
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** A [GroupLabel] with one thing to do about the whole group, such as emptying the basket. */
@Composable
fun GroupLabelWithAction(
    text: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        GroupLabel(modifier = Modifier.weight(1f), text = text)
        HeaderLink(text = action, enabled = enabled, onClick = onAction)
    }
}
