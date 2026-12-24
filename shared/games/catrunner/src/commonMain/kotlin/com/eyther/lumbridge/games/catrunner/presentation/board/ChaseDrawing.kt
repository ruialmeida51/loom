package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.domain.run.bridgeAt
import com.eyther.lumbridge.games.catrunner.domain.run.under
import com.eyther.lumbridge.games.catrunner.presentation.theme.DangerColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val BEHIND = 112f
private const val CLOSER = 16f
private const val CLOSEST = 72f
private const val AWAY = 420f
private const val COMES_IN = 2.2f
private const val STRIDE = 21f
private const val HOP = 74f

// Seconds before the cat gets there that a crate leaves the hand, and that it has landed.
private const val THROWN_AT = 1.75f
private const val LANDED_AT = 1f
private const val ARC = 170f
private const val BUBBLE_WIDTH = 150f
private const val BUBBLE_BELOW = 64f
private const val LOWEST_BUBBLE = 736f
private const val BUBBLE_FOR = 2.8f
private const val LETTERS = 13f

/** The fishmonger, who is right behind, and what comes flying from there. */
internal class ChaseDrawing(
    private val sprites: SpriteSheet,
    private val letters: BoardLetters,
) {
    // How far behind the cat, in the units of the run.
    private var behind = AWAY
    private var said = ""
    private var saidFor = BUBBLE_FOR
    private var lastLanded = 0f

    val isThere: Boolean get() = behind < AWAY - 1

    fun say(text: String) {
        said = text
        saidFor = 0f
    }

    /** Runs on. True when something thrown has just come down. */
    fun onFrame(run: RoofRun, seconds: Float): Boolean {
        saidFor += seconds
        val chase = run.chase
        val wanted = if (chase == null) {
            AWAY
        } else {
            (BEHIND - chase.mistakes * CLOSER).coerceAtLeast(CLOSEST)
        }
        behind += (wanted - behind) * (seconds * COMES_IN).coerceAtMost(1f)
        val landed = run.roofs.asSequence()
            .filter(RoofDomain::chased)
            .flatMap(RoofDomain::obstacles)
            .filter { it.kind == ObstacleKindDomain.THROWN }
            .lastOrNull { it.x > run.cat.x && secondsTo(it, run) <= LANDED_AT }
            ?: return false
        if (landed.x <= lastLanded) return false
        lastLanded = landed.x
        return true
    }

    /** Where to put a puff for what [onFrame] says has landed. */
    fun landedAt(camera: Camera, run: RoofRun): Offset {
        val roof = run.roofs.under(lastLanded)
        return camera.spot(x = lastLanded + 15, y = roof?.y ?: 0f)
    }

    fun DrawScope.draw(run: RoofRun, camera: Camera, area: Rect, seconds: Float) {
        for (roof in run.roofs) {
            if (!roof.chased) continue
            for (obstacle in roof.obstacles) drawThrown(obstacle, roof, run, camera)
        }
        if (!isThere) return
        val x = run.cat.x - behind
        val foot = Offset(x = camera.across(x), y = camera.down(ground(run, x)))
        if (foot.x < area.left - 80) return
        drawMonger(foot = foot, stride = x / STRIDE, zoom = camera.zoom, seconds = seconds)
        if (saidFor < BUBBLE_FOR) drawBubble(foot, area)
    }

    private fun secondsTo(obstacle: ObstacleDomain, run: RoofRun): Float =
        (obstacle.x - run.cat.x) / run.speed

    // Over a gap in one hop, with the apron flying.
    private fun ground(run: RoofRun, x: Float): Float {
        val roofs = run.roofs
        val roof = roofs.under(x)
        if (roof != null) return roof.heightAt(run.seconds)
        val height = roofs.bridgeAt(x = x, seconds = run.seconds) ?: 0f
        val from = roofs.lastOrNull { it.end < x } ?: return height
        val to = roofs.first { it.x > x }
        return height - sin((x - from.end) / (to.x - from.end) * PI.toFloat()) * HOP
    }

    private fun DrawScope.drawThrown(
        obstacle: ObstacleDomain,
        roof: RoofDomain,
        run: RoofRun,
        camera: Camera,
    ) {
        if (obstacle.kind != ObstacleKindDomain.THROWN) return
        val left = secondsTo(obstacle, run)
        if (left > THROWN_AT) return
        val spot = camera.spot(x = obstacle.x, y = roof.y)
        val zoom = camera.zoom
        if (left <= LANDED_AT || run.has(PowerDomain.DASH)) {
            drawSprite(
                sprite = sprites["thrown"],
                at = spot,
                scale = zoom,
                alpha = if (obstacle.gone) 0.35f else 1f,
            )
            return
        }
        val way = 1 - (left - LANDED_AT) / (THROWN_AT - LANDED_AT)
        // Where it is going to be, before it is there.
        drawOval(
            color = DangerColour,
            topLeft = spot - Offset(x = 4 * zoom, y = 5 * zoom),
            size = Size(width = 38 * zoom, height = 10 * zoom),
            alpha = 0.35f + way * 0.5f,
        )
        val hand = Offset(x = camera.across(run.cat.x - behind), y = spot.y - 70 * zoom)
        val at = Offset(
            x = hand.x + (spot.x - hand.x) * way,
            y = hand.y + (spot.y - hand.y) * way - sin(way * PI.toFloat()) * ARC * zoom,
        )
        drawSprite(sprite = sprites["thrown"], at = at, scale = zoom, turn = (1 - way) * -400)
    }

    private fun DrawScope.drawMonger(foot: Offset, stride: Float, zoom: Float, seconds: Float) {
        val bounce = abs(sin(stride)) * 5 * zoom
        for (turned in listOf(0f, PI.toFloat())) {
            val knee = sin(stride + turned)
            val hip = foot + Offset(x = 0f, y = -14 * zoom - bounce)
            val shoe = foot + Offset(
                x = knee * 20 * zoom,
                y = -(cos(stride + turned) * 8).coerceAtLeast(0f) * zoom,
            )
            drawLine(
                color = OutlineColour,
                start = hip,
                end = shoe,
                strokeWidth = 9 * zoom,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFFFFC94A),
                start = shoe,
                end = shoe + Offset(x = 8 * zoom, y = 0f),
                strokeWidth = 8 * zoom,
                cap = StrokeCap.Round,
            )
        }
        val body = foot - Offset(x = 0f, y = bounce)
        drawSprite(
            sprite = sprites["cleaver"],
            at = body + Offset(x = 14f, y = -34f) * zoom,
            scale = zoom,
            turn = 30 + sin(seconds * 9) * 24,
        )
        drawSprite(
            sprite = sprites["monger"],
            at = body,
            scale = zoom,
            turn = 6 + sin(stride) * 3,
        )
        drawCircle(
            color = Color(0xFFD99A78),
            radius = 5 * zoom,
            center = body + Offset(x = 15f, y = -35f) * zoom,
        )
    }

    // Below, because above is where the cat jumps.
    private fun DrawScope.drawBubble(foot: Offset, area: Rect) {
        val middle = Offset(
            x = (foot.x + 20).coerceAtLeast(area.left + BUBBLE_WIDTH / 2 + 14),
            y = (foot.y + BUBBLE_BELOW).coerceAtMost(LOWEST_BUBBLE),
        )
        val size = Size(width = BUBBLE_WIDTH + 16, height = 50f)
        val corner = middle - Offset(x = size.width / 2, y = size.height / 2)
        val alpha = ((BUBBLE_FOR - saidFor) * 4).coerceIn(0f, 1f)
        drawRoundRect(Color.White, corner, size, CornerRadius(16f), alpha = alpha)
        drawCircle(
            color = Color.White,
            radius = 6f,
            center = Offset(x = foot.x + 12, y = corner.y - 3),
            alpha = alpha,
        )
        with(letters) {
            write(
                text = said,
                at = middle,
                size = LETTERS,
                colour = OutlineColour,
                alpha = alpha,
                width = BUBBLE_WIDTH,
            )
        }
    }
}
