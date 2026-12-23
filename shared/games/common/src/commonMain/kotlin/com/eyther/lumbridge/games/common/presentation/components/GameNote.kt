package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/** Something the game just said, over the board. */
@Composable
fun GameNote(text: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier
            .widthIn(max = 330.dp)
            .background(color = LoomColors.snackbar, shape = RoundedCornerShape(18.dp))
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.small)
            .semantics { liveRegion = LiveRegionMode.Polite },
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = LoomColors.onSnackbar,
        textAlign = TextAlign.Center,
    )
}
