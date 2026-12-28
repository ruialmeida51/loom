package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.catrunner.domain.run.heightAt
import kotlin.math.abs
import kotlin.math.sin

private const val PIXELS_PER_FRAME = 9f
private const val WAVES = 7f
private const val HOPS = 11f
private const val HOPS_HIGH = 5f
private const val STANDS_BEFORE_EDGE = 40f
private const val MARK_UP = 92f
private const val MARK_JUMPS = 9f
private const val WAKES_FOR = 1.2f
private const val CATCHES = 2
private const val FRAMES = 8

/** Fátima, asleep, behind the cat, and at the end of the last roof with nowhere to go. */
internal class ChaserDrawing(private val pictures: RunPictures) {

    fun DrawScope.draw(run: EscapeRun, camera: RunCamera, seconds: Float) = with(pictures) {
        val chaser = run.chaser
        val x = minOf(run.seen.chaserX, run.level.edge - STANDS_BEFORE_EDGE)
        val gaveUp = run.phase == RunPhaseDomain.ESCAPING ||
            run.phase == RunPhaseDomain.COMING_HOME || run.phase == RunPhaseDomain.HOME
        val height = if (gaveUp) {
            run.level.heightAt(x) + abs(sin(seconds * HOPS)) * HOPS_HIGH
        } else {
            chaser.height
        }
        val name = when {
            run.wasCaught && run.phase == RunPhaseDomain.LOST -> "fatima_throws_$CATCHES"
            gaveUp -> "fatima_throws_${(seconds * WAVES).toInt() % 2 * 3}"
            chaser.runs -> "fatima_${(x / PIXELS_PER_FRAME).toInt().mod(FRAMES)}"
            else -> "fatima_0"
        }
        draw(name = name, at = camera.spot(x = x, height = height))
        val wakes = chaser.wakes != null && !chaser.runs
        if (wakes || gaveUp && run.phaseSeconds < WAKES_FOR) {
            val up = MARK_UP + abs(sin(seconds * MARK_JUMPS)) * HOPS_HIGH
            draw(name = "warn", at = camera.spot(x = x + 6, height = height + up), scale = WARNS)
        }
    }

    companion object {
        const val WARNS = PIXEL * 2
    }
}
