package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.ui.graphics.ImageBitmap

// Android sees by itself that a picture stayed the same. This sends it to the screen's memory.
internal actual fun ImageBitmap.finish() = prepareToDraw()
