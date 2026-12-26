package com.eyther.lumbridge.core.presentation.components.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

private val HouseSize = DpSize(width = 98.dp, height = 82.dp)
private val HouseBottom = 20.dp
private val CenteredRise = 18.dp
private val CenteredTreeReach = 98.dp
private val LightRadius = 22.dp

// The corner house is small enough for a low card, with its light beside the roof.
private val CornerHouseSize = DpSize(width = 84.dp, height = 70.dp)
private val CornerHouseBottom = 12.dp
private val CornerHouseEnd = 24.dp
private val CornerTreeEnd = 122.dp
private val CornerDrop = 12.dp
private val CornerLightRadius = 15.dp

// Where the sun or moon sits, in from the top end corner. Centred scenes keep it off their menu.
private val CornerLight = DpOffset(x = 28.dp, y = 28.dp)
private val CenteredLight = DpOffset(x = 82.dp, y = 58.dp)
private val TrunkColor = Color(0xFF6B5140)
private const val CLOUD_ALPHA = 0.85f
private val HillStops = listOf(0f, 0.17f, 0.36f, 0.55f, 0.72f, 0.87f, 1f)

// Each star's place as a fraction of the width, its distance from the top and its radius in dp.
private val Stars = listOf(
    Triple(0.60f, 16f, 1.6f),
    Triple(0.66f, 40f, 1.2f),
    Triple(0.70f, 18f, 1.8f),
    Triple(0.58f, 58f, 1.1f),
    Triple(0.81f, 12f, 1.5f),
    Triple(0.96f, 62f, 1.3f),
    Triple(0.52f, 30f, 1.2f),
)

/**
 * The little house on its hills, filling the space it is given. The hills stretch with the width
 * while the house, trees and light keep their size, so it holds up from a small phone to a tablet.
 * Unless [centered], it stands small in the end corner, low enough for a short card. [showLights]
 * leaves the sun, or moon and stars, out where words need that corner. [centered]
 * puts the house in the middle with a tree on each side, standing higher to leave the bottom free.
 */
@Composable
fun HouseScene(
    sky: HouseSky,
    modifier: Modifier = Modifier,
    showLights: Boolean = true,
    centered: Boolean = false,
) {
    val palette = sky.palette
    val rise = if (centered) CenteredRise else -CornerDrop
    Box(modifier = modifier) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(brush = Brush.verticalGradient(colors = palette.sky))
            if (showLights) {
                val light = if (centered) CenteredLight else CornerLight
                val radius = if (centered) LightRadius else CornerLightRadius
                when (sky) {
                    HouseSky.DAY -> {
                        drawSun(color = palette.light, center = light, radius = radius)
                        drawCloud()
                    }
                    HouseSky.DUSK -> drawSun(color = palette.light, center = light, radius = radius)
                    HouseSky.NIGHT -> {
                        drawStars(color = palette.light)
                        drawMoon(color = palette.light, center = light, radius = radius)
                    }
                }
            }
            drawHill(
                color = palette.farHill,
                heights = listOf(44, 80, 72, 50, 28, 76, 56),
                rise = rise,
            )
            if (centered) {
                val reach = CenteredTreeReach.toPx()
                translate(top = -rise.toPx()) {
                    drawTree(color = palette.tree, center = size.width / 2 - reach)
                    drawTree(color = palette.tree, center = size.width / 2 + reach)
                }
            } else {
                translate(top = CornerDrop.toPx()) {
                    drawTree(color = palette.tree, center = size.width - CornerTreeEnd.toPx())
                }
            }
            drawHill(
                color = palette.nearHill,
                heights = listOf(22, 46, 34, 26, 18, 40, 30),
                rise = rise,
            )
        }
        Drawing(
            modifier = Modifier
                .align(if (centered) Alignment.BottomCenter else Alignment.BottomEnd)
                .padding(
                    end = if (centered) 0.dp else CornerHouseEnd,
                    bottom = if (centered) HouseBottom + rise else CornerHouseBottom,
                )
                .size(if (centered) HouseSize else CornerHouseSize),
            drawing = LoomDrawing.HOUSE,
        )
    }
}

private fun DrawScope.drawSun(color: Color, center: DpOffset, radius: Dp) {
    drawCircle(color = color, radius = radius.toPx(), center = fromCorner(center))
}

/** A crescent: the full circle with a second one, moved up and across, cut out of it. */
private fun DrawScope.drawMoon(color: Color, center: DpOffset, radius: Dp) {
    val moonRadius = radius.toPx()
    val middle = fromCorner(center)
    val full = Path().apply { addOval(Rect(center = middle, radius = moonRadius)) }
    val shade = Path().apply {
        addOval(
            Rect(
                center = middle + Offset(x = moonRadius * 0.55f, y = -moonRadius * 0.45f),
                radius = moonRadius,
            ),
        )
    }
    drawPath(
        path = Path.combine(operation = PathOperation.Difference, path1 = full, path2 = shade),
        color = color,
    )
}

private fun DrawScope.fromCorner(offset: DpOffset): Offset =
    Offset(x = size.width - offset.x.toPx(), y = offset.y.toPx())

private fun DrawScope.drawCloud() {
    val color = Color.White.copy(alpha = CLOUD_ALPHA)
    val left = size.width - 118.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(x = left, y = 14.dp.toPx()),
        size = Size(width = 54.dp.toPx(), height = 17.dp.toPx()),
        cornerRadius = CornerRadius(9.dp.toPx()),
    )
}

private fun DrawScope.drawStars(color: Color) {
    Stars.forEach { (across, top, radius) ->
        drawCircle(
            color = color,
            radius = radius.dp.toPx(),
            center = Offset(x = size.width * across, y = top.dp.toPx()),
        )
    }
}

private fun DrawScope.drawTree(color: Color, center: Float) {
    drawRoundRect(
        color = TrunkColor,
        topLeft = Offset(x = center - 2.dp.toPx(), y = size.height - 48.dp.toPx()),
        size = Size(width = 4.dp.toPx(), height = 26.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx()),
    )
    drawCircle(
        color = color,
        radius = 14.dp.toPx(),
        center = Offset(x = center, y = size.height - 56.dp.toPx()),
    )
}

/**
 * One hill across the whole width, as two curves. [heights] are dp above the bottom edge for the
 * start, then each curve's two handles and its end, all lifted by [rise].
 */
private fun DrawScope.drawHill(color: Color, heights: List<Int>, rise: Dp) {
    val points = HillStops.zip(heights) { across, height ->
        Offset(x = size.width * across, y = size.height - (height.dp + rise).toPx())
    }
    val hill = Path().apply {
        moveTo(x = points[0].x, y = points[0].y)
        points.drop(1).chunked(3).forEach { (rise, fall, end) ->
            cubicTo(x1 = rise.x, y1 = rise.y, x2 = fall.x, y2 = fall.y, x3 = end.x, y3 = end.y)
        }
        lineTo(x = size.width, y = size.height)
        lineTo(x = 0f, y = size.height)
        close()
    }
    drawPath(path = hill, color = color)
}
