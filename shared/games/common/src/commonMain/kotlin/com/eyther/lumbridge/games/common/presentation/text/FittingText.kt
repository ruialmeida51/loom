package com.eyther.lumbridge.games.common.presentation.text

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

// How small a number over a board may get before it is cut instead.
internal const val SMALLEST_PART = 0.55f

/**
 * One line that shrinks in a tight place, so that no digit of a number is lost. It clips on
 * purpose: a text with an ellipsis counts as fitting and never shrinks.
 */
@Composable
fun FittingText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) {
    Text(
        modifier = modifier,
        text = text,
        style = style,
        color = color,
        autoSize = TextAutoSize.StepBased(
            minFontSize = style.fontSize * SMALLEST_PART,
            maxFontSize = style.fontSize,
        ),
        maxLines = 1,
    )
}
