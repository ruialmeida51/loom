package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun

private const val STIFF = 420f
private const val CALMS = 24f
private const val SWING_STIFF = 300f
private const val SWING_CALMS = 14f
private const val SWINGS_MOST = 5f
private const val SQUASH = 0.28f
private const val SHADOWS = 5
private const val FLASHES = 14
private const val BLINKS = 10f
private const val BLINKS_WITHIN = 1.6f
private const val PUTS_IT_DOWN = 0.35f

private val Streak = Color(0xFFFFF6E4)

/** The cat of a level: how it squashes and stretches, and what is around it. */
internal class RunnerDrawing(
    private val run: EscapeRun,
    private val pictures: RunPictures,
    private val cat: CatDrawing,
) {
    private var squash = 0f
    private var squashSpeed = 0f
    private var swing = 0f
    private var swingSpeed = 0f
    private val shadows = ArrayDeque<Offset>()

    /** Squashes it, or stretches it for less than zero. */
    fun press(part: Float) {
        squash = part
        squashSpeed = 0f
    }

    /** What it carries is thrown up, or down for less than zero. */
    fun swing(pace: Float) {
        swingSpeed += pace
    }

    fun onFrame(seconds: Float) {
        squashSpeed += (-squash * STIFF - squashSpeed * CALMS) * seconds
        squash = (squash + squashSpeed * seconds).coerceIn(-1f, 1f)
        swingSpeed += (-swing * SWING_STIFF - swingSpeed * SWING_CALMS) * seconds
        swing = (swing + swingSpeed * seconds).coerceIn(-SWINGS_MOST, SWINGS_MOST)
        shadows.addLast(Offset(x = run.seen.x, y = run.seen.height))
        if (shadows.size > SHADOWS) shadows.removeAt(0)
    }

    fun DrawScope.draw(camera: RunCamera, seconds: Float) {
        val state = run.cat
        // It flickers while nothing can hurt it.
        val isSafe = state.safe > 0 && run.phase == RunPhaseDomain.RUNNING
        if (isSafe && (seconds * FLASHES).toInt() % 2 == 1) return
        val at = camera.spot(x = run.seen.x, height = run.seen.height)
        if (state.slams) drawStreaks(at)
        if (state.dashing > 0) drawShadows(camera)
        val (pose, frame) = CatPose.of(run = run, seconds = seconds)
        val wide = if (state.slams) 1 - SQUASH else 1 + squash * SQUASH
        val high = if (state.slams) 1 + SQUASH else 1 - squash * SQUASH
        withTransform({ scale(scaleX = wide, scaleY = high, pivot = at) }) {
            with(cat) {
                draw(
                    at = at,
                    pose = pose,
                    frame = frame,
                    carries = if (carries()) run.level.loot else null,
                    swing = swing,
                )
            }
        }
        drawPower(at = at, seconds = seconds)
    }

    private fun carries(): Boolean = when (run.phase) {
        RunPhaseDomain.READY, RunPhaseDomain.GRABBING -> false
        RunPhaseDomain.HOME -> run.phaseSeconds < PUTS_IT_DOWN
        else -> true
    }

    private fun DrawScope.drawShadows(camera: RunCamera) =
        shadows.forEachIndexed { index, shadow ->
            with(cat) {
                draw(
                    at = camera.spot(x = shadow.x, height = shadow.y),
                    pose = CatPose.POUNCE,
                    alpha = 0.12f + index * 0.07f,
                )
            }
        }

    private fun DrawScope.drawStreaks(at: Offset) {
        for (row in 1..4) {
            for (across in listOf(-11f, 0f, 10f)) {
                drawRect(
                    color = Streak,
                    topLeft = at + Offset(x = across, y = -26f - row * 13) * PIXEL,
                    size = Size(width = 2f, height = 9f) * PIXEL,
                    alpha = if (row < 3) 1f else 0.5f,
                )
            }
        }
    }

    private fun DrawScope.drawPower(at: Offset, seconds: Float) = with(pictures) {
        if (run.cat.bubble) draw(name = "around", at = at + Offset(x = 3f, y = -17f) * PIXEL)
        val shows = run.cat.powerLeft > BLINKS_WITHIN || (seconds * BLINKS).toInt() % 2 == 1
        if (!shows) return@with
        when (run.cat.power) {
            PowerDomain.SPRINGS -> for (across in listOf(-13f, 13f)) {
                draw(name = "coil", at = at + Offset(x = across, y = 3f) * PIXEL)
            }
            PowerDomain.MAGNET -> draw(
                name = PowerDomain.MAGNET.spriteName,
                at = at + Offset(x = -6f, y = -52f) * PIXEL,
            )
            PowerDomain.BUBBLE, null -> Unit
        }
    }
}
