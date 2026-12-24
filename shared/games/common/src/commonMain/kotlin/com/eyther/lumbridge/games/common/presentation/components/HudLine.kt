package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.text.SMALLEST_PART

private val Gap = 6.dp

// Smaller letters are not smaller by exactly as much.
private const val LEEWAY = 0.96f

/**
 * Two words or numbers at the ends of one line over a board. Both shrink when they do not fit side
 * by side, and only then is [title] cut, never [detail].
 */
@Composable
fun HudLine(title: String, detail: String, modifier: Modifier = Modifier) {
    val titleStyle = MaterialTheme.typography.labelLarge
    val detailStyle = MaterialTheme.typography.bodySmall
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val words = measurer.measure(text = title, style = titleStyle, maxLines = 1).size.width +
            measurer.measure(text = detail, style = detailStyle, maxLines = 1).size.width
        val room = constraints.maxWidth - with(LocalDensity.current) { Gap.roundToPx() }
        val part = (LEEWAY * room / words.coerceAtLeast(1)).coerceIn(SMALLEST_PART, 1f)
        Row(
            horizontalArrangement = Arrangement.spacedBy(Gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = title,
                style = titleStyle.shrunk(part),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detail,
                style = detailStyle.shrunk(part),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

private fun TextStyle.shrunk(part: Float): TextStyle =
    if (part == 1f) {
        this
    } else {
        copy(
            fontSize = fontSize * part,
            letterSpacing = letterSpacing * part,
        )
    }
