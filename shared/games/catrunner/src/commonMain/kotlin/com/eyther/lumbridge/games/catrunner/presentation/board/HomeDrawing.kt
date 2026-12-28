package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.catrunner.presentation.theme.GoldColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import kotlin.math.ceil
import kotlin.math.sin

private const val HEAP_FROM_SPOT = -72f
private const val HEAP_ROWS = 9
private const val HEAP_APART = 10f
private const val ROW_HIGH = 5f
private const val COUNT_UP = 62f
private const val COUNT_SIZE = 24f
private const val SECRETS_UP = 88f
private const val SECRETS_APART = 36f
private const val NOT_FOUND = 0.22f
private const val IN_THE_AIR = 4
private const val THROWS = 3f
private const val THROWN_HIGH = 160f
private const val STANDS_IN = 6f
private const val FIRST_PUSH = 3f
private const val WOBBLES = 40f
private const val WOBBLES_FOR = 0.25f

/** The cat's own roof: the heap of fish, what it found, and the thing on the edge. */
internal class HomeDrawing(
    private val run: EscapeRun,
    private val pictures: RunPictures,
    private val letters: BoardLetters,
) {
    private val spot get() = run.level.spot
    private val heap = heapSpots()

    fun DrawScope.draw(camera: RunCamera) {
        if (run.phase != RunPhaseDomain.HOME) return
        val seconds = run.phaseSeconds
        val counted = run.tale.fishAt(seconds)
        val middle = spot + HEAP_FROM_SPOT
        // With more fish than the heap has room for, one drawing stands for several.
        val fishPerDrawing = maxOf(1, ceil(run.fish / heap.size.toFloat()).toInt())
        val drawings = ceil(counted / fishPerDrawing.toFloat()).toInt()
        with(pictures) {
            for (index in 0 until drawings) {
                val at = heap[index]
                draw(
                    name = "fish_${index % 2}",
                    at = camera.spot(x = middle + at.x, height = at.y),
                )
            }
            if (counted in 1 until run.fish) drawThrown(camera, middle, seconds)
        }
        with(letters) {
            write(
                text = counted.toString(),
                at = camera.spot(x = middle, height = COUNT_UP),
                size = COUNT_SIZE,
                colour = GoldColour,
                outline = OutlineColour,
            )
        }
        drawSecrets(camera, middle, shown = run.tale.secretsAt(seconds))
        drawLoot(camera)
    }

    private fun DrawScope.drawThrown(camera: RunCamera, middle: Float, seconds: Float) =
        repeat(IN_THE_AIR) { index ->
            val part = (seconds * THROWS + index / IN_THE_AIR.toFloat()) % 1
            val x = spot + (middle - spot) * part
            val height = 20 + THROWN_HIGH * part * (1 - part)
            with(pictures) {
                draw(name = "fish_0", at = camera.spot(x = x, height = height), turn = part * 280)
            }
        }

    private fun DrawScope.drawSecrets(camera: RunCamera, middle: Float, shown: Int) =
        repeat(shown) { index ->
            val x = middle + (index - (run.level.secrets - 1) / 2f) * SECRETS_APART
            with(pictures) {
                draw(
                    name = "golden",
                    at = camera.spot(x = x, height = SECRETS_UP),
                    alpha = if (index < run.secrets.size) 1f else NOT_FOUND,
                )
            }
        }

    private fun DrawScope.drawLoot(camera: RunCamera) {
        if (run.phaseSeconds > run.tale.fallsAt) return
        val sinceFirst = run.phaseSeconds - run.tale.pawAt
        val sinceSecond = run.phaseSeconds - run.tale.secondPawAt
        val pushed = when {
            sinceFirst < 0 -> 0f
            sinceSecond < 0 -> FIRST_PUSH
            else -> FIRST_PUSH * 2
        }
        val wobbles = sinceFirst in 0f..WOBBLES_FOR || sinceSecond in 0f..WOBBLES_FOR
        with(pictures) {
            draw(
                name = run.level.loot.spriteName,
                at = camera.spot(x = run.level.shelf - STANDS_IN + pushed, height = 0f),
                turn = if (wobbles) sin(sinceFirst * WOBBLES) * 4 else 0f,
            )
        }
    }

    private companion object {
        fun heapSpots(): List<Offset> = List(HEAP_ROWS) { row ->
            List(HEAP_ROWS - row) { index ->
                Offset(
                    x = (index - (HEAP_ROWS - 1 - row) / 2f) * HEAP_APART + row % 2 * 2 - 1,
                    y = row * ROW_HIGH + 3,
                )
            }
        }.flatten()
    }
}
