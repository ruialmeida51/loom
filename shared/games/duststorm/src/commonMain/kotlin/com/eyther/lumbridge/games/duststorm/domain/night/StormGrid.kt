package com.eyther.lumbridge.games.duststorm.domain.night

import kotlin.math.floor
import kotlin.math.hypot

private const val SIDE = 48f
private const val WIDEST_FOE = 20f
private const val ROW = 4096

/** Finds who is near without asking everybody. */
internal class StormGrid {
    private val cells = HashMap<Int, MutableList<StormFoe>>()

    fun fill(foes: List<StormFoe>) {
        cells.values.forEach(MutableList<StormFoe>::clear)
        for (foe in foes) cells.getOrPut(key(cell(foe.x), cell(foe.y))) { mutableListOf() } += foe
    }

    fun beside(foe: StormFoe): List<StormFoe> =
        cells[key(cell(foe.x), cell(foe.y))].orEmpty()

    /** Calls [action] for everyone alive within [reach], with how far away they are. */
    inline fun near(
        x: Float,
        y: Float,
        reach: Float,
        action: (foe: StormFoe, distance: Float) -> Unit,
    ) {
        for (column in cell(x - reach - WIDEST_FOE)..cell(x + reach + WIDEST_FOE)) {
            for (row in cell(y - reach - WIDEST_FOE)..cell(y + reach + WIDEST_FOE)) {
                for (foe in cells[key(column, row)] ?: continue) {
                    if (!foe.alive) continue
                    val distance = hypot(foe.x - x, foe.y - y)
                    if (distance < reach + foe.radius) action(foe, distance)
                }
            }
        }
    }

    fun cell(at: Float): Int = floor(at / SIDE).toInt()

    fun key(column: Int, row: Int): Int = column * ROW + row
}
