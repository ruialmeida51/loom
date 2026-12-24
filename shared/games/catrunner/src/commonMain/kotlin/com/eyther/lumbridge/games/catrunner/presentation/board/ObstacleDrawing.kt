package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.sin

private const val SMOKE = 3
private const val HIT_ALPHA = 0.35f
private const val PEG_APART = 28f
private val Washing = listOf("washing_shirt", "washing_sheet", "washing_drawers")

/** What stands on the roofs, and what hangs over them. */
internal class ObstacleDrawing(private val sprites: SpriteSheet) {

    fun DrawScope.draw(
        obstacle: ObstacleDomain,
        roof: RoofDomain,
        camera: Camera,
        seconds: Float,
    ) {
        val at = camera.spot(x = obstacle.x, y = roof.y)
        when (obstacle.kind) {
            ObstacleKindDomain.PIGEON -> drawPigeon(obstacle, at, camera.zoom, seconds)
            ObstacleKindDomain.WASHING -> drawWashing(obstacle, roof, at, camera.zoom, seconds)
            // The fishmonger brings these.
            ObstacleKindDomain.THROWN -> Unit
            ObstacleKindDomain.BLOCK, ObstacleKindDomain.POLE, ObstacleKindDomain.LOW ->
                drawStanding(obstacle, roof, at, camera.zoom, seconds)
        }
    }

    private fun DrawScope.drawPigeon(
        pigeon: ObstacleDomain,
        at: Offset,
        zoom: Float,
        seconds: Float,
    ) {
        if (pigeon.gone) return
        val nod = sin(seconds * 5 + pigeon.x) * 1.5f
        drawSprite(sprite = sprites["pigeon_body"], at = at, scale = zoom)
        drawSprite(
            sprite = sprites["pigeon_head"],
            at = at + Offset(x = 0f, y = nod * zoom),
            scale = zoom,
        )
    }

    private fun DrawScope.drawWashing(
        washing: ObstacleDomain,
        roof: RoofDomain,
        at: Offset,
        zoom: Float,
        seconds: Float,
    ) {
        val kind = washing.kind
        val rope = at.y - kind.height * zoom
        val left = at.x - 8 * zoom
        val right = at.x + (kind.width + 8) * zoom
        for (x in listOf(left, right)) {
            drawLine(
                color = Color(0xFFC98A4B),
                start = Offset(x = x, y = at.y),
                end = Offset(x = x, y = rope - 6 * zoom),
                strokeWidth = 4 * zoom,
            )
        }
        drawLine(
            color = Color.White,
            start = Offset(x = left, y = rope),
            end = Offset(x = right, y = rope),
            strokeWidth = 2 * zoom,
        )
        Washing.forEachIndexed { index, name ->
            drawSprite(
                sprite = sprites[if (isHaunted(roof)) "washing_ghost" else name],
                at = Offset(x = at.x + (PEG_APART * index + PEG_APART / 2) * zoom, y = rope),
                scale = zoom,
                turn = sin(seconds * 2.4f + index + washing.x) * 7,
                alpha = if (washing.gone) HIT_ALPHA else 1f,
            )
        }
    }

    private fun isHaunted(roof: RoofDomain): Boolean = roof.district == DistrictDomain.HAUNTED

    private fun DrawScope.drawStanding(
        obstacle: ObstacleDomain,
        roof: RoofDomain,
        at: Offset,
        zoom: Float,
        seconds: Float,
    ) {
        drawSprite(
            sprite = sprites[obstacle.kind.spriteIn(roof.district)],
            at = at,
            scale = zoom,
            alpha = if (obstacle.gone) HIT_ALPHA else 1f,
        )
        val smokes = roof.district == DistrictDomain.OLD_TOWN &&
            obstacle.kind == ObstacleKindDomain.BLOCK && !obstacle.gone
        if (smokes) drawSmoke(at = at, zoom = zoom, seconds = seconds)
    }

    private fun DrawScope.drawSmoke(at: Offset, zoom: Float, seconds: Float) =
        repeat(SMOKE) { index ->
            val way = (seconds * 0.5f + index / SMOKE.toFloat()) % 1
            drawCircle(
                color = Color.White,
                radius = (6 + way * 9) * zoom,
                center = at + Offset(x = 14 + way * 20, y = -48 - way * 46) * zoom,
                alpha = (1 - way) * 0.35f,
            )
        }
}
