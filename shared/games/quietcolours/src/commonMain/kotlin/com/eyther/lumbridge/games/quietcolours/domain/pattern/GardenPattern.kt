package com.eyther.lumbridge.games.quietcolours.domain.pattern

import com.eyther.lumbridge.games.quietcolours.domain.model.PieceDomain
import kotlin.math.PI
import kotlin.math.abs

private const val SOIL = 640.0

// Tall flowers at night or by day, the far ones behind the near ones.
internal val GardenPattern = PatternMaker { dice ->
    val stems = List(9) { index ->
        18 + index * 41 + dice.between(-10.0, 10.0) to dice.between(130.0, 430.0)
    }

    buildList {
        add(groundPiece())
        add(
            PieceDomain(
                colour = dice.pick(listOf(4, 8)),
                outline = Outlines.circle(x = dice.between(80.0, 280.0), y = 118.0, radius = 62.0),
            ),
        )
        repeat(16) {
            val outline = Outlines.circle(
                x = dice.between(8.0, 352.0),
                y = dice.between(12.0, 330.0),
                radius = dice.between(4.0, 7.0),
            )
            add(PieceDomain(colour = LIGHT, outline = outline))
        }
        stems.sortedBy { (_, top) -> top }.forEach { (x, top) ->
            addAll(stem(dice = dice, x = x, top = top))
            addAll(flower(dice = dice, x = x, y = top))
        }
    }
}

private fun stem(dice: Dice, x: Double, top: Double): List<PieceDomain> = buildList {
    val foot = x + dice.between(-24.0, 24.0)
    val leaves = dice.pick(listOf(5, 6, 9))
    val middle = (top + SOIL) / 2
    add(
        PieceDomain(
            colour = DARK,
            outline = "M${foot - 3} ${SOIL}Q${foot - 3} $middle ${x - 2} ${top}L${x + 2} $top" +
                "Q${foot + 4} $middle ${foot + 4} ${SOIL}Z",
        ),
    )
    val places = generateSequence(top + 56) { y -> y + 30 }.takeWhile { y -> y < 610 }
    places.forEachIndexed { index, y ->
        val down = (y - top) / (SOIL - top)
        add(
            PieceDomain(
                colour = if (index % 3 == 0) LAST_COLOUR else leaves,
                outline = Outlines.leaf(
                    x = x + (foot - x) * down * down,
                    y = y,
                    length = dice.between(28.0, 44.0),
                    width = 13.0,
                    angle = if (index % 2 == 0) -2.64 else -0.5,
                ),
            ),
        )
    }
}

private fun flower(dice: Dice, x: Double, y: Double): List<PieceDomain> {
    val kind = dice.roll()

    return when {
        kind < 0.55 -> PatternWheel(
            dice = dice,
            x = x,
            y = y,
            radius = dice.between(24.0, 42.0),
            petals = dice.pick(listOf(6, 8, 9)),
        )
            .make()
        kind < 0.8 -> tulip(colour = dice.pick(listOf(4, 7, 10)), x = x, y = y + 10)
        else -> berries(x = x, y = y)
    }
}

private fun tulip(colour: Int, x: Double, y: Double): List<PieceDomain> = buildList {
    (-3..3).forEach { petal ->
        add(
            PieceDomain(
                colour = if (petal % 2 == 0) colour else LIGHT,
                outline = Outlines.leaf(
                    x = x,
                    y = y,
                    length = 46.0 - abs(petal) * 4,
                    width = 9.0,
                    angle = -PI / 2 + petal * 0.42,
                ),
            ),
        )
    }
    add(PieceDomain(colour = DARK, outline = Outlines.circle(x = x, y = y, radius = 9.0)))
}

private fun berries(x: Double, y: Double): List<PieceDomain> = List(6) { index ->
    val right = index % 2 == 1
    PieceDomain(
        colour = if (right) 4 else 5,
        outline = Outlines.circle(
            x = if (right) x + 9 else x - 9,
            y = y + index * 9,
            radius = 10.0,
        ),
    )
}
