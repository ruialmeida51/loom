package com.eyther.lumbridge.games.common.presentation.text

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.text.TextStyle

// How small a number over a board may get before it is cut instead.
internal const val SMALLEST_PART = 0.55f

/**
 * Lets a number in a tight place shrink, so that no digit of it is lost. It needs a text that
 * clips: one with an ellipsis counts as fitting and never shrinks.
 */
fun TextStyle.fittingSize(): TextAutoSize =
    TextAutoSize.StepBased(minFontSize = fontSize * SMALLEST_PART, maxFontSize = fontSize)
