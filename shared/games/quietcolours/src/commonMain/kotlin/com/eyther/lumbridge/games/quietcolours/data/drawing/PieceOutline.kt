package com.eyther.lumbridge.games.quietcolours.data.drawing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceDomain

/** The shape of a piece, in picture units. */
internal fun PieceDomain.toPath(): Path =
    PathParser().parsePathString(outline).toPath().apply {
        translate(Offset(x = offsetX, y = offsetY))
    }
