package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

/** One shape of a sprite. The filling goes under the line. */
class SpritePart(
    val path: Path,
    val fill: Color?,
    val line: Color?,
    val stroke: Stroke?,
)
