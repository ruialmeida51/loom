package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import com.eyther.lumbridge.games.upstairs.presentation.board.Night

private const val EDGE = 0.18f

/** Writing with a dark edge, which can be read on fire. */
@Composable
internal fun OutlinedText(
    text: String,
    style: TextStyle,
    colour: Color,
    modifier: Modifier = Modifier,
) = Box(modifier) {
    val edge = style.fontSize.asPixels() * EDGE
    Text(
        modifier = Modifier.clearAndSetSemantics { },
        text = text,
        style = style.copy(drawStyle = Stroke(width = edge, join = StrokeJoin.Round)),
        color = Night,
        maxLines = 1,
        softWrap = false,
    )
    Text(text = text, style = style, color = colour, maxLines = 1, softWrap = false)
}
