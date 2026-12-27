package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.common.presentation.board.rememberDriftSeconds
import kotlin.math.abs
import kotlin.math.sin

private const val DOT = 4f
private const val PER_SECOND = 9
private val Fire = listOf(
    Color(0xFFFFF0B0),
    Color(0xFFFFC04A),
    Color(0xFFF07A2E),
    Color(0xFFC93A3A),
)

/** Fire behind a number that is worth it. @param strength from 0, which is none, to 1. */
@Composable
internal fun Flames(strength: Float, modifier: Modifier = Modifier) {
    if (strength <= 0f) return
    val seconds by rememberDriftSeconds()
    Canvas(modifier) {
        val dot = DOT * density
        val rows = size.height / dot * strength
        val columns = (size.width / dot).toInt()
        val turn = (seconds * PER_SECOND).toInt()
        for (column in 0 until columns) {
            val middle = 1 - abs(column * 2f / columns - 1)
            val waves = sin(column * 1.7f + turn * 0.9f) + sin(column * 0.6f - turn * 1.3f)
            val high = (rows * (0.45f + 0.35f * middle + 0.12f * waves)).toInt()
            for (row in 0 until high) {
                drawRect(
                    color = Fire[(row * Fire.size / high.coerceAtLeast(1))],
                    topLeft = Offset(x = column * dot, y = size.height - (row + 1) * dot),
                    size = Size(width = dot, height = dot),
                )
            }
        }
    }
}
