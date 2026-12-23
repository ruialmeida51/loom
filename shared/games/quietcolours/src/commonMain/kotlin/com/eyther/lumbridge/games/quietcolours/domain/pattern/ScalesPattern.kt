package com.eyther.lumbridge.games.quietcolours.domain.pattern

import com.eyther.lumbridge.games.quietcolours.domain.model.PieceDomain

// Overlapping scales, each with a little fan inside, laid from the bottom up like a roof.
internal val ScalesPattern = PatternMaker { dice ->
    val width = dice.pick(listOf(90, 120, 120)).toDouble()
    val colours = listOf(dice.whole(4, 6), dice.whole(7, 8), dice.whole(9, 10))
    val slant = dice.chance(0.66)
    val rows = ((640 + width) / (width / 2)).toInt()
    val columns = (360 / width).toInt()

    buildList {
        add(groundPiece())
        for (row in rows downTo 0) {
            for (column in -1..columns) {
                val shift = if (row % 2 == 1) width / 2 else 0.0
                val turn = if (slant) row + column + 1 else row
                addAll(
                    scale(
                        x = column * width + shift + width / 2,
                        y = row * width / 2 + 6,
                        radius = width / 2,
                        colour = colours[turn % colours.size],
                        fan = colours[(row + 1) % colours.size],
                    ),
                )
            }
        }
    }
}

private fun scale(
    x: Double,
    y: Double,
    radius: Double,
    colour: Int,
    fan: Int,
): List<PieceDomain> = buildList {
    listOf(1.0 to DARK, 0.86 to colour, 0.6 to LIGHT).forEach { (share, circleColour) ->
        val outline = Outlines.circle(x = x, y = y, radius = radius * share)
        add(PieceDomain(colour = circleColour, outline = outline))
    }
    val blades = if (radius < 50) 3 else 5
    repeat(blades) { blade ->
        add(
            PieceDomain(
                colour = fan,
                outline = Outlines.petal(
                    x = x,
                    y = y,
                    inner = radius * 0.12,
                    outer = radius * 0.56,
                    angle = -2.75 + blade * 2.36 / (blades - 1),
                    spread = 0.2,
                ),
            ),
        )
    }
}
