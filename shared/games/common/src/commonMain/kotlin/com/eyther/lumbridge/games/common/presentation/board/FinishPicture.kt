package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Says that nothing will be painted on this any more. Without it Compose copies all the pixels for
 * every single frame on iOS and on a computer, in case they had changed.
 */
internal expect fun ImageBitmap.finish()
