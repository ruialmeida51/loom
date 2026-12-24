package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlin.math.floor

private const val FLOORS = 4
private const val PER_FLOOR = 3
private const val MOST_KEPT = 200
private const val TOPS = 10
private const val FIR_LAYERS = 3

/**
 * A row of houses behind the roofs, always the same ones in the same place.
 *
 * @param apart from one house to the next.
 * @param lowest the height of the lowest, and the others are up to [varies] higher.
 */
internal class TownLayer(
    private val apart: Float,
    private val lowest: Float,
    private val varies: Float,
    private val seed: Int,
) {
    private val houses = mutableMapOf<Int, TownHouse>()
    private val shape = Path()

    /**
     * @param ground where they stand.
     * @param gone how far they have moved to the left.
     */
    fun DrawScope.draw(
        area: Rect,
        skyline: Skyline,
        ground: Float,
        gone: Float,
        colour: Color,
        lit: Color,
    ) {
        val first = floor((gone + area.left) / apart).toInt() - 1
        val last = floor((gone + area.right) / apart).toInt() + 1
        for (index in first..last) {
            val house = house(index)
            val corner = Offset(x = index * apart - gone, y = ground)
            val top = skyline.tops[house.roll]
            if (top.stands) {
                drawStanding(top = top, house = house, foot = corner, area.bottom, colour)
            } else {
                drawHouse(house, top, corner, area.bottom, colour, lit)
            }
        }
    }

    private fun house(index: Int): TownHouse {
        if (houses.size == MOST_KEPT) houses.clear()
        return houses.getOrPut(index) {
            val dice = Dice(index * 77 + seed)
            TownHouse(
                height = lowest + dice.roll() * varies,
                width = apart * dice.between(from = 0.8f, to = 1.1f),
                roll = dice.below(TOPS),
                windows = List(FLOORS * PER_FLOOR) { dice.chance(0.3f) },
            )
        }
    }

    private fun DrawScope.drawHouse(
        house: TownHouse,
        kind: TownTop,
        corner: Offset,
        bottom: Float,
        colour: Color,
        lit: Color,
    ) {
        val top = corner.y - house.height
        drawRect(
            color = colour,
            topLeft = Offset(x = corner.x, y = top),
            size = Size(width = house.width + 1, height = bottom - top),
        )
        drawTop(kind, house.width, corner = Offset(x = corner.x, y = top), colour, lit)
        house.windows.forEachIndexed { index, isLit ->
            if (!isLit) return@forEachIndexed
            val column = index % PER_FLOOR
            drawRect(
                color = lit,
                topLeft = Offset(
                    x = corner.x + house.width * (0.16f + column * 0.27f),
                    y = top + 16 + index / PER_FLOOR * 28,
                ),
                size = Size(width = house.width * 0.13f, height = 13f),
            )
        }
    }

    private fun DrawScope.drawTop(
        kind: TownTop,
        width: Float,
        corner: Offset,
        colour: Color,
        lit: Color,
    ) {
        val middle = corner.x + width / 2
        when (kind) {
            TownTop.POINTED ->
                drawPoint(middle, top = corner.y - width * 0.4f, corner.y + 1, width + 8, colour)
            TownTop.SNOWED -> {
                val peak = corner.y - width * 0.45f
                drawPoint(middle, top = peak - 5, corner.y + 1, width + 14, Color.White)
                drawPoint(middle, top = peak + 9, corner.y + 1, width - 6, colour)
            }
            TownTop.TENT -> {
                drawPoint(middle, top = corner.y - width * 0.5f, corner.y + 8, width + 14, colour)
                drawPoint(middle, top = corner.y - width * 0.5f, corner.y + 8, width / 3, lit)
                drawCircle(
                    color = lit,
                    radius = 4f,
                    center = Offset(x = middle, y = corner.y - width * 0.5f - 4),
                )
            }
            TownTop.CHIMNEY -> drawRect(
                color = colour,
                topLeft = Offset(x = corner.x + width * 0.6f, y = corner.y - 18),
                size = Size(width = 9f, height = 20f),
            )
            TownTop.DOME -> drawDome(at = Offset(x = middle, y = corner.y), width * 0.34f, colour)
            TownTop.FLAT, TownTop.TREE, TownTop.FIR, TownTop.CRANE, TownTop.MAST -> Unit
        }
    }

    private fun DrawScope.drawDome(at: Offset, radius: Float, colour: Color) {
        drawCircle(color = colour, radius = radius, center = at)
        drawRect(
            color = colour,
            topLeft = at - Offset(x = 1.5f, y = radius + 16),
            size = Size(width = 3f, height = 18f),
        )
    }

    private fun DrawScope.drawPoint(
        middle: Float,
        top: Float,
        bottom: Float,
        width: Float,
        colour: Color,
    ) {
        shape.rewind()
        shape.moveTo(middle - width / 2, bottom)
        shape.lineTo(middle, top)
        shape.lineTo(middle + width / 2, bottom)
        shape.close()
        drawPath(path = shape, color = colour)
    }

    private fun DrawScope.drawStanding(
        top: TownTop,
        house: TownHouse,
        foot: Offset,
        bottom: Float,
        colour: Color,
    ) {
        val height = house.height
        val width = house.width
        val middle = foot.x + width / 2
        // Everything grows out of the same ground.
        drawRect(
            color = colour,
            topLeft = Offset(x = foot.x - 2, y = foot.y - 24),
            size = Size(width = width + 14, height = bottom - foot.y + 24),
        )
        when (top) {
            TownTop.TREE -> {
                drawCircle(
                    color = colour,
                    radius = width * 0.56f,
                    center = Offset(x = middle, y = foot.y - height * 0.6f),
                )
                drawPost(middle, from = foot.y - height * 0.6f, to = foot.y, width = 8f, colour)
            }
            TownTop.FIR -> repeat(FIR_LAYERS) { layer ->
                val from = foot.y - height * (0.45f + layer * 0.25f)
                drawPoint(
                    middle = middle,
                    top = from,
                    bottom = from + height * 0.45f,
                    width = width * (0.7f + (FIR_LAYERS - layer) * 0.12f),
                    colour = lerp(colour, Color.White, layer * 0.12f),
                )
            }
            TownTop.CRANE -> drawCrane(middle, foot.y - height * 1.5f, foot.y, width, colour)
            TownTop.MAST -> {
                drawPost(middle, from = foot.y - height * 1.2f, to = foot.y, width = 4f, colour)
                drawPoint(
                    middle = middle + width * 0.2f,
                    top = foot.y - height * 1.1f,
                    bottom = foot.y - 30,
                    width = width * 0.7f,
                    colour = colour,
                )
            }
            TownTop.FLAT, TownTop.POINTED, TownTop.CHIMNEY, TownTop.DOME, TownTop.SNOWED,
            TownTop.TENT,
            -> Unit
        }
    }

    private fun DrawScope.drawCrane(
        middle: Float,
        top: Float,
        ground: Float,
        width: Float,
        colour: Color,
    ) {
        drawPost(middle, from = top, to = ground, width = 9f, colour)
        drawRect(
            color = colour,
            topLeft = Offset(x = middle - width * 0.4f, y = top),
            size = Size(width = width * 1.5f, height = 8f),
        )
        drawPost(middle + width, from = top, to = top + 46, width = 2.5f, colour)
        drawRect(
            color = colour,
            topLeft = Offset(x = middle + width - 9, y = top + 46),
            size = Size(width = 18f, height = 13f),
        )
    }

    private fun DrawScope.drawPost(
        x: Float,
        from: Float,
        to: Float,
        width: Float,
        colour: Color,
    ) = drawRect(
        color = colour,
        topLeft = Offset(x = x - width / 2, y = from),
        size = Size(width = width, height = to - from),
    )
}
