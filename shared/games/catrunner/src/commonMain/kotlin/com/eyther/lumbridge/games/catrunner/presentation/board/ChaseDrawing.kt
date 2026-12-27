package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.domain.run.bridgeAt
import com.eyther.lumbridge.games.catrunner.domain.run.under
import kotlin.math.PI
import kotlin.math.sin

private const val RUNS_AT = 14f
private const val WAITS_AT = -110f
private const val CATCHES_UP = 260f
private const val FALLS_BACK = 190f
private const val POINTS_PER_FRAME = 15f
private const val FRAMES = 8
private const val HOPS = 46f
private const val HAND_UP = 88f
private const val THROWN_HIGH = 120f
private const val TURNS = 500f
private const val CRATE_MIDDLE = 18f

/**
 * Fátima, who runs behind the cat with her cleaver for as long as a chase lasts, and what she
 * throws. It comes down well before the cat gets there, with a mark where that is going to be.
 */
internal class ChaseDrawing(private val pictures: RunPictures) {
    private var at = WAITS_AT
    private val landed = mutableSetOf<Float>()

    /** @return where something she threw has just come down, or null. */
    fun onFrame(run: RoofRun, seconds: Float): Offset? {
        at = if (run.chase != null) {
            (at + CATCHES_UP * seconds).coerceAtMost(RUNS_AT)
        } else {
            (at - FALLS_BACK * seconds).coerceAtLeast(WAITS_AT)
        }
        for (roof in run.roofs) {
            for (crate in roof.obstacles) {
                if (!crate.isCrate) continue
                val x = crate.x + crate.kind.width / 2
                val isDown = hasLanded(x = x, cat = run.cat.x, speed = run.speed)
                if (isDown && x > run.cat.x && landed.add(x)) return Offset(x = x, y = roof.y)
            }
        }
        return null
    }

    fun DrawScope.draw(run: RoofRun, camera: RunCamera, area: Rect) {
        val hand = camera.x - RunCamera.CAT_AT + at
        val floor = floorAt(run = run, x = hand)
        val inAir = run.roofs.filter { it.chased }.flatMap { roof ->
            roof.obstacles.filter { it.isCrate && isThrown(it, camera.x, run.speed) }
                .map { roof to it }
        }
        for ((roof, crate) in inAir) {
            drawThrown(crate, roof, Offset(x = hand, y = floor - HAND_UP), camera, area, run)
        }
        if (at <= WAITS_AT) return
        val frame = (hand / POINTS_PER_FRAME).toInt().mod(FRAMES)
        val throws = inAir.any { (_, crate) -> flown(crate, camera.x, run.speed) < 0.4f }
        with(pictures) {
            draw(
                name = if (throws) "fatima_throws_$frame" else "fatima_$frame",
                at = Offset(x = at, y = camera.down(floor)),
            )
        }
    }

    // She never falls. She has done this before.
    private fun floorAt(run: RoofRun, x: Float): Float {
        val roof = run.roofs.under(x)
        if (roof != null) return roof.heightAt(run.seconds)
        val bridge = run.roofs.bridgeAt(x = x, seconds = run.seconds) ?: return 0f
        val from = run.roofs.lastOrNull { it.end < x }?.end ?: return bridge
        val to = run.roofs.firstOrNull { it.x > x }?.x ?: return bridge
        return bridge - sin((x - from) / (to - from) * PI.toFloat()) * HOPS
    }

    private fun DrawScope.drawThrown(
        crate: ObstacleDomain,
        roof: RoofDomain,
        hand: Offset,
        camera: RunCamera,
        area: Rect,
        run: RoofRun,
    ) = with(pictures) {
        val part = flown(crate = crate, cat = camera.x, speed = run.speed)
        val x = crate.x + crate.kind.width / 2
        val lands = Offset(
            x = camera.across(x).coerceAtMost(area.right - 24),
            y = camera.down(roof.y) - 24,
        )
        draw(name = "warn", at = lands, scale = PIXEL * 2)
        val across = hand.x + (x - hand.x) * part
        val down = hand.y + (roof.y - hand.y) * part - sin(part * PI.toFloat()) * THROWN_HIGH
        draw(
            name = "crate",
            at = camera.spot(x = across, y = down - CRATE_MIDDLE * (1 - part)),
            turn = (1 - part) * -TURNS,
        )
    }

    private val ObstacleDomain.isCrate: Boolean
        get() = kind == ObstacleKindDomain.CRATE && !gone

    companion object {
        private const val LANDS_BEFORE = 0.85f
        private const val FLIES_FOR = 0.55f

        /** Whether what is thrown to [x] is there yet, when the [cat] is still on its way. */
        fun hasLanded(x: Float, cat: Float, speed: Float): Boolean =
            x - cat < speed * LANDS_BEFORE

        // From 0 in her hand to 1 on the roof.
        private fun flown(crate: ObstacleDomain, cat: Float, speed: Float): Float {
            val away = (crate.x + crate.kind.width / 2 - cat) / speed - LANDS_BEFORE
            return 1 - away / FLIES_FOR
        }

        private fun isThrown(crate: ObstacleDomain, cat: Float, speed: Float): Boolean =
            flown(crate = crate, cat = cat, speed = speed) in 0f..1f
    }
}
