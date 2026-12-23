package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import kotlin.math.abs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val SMALL_REACH = 1
private const val BIG_REACH = 2
private const val NEEDLES_IN_A_PAIR = 3

/**
 * What tools reach on [board].
 *
 * @param targets what needles fly to, the most useful first. Each is used once.
 */
internal class BoxBlasts(private val board: BoxBoard, targets: List<BoxCellDomain>) {
    private val targets = ArrayDeque(targets)

    fun alone(at: BoxCellDomain, tool: BoxToolDomain): BoxBlast = when (tool) {
        BoxToolDomain.SCISSORS_ACROSS ->
            BoxBlast(at = at, tool = tool, cells = cells { it.row == at.row })
        BoxToolDomain.SCISSORS_DOWN ->
            BoxBlast(at = at, tool = tool, cells = cells { it.column == at.column })
        BoxToolDomain.PINCUSHION ->
            BoxBlast(at = at, tool = tool, cells = around(at = at, reach = SMALL_REACH))
        BoxToolDomain.THIMBLE -> thimble(at = at, kind = commonestKind())
        BoxToolDomain.NEEDLE -> {
            val target = targets.removeFirstOrNull() ?: at
            val beside = cells { it == at || it.isBeside(at) }
            BoxBlast(at = at, tool = tool, cells = beside + target, target = target)
        }
    }

    /** A thimble takes every button of [kind]. */
    fun thimble(at: BoxCellDomain, kind: ButtonKindDomain?): BoxBlast = BoxBlast(
        at = at,
        tool = BoxToolDomain.THIMBLE,
        cells = ofKind(kind) + at,
    )

    /** What two tools do together, which is always more than each of them alone. */
    fun together(at: BoxCellDomain, first: BoxToolDomain, second: BoxToolDomain): List<BoxBlast> {
        val tools = listOf(first, second)
        val other = if (first == BoxToolDomain.THIMBLE) second else first
        return when {
            tools.all { it == BoxToolDomain.THIMBLE } -> listOf(
                BoxBlast(at = at, tool = BoxToolDomain.THIMBLE, cells = cells { true }),
            )
            BoxToolDomain.THIMBLE in tools -> {
                val kind = commonestKind()
                ofKind(kind).map { cell -> alone(at = cell, tool = other) } +
                    thimble(at = at, kind = kind)
            }
            tools.all { it == BoxToolDomain.NEEDLE } ->
                List(NEEDLES_IN_A_PAIR) { alone(at = at, tool = BoxToolDomain.NEEDLE) }
            BoxToolDomain.NEEDLE in tools -> {
                val needle = alone(at = at, tool = BoxToolDomain.NEEDLE)
                val carried = if (first == BoxToolDomain.NEEDLE) second else first
                listOf(needle, alone(at = needle.target ?: at, tool = carried))
            }
            tools.all { it == BoxToolDomain.PINCUSHION } -> listOf(
                BoxBlast(
                    at = at,
                    tool = BoxToolDomain.PINCUSHION,
                    cells = around(at = at, reach = BIG_REACH),
                ),
            )
            BoxToolDomain.PINCUSHION in tools ->
                around(at = at, reach = SMALL_REACH)
                    .filter { it.column == at.column || it.row == at.row }
                    .flatMap(::cross)
            else -> cross(at)
        }
    }

    private fun cross(at: BoxCellDomain): List<BoxBlast> = listOf(
        alone(at = at, tool = BoxToolDomain.SCISSORS_ACROSS),
        alone(at = at, tool = BoxToolDomain.SCISSORS_DOWN),
    )

    private fun commonestKind(): ButtonKindDomain? = board.shape.cells
        .mapNotNull(board::kind)
        .groupingBy { it }
        .eachCount()
        .maxByOrNull { it.value }
        ?.key

    private fun ofKind(kind: ButtonKindDomain?): Set<BoxCellDomain> =
        cells { cell -> kind != null && board.kind(cell) == kind }

    private fun around(at: BoxCellDomain, reach: Int): Set<BoxCellDomain> =
        cells { abs(it.column - at.column) <= reach && abs(it.row - at.row) <= reach }

    private fun cells(reached: (cell: BoxCellDomain) -> Boolean): Set<BoxCellDomain> =
        board.shape.cells.filter(reached).toSet()
}
