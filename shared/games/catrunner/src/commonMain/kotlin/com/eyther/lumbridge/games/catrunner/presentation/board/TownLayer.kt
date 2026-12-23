package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.presentation.theme.windows
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlin.math.floor

private const val FLOORS = 4
private const val PER_FLOOR = 3
private const val MOST_KEPT = 200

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
    fun DrawScope.draw(area: Rect, ground: Float, gone: Float, colour: Color, lit: Color) {
        val first = floor((gone + area.left) / apart).toInt() - 1
        val last = floor((gone + area.right) / apart).toInt() + 1
        for (index in first..last) {
            drawHouse(
                house = house(index),
                corner = Offset(x = index * apart - gone, y = ground),
                bottom = area.bottom,
                colour = colour,
                lit = lit,
            )
        }
    }

    private fun house(index: Int): TownHouse {
        if (houses.size == MOST_KEPT) houses.clear()
        return houses.getOrPut(index) {
            val dice = Dice(index * 77 + seed)
            TownHouse(
                height = lowest + dice.roll() * varies,
                width = apart * dice.between(from = 0.8f, to = 1.1f),
                top = when (dice.below(10)) {
                    in 0..3 -> TownTop.POINTED
                    4, 5 -> TownTop.CHIMNEY
                    6 -> TownTop.DOME
                    else -> TownTop.FLAT
                },
                windows = List(FLOORS * PER_FLOOR) { dice.chance(0.3f) },
            )
        }
    }

    private fun DrawScope.drawHouse(
        house: TownHouse,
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
        drawTop(house = house, corner = Offset(x = corner.x, y = top), colour = colour)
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

    private fun DrawScope.drawTop(house: TownHouse, corner: Offset, colour: Color) {
        val width = house.width
        val middle = corner.x + width / 2
        when (house.top) {
            TownTop.FLAT -> Unit
            TownTop.POINTED -> {
                shape.rewind()
                shape.moveTo(corner.x - 4, corner.y + 1)
                shape.lineTo(middle, corner.y - width * 0.4f)
                shape.lineTo(corner.x + width + 4, corner.y + 1)
                shape.close()
                drawPath(path = shape, color = colour)
            }
            TownTop.CHIMNEY -> drawRect(
                color = colour,
                topLeft = Offset(x = corner.x + width * 0.6f, y = corner.y - 18),
                size = Size(width = 9f, height = 20f),
            )
            TownTop.DOME -> {
                val radius = width * 0.34f
                drawCircle(
                    color = colour,
                    radius = radius,
                    center = Offset(x = middle, y = corner.y),
                )
                drawRect(
                    color = colour,
                    topLeft = Offset(x = middle - 1.5f, y = corner.y - radius - 16),
                    size = Size(width = 3f, height = 18f),
                )
            }
        }
    }
}
