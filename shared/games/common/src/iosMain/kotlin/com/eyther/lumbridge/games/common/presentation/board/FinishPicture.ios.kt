package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap

internal actual fun ImageBitmap.finish() {
    asSkiaBitmap().setImmutable()
}
