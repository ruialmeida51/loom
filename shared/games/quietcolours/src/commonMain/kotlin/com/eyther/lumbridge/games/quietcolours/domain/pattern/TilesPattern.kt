package com.eyther.lumbridge.games.quietcolours.domain.pattern

import com.eyther.lumbridge.games.quietcolours.domain.model.PieceDomain

private const val TILE = 90.0

// A tiled floor, in one design or two that take turns.
internal val TilesPattern = PatternMaker { dice ->
    val takesTurns = dice.chance(0.6)

    buildList {
        repeat(8) { row ->
            repeat(4) { column ->
                val other = takesTurns && (row + column) % 2 == 1
                addAll(
                    tile(
                        dice = dice.forPart(if (other) 2 else 1),
                        x = column * TILE,
                        y = row * TILE - 40,
                        ground = if (other) GROUND else LIGHT,
                    ),
                )
            }
        }
    }
}

private fun tile(dice: Dice, x: Double, y: Double, ground: Int): List<PieceDomain> = buildList {
    // Five different colours, so even a floor of one design is not dull to fill in.
    val brights = (FIRST_BRIGHT..LAST_COLOUR).toList()
    val main = dice.pick(brights)
    val accent = dice.pick(brights - main)
    val centre = dice.pick(brights - main - accent)
    val middle = dice.pick(listOf(DARK, LIGHT) - ground)
    val centreX = x + TILE / 2
    val centreY = y + TILE / 2

    fun petals(colour: Int, count: Int, first: Int, outer: Double, inner: Double, spread: Double) =
        (first until count step if (count == 8) 2 else 1).forEach { index ->
            val angle = index * Outlines.FULL_TURN / count
            val outline = Outlines.petal(centreX, centreY, inner, outer, angle, spread)
            add(PieceDomain(colour = colour, outline = outline))
        }

    fun diamond(colour: Int, size: Double) = add(
        PieceDomain(
            colour = colour,
            outline = Outlines.polygon(
                centreX to centreY - size,
                centreX + size to centreY,
                centreX to centreY + size,
                centreX - size to centreY,
            ),
        ),
    )

    add(PieceDomain(colour = ground, outline = Outlines.rectangle(x, y, TILE, TILE)))
    listOf(x to 1, x + TILE to -1).forEach { (cornerX, right) ->
        listOf(y to 1, y + TILE to -1).forEach { (cornerY, down) ->
            listOf(0.42 to main, 0.3 to middle, 0.17 to accent).forEach { (share, colour) ->
                val reach = TILE * share
                val outline = tileCorner(cornerX, cornerY, right * reach, down * reach)
                add(PieceDomain(colour = colour, outline = outline))
            }
        }
    }
    when (dice.whole(0, 2)) {
        0 -> {
            petals(main, count = 4, first = 0, outer = 40.0, inner = 5.0, spread = 0.55)
            petals(accent, count = 4, first = 0, outer = 29.0, inner = 9.0, spread = 0.3)
        }
        1 -> {
            petals(main, count = 8, first = 0, outer = 35.0, inner = 6.0, spread = 0.36)
            petals(accent, count = 8, first = 1, outer = 25.0, inner = 6.0, spread = 0.36)
        }
        else -> {
            diamond(main, size = 33.0)
            diamond(accent, size = 21.0)
        }
    }
    add(PieceDomain(colour = centre, outline = Outlines.circle(centreX, centreY, radius = 9.0)))
}

/** A quarter circle in a tile's corner. The signs of [width] and [height] point into the tile. */
private fun tileCorner(x: Double, y: Double, width: Double, height: Double): String =
    "M$x ${y}L${x + width} ${y}Q${x + width} ${y + height} $x ${y + height}Z"
