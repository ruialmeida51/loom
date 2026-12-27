package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain

private const val BLINKS = 5f
private const val LIT_WITHIN = 1.1f
private const val WARNS_BEFORE = 0.6f
private const val WARN_SCALE = PIXEL * 2
private const val WARN_IN = 24f
private const val WASHING_UP = 90 * PIXEL
private const val PIGEON_LOOKS = 0.7f

/**
 * What is in the way. All that hurts has the same red line around it, which blinks when it is next,
 * and says so at the edge of the board before it comes into view.
 */
internal class ObstacleDrawing(private val pictures: RunPictures) {

    /**
     * @param speed how fast the cat gets there.
     * @param seconds how long the run has lasted.
     */
    fun DrawScope.draw(
        roof: RoofDomain,
        camera: RunCamera,
        area: Rect,
        speed: Float,
        seconds: Float,
    ) {
        for (obstacle in roof.obstacles) {
            if (obstacle.gone) continue
            val middle = obstacle.x + obstacle.kind.width / 2
            val at = Offset(
                x = camera.across(middle),
                y = camera.down(roof.heightAt(seconds)),
            )
            if (at.x < area.left - obstacle.kind.width) continue
            // A crate is still in the fishmonger's hands by then.
            if (obstacle.kind == ObstacleKindDomain.CRATE &&
                !ChaseDrawing.hasLanded(x = middle, cat = camera.x, speed = speed)
            ) {
                continue
            }
            val outside = at.x - area.right
            when {
                outside < obstacle.kind.width ->
                    drawObstacle(obstacle, at, isNext(middle - camera.x, speed), seconds)
                outside < speed * WARNS_BEFORE && obstacle.kind.hurts -> with(pictures) {
                    draw(
                        name = WARN,
                        at = Offset(x = area.right - WARN_IN, y = at.y - WARN_IN),
                        scale = WARN_SCALE,
                    )
                }
            }
        }
    }

    private fun isNext(ahead: Float, speed: Float) = ahead in 0f..speed * LIT_WITHIN

    private fun DrawScope.drawObstacle(
        obstacle: ObstacleDomain,
        at: Offset,
        isNext: Boolean,
        seconds: Float,
    ) = with(pictures) {
        val lit = if (isNext && (seconds * BLINKS).toInt() % 2 == 0) LIT else ""
        when (obstacle.kind) {
            ObstacleKindDomain.CACTUS -> draw(name = "cactus$lit", at = at)
            ObstacleKindDomain.CHIMNEY -> draw(name = "chimney$lit", at = at)
            ObstacleKindDomain.CRATE -> draw(name = "crate$lit", at = at)
            ObstacleKindDomain.WASHING -> {
                draw(name = "washing_posts", at = at)
                draw(name = "washing$lit", at = at - Offset(x = 0f, y = WASHING_UP))
            }
            ObstacleKindDomain.PIGEON -> {
                val looks = (seconds + obstacle.x) % (PIGEON_LOOKS * 2) < PIGEON_LOOKS
                draw(name = if (looks) "pigeon_0" else "pigeon_1", at = at)
            }
        }
    }

    private companion object {
        const val LIT = "_lit"
        const val WARN = "warn"
    }
}
