package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxStep
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

private const val GRAVITY = 62f
private const val LANDING = 0.05f
private const val LEAN = 0.32f
private const val SHAKES = 4
private const val SHAKEN_BY = 7f
private const val NEW_TOOL_GROWS = 1.4f

/** Moves the pieces from how they lay to how a step leaves them. */
internal class BoxMotion(private val before: BoxBoard, private val step: BoxStep) {
    private val after = step.round.board
    private val cameFrom = before.shape.cells.mapNotNull { cell ->
        before[cell]?.let { piece -> piece.id to cell }
    }.toMap()
    private val newInColumn = after.shape.cells
        .filter { cell -> after[cell]?.id !in cameFrom }
        .groupingBy { it.column }
        .eachCount()

    private val bossIsHit = step is BoxStep.Cleared && before.shape.cells.any { cell ->
        before.isBoss(cell) && (cell in step.cells || step.cells.any(cell::isBeside))
    }

    val seconds: Float = when (step) {
        is BoxStep.Swapped -> 0.15f
        is BoxStep.Refused -> 0.26f
        is BoxStep.Cleared -> if (step.blasts.isEmpty()) 0.2f else 0.42f
        is BoxStep.KeysOut -> 0.35f
        is BoxStep.Fell -> sqrt(2 * longestFall() / GRAVITY) + LANDING
        is BoxStep.Fluttered -> 0.2f
        is BoxStep.BossMoved -> 0.45f
        is BoxStep.JarFilled -> 0.5f
        is BoxStep.Shaken -> 0.5f
    }

    fun pieces(passed: Float): List<PlacedPiece> {
        val part = (passed / seconds).coerceIn(0f, 1f)
        return when (step) {
            is BoxStep.Swapped -> sliding(ease(part))
            is BoxStep.Refused -> leaning(step = step, by = LEAN * sin(part * PI.toFloat()))
            is BoxStep.Cleared -> clearing(step = step, part = part)
            is BoxStep.KeysOut -> leaving(step = step, part = part)
            is BoxStep.Fell -> falling(passed)
            is BoxStep.Fluttered -> resting(if (part < HALF) before else after)
            is BoxStep.BossMoved -> sliding(ease(part))
            is BoxStep.JarFilled -> appearing(at = step.at, part = part)
            is BoxStep.Shaken -> sliding(ease(part))
        }
    }

    private fun resting(board: BoxBoard): List<PlacedPiece> = board.shape.cells
        .mapNotNull { cell ->
            board[cell]?.let { piece -> PlacedPiece(piece = piece, at = BoxPlaces.middle(cell)) }
        }

    private fun sliding(part: Float): List<PlacedPiece> = eachAfter { cell, piece ->
        val from = BoxPlaces.middle(cameFrom[piece.id] ?: cell)
        PlacedPiece(
            piece = piece,
            at = lerp(start = from, stop = BoxPlaces.middle(cell), fraction = part),
        )
    }

    private fun leaning(step: BoxStep.Refused, by: Float): List<PlacedPiece> =
        eachAfter { cell, piece ->
            val towards = when (cell) {
                step.from -> step.to
                step.to -> step.from
                else -> cell
            }
            PlacedPiece(
                piece = piece,
                at = lerp(
                    start = BoxPlaces.middle(cell),
                    stop = BoxPlaces.middle(towards),
                    fraction = by,
                ),
            )
        }

    private fun clearing(step: BoxStep.Cleared, part: Float): List<PlacedPiece> {
        val made = after.shape.cells.mapNotNull { cell ->
            val tool = after[cell]
            if (tool == null || tool.id in cameFrom) return@mapNotNull null
            PlacedPiece(
                piece = tool,
                at = BoxPlaces.middle(cell),
                scale = part * (NEW_TOOL_GROWS - part * (NEW_TOOL_GROWS - 1)),
            )
        }
        val old = before.shape.cells.mapNotNull { cell ->
            val piece = before[cell] ?: return@mapNotNull null
            val stays = after[cell]?.id == piece.id
            val shakes = piece is BoxPieceDomain.Boss && bossIsHit
            PlacedPiece(
                piece = if (stays) after[cell] ?: piece else piece,
                at = BoxPlaces.middle(cell),
                scale = if (stays) 1f else (1 + part) * (1 - part * part),
                turn = when {
                    !stays -> part * 50
                    shakes -> sin(part * PI.toFloat() * SHAKES) * SHAKEN_BY
                    else -> 0f
                },
            )
        }
        return old + made
    }

    // Down through the bottom of the box.
    private fun leaving(step: BoxStep.KeysOut, part: Float): List<PlacedPiece> =
        resting(before).map { placed ->
            val leaves = step.cells.any { cell -> before[cell] == placed.piece }
            val down = if (leaves) part * part * BoxPlaces.TILE else 0f
            placed.copy(at = placed.at + Offset(x = 0f, y = down))
        }

    private fun falling(passed: Float): List<PlacedPiece> = eachAfter { cell, piece ->
        val rows = rowsFallen(cell, piece)
        val fallen = (GRAVITY / 2 * passed * passed).coerceAtMost(rows)
        PlacedPiece(
            piece = piece,
            at = BoxPlaces.middle(column = cell.column.toFloat(), row = cell.row - rows + fallen),
        )
    }

    private fun appearing(at: BoxCellDomain, part: Float): List<PlacedPiece> =
        eachAfter { cell, piece ->
            PlacedPiece(
                piece = piece,
                at = BoxPlaces.middle(cell),
                scale = if (cell == at) 1 + sin(part * PI.toFloat()) * 0.6f else 1f,
            )
        }

    private fun eachAfter(
        place: (cell: BoxCellDomain, piece: BoxPieceDomain) -> PlacedPiece,
    ): List<PlacedPiece> = after.shape.cells.mapNotNull { cell ->
        after[cell]?.let { piece -> place(cell, piece) }
    }

    private fun longestFall(): Float = after.shape.cells.maxOf { cell ->
        after[cell]?.let { piece -> rowsFallen(cell, piece) } ?: 0f
    }

    // What is new starts above the box, as high as there are new ones in its column.
    private fun rowsFallen(cell: BoxCellDomain, piece: BoxPieceDomain): Float {
        val from = cameFrom[piece.id] ?: return newInColumn.getValue(cell.column).toFloat()
        return (cell.row - from.row).toFloat()
    }

    private fun ease(part: Float): Float = part * part * (3 - 2 * part)

    private companion object {
        const val HALF = 0.5f
    }
}
