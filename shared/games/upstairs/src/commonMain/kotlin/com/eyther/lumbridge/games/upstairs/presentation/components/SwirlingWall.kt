package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.eyther.lumbridge.games.common.presentation.board.rememberDriftSeconds
import com.eyther.lumbridge.games.upstairs.presentation.board.HotWall
import com.eyther.lumbridge.games.upstairs.presentation.board.HotWallBright
import com.eyther.lumbridge.games.upstairs.presentation.board.WallBright
import com.eyther.lumbridge.games.upstairs.presentation.board.WallTop
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val DOTS = 110
private const val HIGH = 0.38f
private const val TURNS = 4f
private const val TWIST = 1.9f
private const val WAVES = 7f
private const val BANDS_FROM = 0.45f
private val Dot = Size(width = 1f, height = 1f)
private val Shade = Brush.verticalGradient(
    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)),
)

/** Colours that slowly turn, and glow when a hand gets hot. @param heat from 0 to 1. */
@Composable
internal fun Modifier.swirlingWall(heat: () -> Float): Modifier {
    val seconds by rememberDriftSeconds()
    val swirl by produceState<ImageBitmap?>(initialValue = null) {
        value = withContext(Dispatchers.Default) { swirl() }
    }
    return background(WallTop).clipToBounds().drawBehind {
        val hot = heat().coerceIn(0f, 1f)
        drawRect(lerp(start = WallTop, stop = HotWall, fraction = hot))
        val bands = swirl ?: return@drawBehind
        val colour = lerp(start = WallBright, stop = HotWallBright, fraction = hot)
        drawSwirl(swirl = bands, turned = seconds * TURNS, colour = colour, alpha = 0.55f)
        // The same the other way round, which keeps the shapes changing.
        drawSwirl(swirl = bands, turned = 90 - seconds * TURNS / 2, colour = colour, alpha = 0.35f)
        drawRect(Shade)
    }
}

private fun DrawScope.drawSwirl(swirl: ImageBitmap, turned: Float, colour: Color, alpha: Float) {
    val middle = Offset(x = size.width / 2, y = size.height * HIGH)
    val reach = hypot(size.width / 2, size.height * (1 - HIGH))
    rotate(degrees = turned, pivot = middle) {
        drawImage(
            image = swirl,
            dstOffset = IntOffset(
                x = (middle.x - reach).toInt(),
                y = (middle.y - reach).toInt(),
            ),
            dstSize = IntSize(width = (reach * 2).toInt(), height = (reach * 2).toInt()),
            alpha = alpha,
            colorFilter = ColorFilter.tint(colour),
            filterQuality = FilterQuality.None,
        )
    }
}

// Worked out once. After that it is only turned, which costs a phone next to nothing.
private fun swirl(): ImageBitmap {
    val image = ImageBitmap(width = DOTS, height = DOTS)
    val canvas = Canvas(image)
    val paint = Paint().apply {
        color = Color.White
        isAntiAlias = false
    }
    for (x in 0..<DOTS) for (y in 0..<DOTS) {
        if (isBand(across = x * 2f / DOTS - 1, down = y * 2f / DOTS - 1)) {
            canvas.drawRect(
                rect = Rect(offset = Offset(x = x.toFloat(), y = y.toFloat()), size = Dot),
                paint = paint,
            )
        }
    }
    return image
}

private fun isBand(across: Float, down: Float): Boolean {
    val far = hypot(across, down)
    if (far > 1) return false
    val turned = atan2(down, across) + TWIST / (far + 0.2f) + PI.toFloat() / 5
    val x = cos(turned) * far * WAVES
    val y = sin(turned) * far * WAVES
    return sin(x + sin(y * 1.3f) * 1.4f) + sin(y * 1.1f + cos(x * 0.8f)) > BANDS_FROM
}
