package com.eyther.lumbridge.core.presentation.components.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
 * Where the parts of a scene stand.
 *
 * @param rise How much higher the hills and trees are than drawn.
 * @param light Where the sun or moon sits, in from the top end corner.
 * @param treeCenters How far across the canvas each tree stands, in pixels.
 */
private class SceneLayout(
    val houseSize: DpSize,
    val houseAlignment: Alignment,
    val housePadding: PaddingValues,
    val rise: Dp,
    val light: DpOffset,
    val lightRadius: Dp,
    val treeCenters: DrawScope.() -> List<Float>,
)

// Small enough for a low card, with its light beside the roof.
private val CornerLayout = SceneLayout(
    houseSize = DpSize(width = 84.dp, height = 70.dp),
    houseAlignment = Alignment.BottomEnd,
    housePadding = PaddingValues(end = 24.dp, bottom = 12.dp),
    rise = (-12).dp,
    light = DpOffset(x = 28.dp, y = 28.dp),
    lightRadius = 15.dp,
    treeCenters = { listOf(size.width - 122.dp.toPx()) },
)

// Its light stays off the menu in the page's corner.
private val CenteredLayout = SceneLayout(
    houseSize = DpSize(width = 98.dp, height = 82.dp),
    houseAlignment = Alignment.BottomCenter,
    housePadding = PaddingValues(bottom = 38.dp),
    rise = 18.dp,
    light = DpOffset(x = 82.dp, y = 58.dp),
    lightRadius = 22.dp,
    treeCenters = {
        val reach = 98.dp.toPx()
        listOf(size.width / 2 - reach, size.width / 2 + reach)
    },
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
    val layout = if (centered) CenteredLayout else CornerLayout
    Box(modifier = modifier) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(brush = Brush.verticalGradient(colors = palette.sky))
            if (showLights) drawLights(sky = sky, layout = layout)
            drawHill(
                color = palette.farHill,
                heights = listOf(44, 80, 72, 50, 28, 76, 56),
                rise = layout.rise,
            )
            translate(top = -layout.rise.toPx()) {
                layout.treeCenters(this).forEach { center ->
                    drawTree(color = palette.tree, center = center)
                }
            }
            drawHill(
                color = palette.nearHill,
                heights = listOf(22, 46, 34, 26, 18, 40, 30),
                rise = layout.rise,
            )
        }
        Drawing(
            modifier = Modifier
                .align(layout.houseAlignment)
                .padding(layout.housePadding)
                .size(layout.houseSize),
            drawing = LoomDrawing.HOUSE,
        )
    }
}

private fun DrawScope.drawLights(sky: HouseSky, layout: SceneLayout) {
    val color = sky.palette.light
    val center = layout.light
    val radius = layout.lightRadius
    when (sky) {
        HouseSky.DAY -> {
            drawSun(color = color, center = center, radius = radius)
            drawCloud()
        }
        HouseSky.DUSK -> drawSun(color = color, center = center, radius = radius)
        HouseSky.NIGHT -> {
            drawStars(color = color)
            drawMoon(color = color, center = center, radius = radius)
        }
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
