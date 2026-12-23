package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import kotlin.math.sin

private const val WIDTH = 358f
private const val HEIGHT = 336f
private const val CORNER = 24f
private const val GRASS_TOP = 312f
private const val DUST_PILES = 6

/** The house on the first page. Clean rooms shine, yours is busy, the rest sleep under dust. */
internal class HouseDrawing(
    private val progress: NestProgressDomain,
    private val sprites: SpriteSheet,
) {
    private val outline = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(offset = Offset.Zero, size = Size(width = WIDTH, height = HEIGHT)),
                cornerRadius = CornerRadius(CORNER),
            ),
        )
    }

    fun DrawScope.draw(seconds: Float) = clipPath(outline) {
        drawRect(color = Color(0xFFCFE4EE), size = Size(width = WIDTH, height = HEIGHT))
        drawPart("house_sky")
        drawRect(
            color = Color(0xFF9CC97A),
            topLeft = Offset(x = 0f, y = GRASS_TOP),
            size = Size(width = WIDTH, height = HEIGHT - GRASS_TOP),
        )
        for (room in RoomDomain.entries.reversed()) {
            drawPart(name = room.name.lowercase() + if (isDusty(room)) "_dusty" else "_clean")
        }
        for (room in RoomDomain.entries) drawInside(room = room, seconds = seconds)
        drawDuke(seconds)
    }

    private fun isDusty(room: RoomDomain): Boolean = !progress.finished && room > progress.room

    private fun DrawScope.drawPart(name: String) =
        drawSprite(sprite = sprites[name], at = Offset.Zero)

    private fun DrawScope.drawInside(room: RoomDomain, seconds: Float) {
        val place = RoomPlace.of(room)
        for (fix in progress.fixes) {
            if (fix.room == room) drawFix(fix = fix, place = place)
        }
        drawPrize(
            sprites = sprites,
            room = room,
            at = Offset(x = place.prize, y = place.floor - 12),
            scale = 0.62f,
        )
        when {
            isDusty(room) -> drawDust(place)
            !progress.finished && room == progress.room ->
                drawBusy(room = room, place = place, seconds = seconds)
            room != RoomDomain.ATTIC -> drawShine(place = place, seconds = seconds)
        }
    }

    private fun DrawScope.drawFix(fix: HouseFixDomain, place: RoomPlace) {
        val attic = fix.room == RoomDomain.ATTIC
        val above = when (fix) {
            HouseFixDomain.FLOOR -> 8
            HouseFixDomain.WINDOW, HouseFixDomain.PHOTOS -> 46
            HouseFixDomain.JAR, HouseFixDomain.RADIATOR, HouseFixDomain.CUSHION -> 16
        }
        drawSprite(
            sprite = sprites[fix.sprite],
            at = Offset(x = if (attic) 179f else 278f, y = place.floor - above),
            scale = if (attic) 0.8f else 1f,
        )
    }

    private fun DrawScope.drawShine(place: RoomPlace, seconds: Float) {
        for ((index, spot) in listOf(34f to 48f, 96f to 58f).withIndex()) {
            val middle = Offset(x = place.left + spot.first, y = place.floor - spot.second)
            val size = 5 + 2 * sin(seconds * 2 + index * 2)
            for (arm in listOf(Offset(x = size, y = 0f), Offset(x = 0f, y = size))) {
                drawLine(
                    color = Color(0xFFFFF8D8),
                    start = middle - arm,
                    end = middle + arm,
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }

    private fun DrawScope.drawBusy(room: RoomDomain, place: RoomPlace, seconds: Float) {
        val attic = room == RoomDomain.ATTIC
        progress.team.forEachIndexed { index, hero ->
            drawHero(
                sprites = sprites,
                hero = hero,
                at = Offset(
                    x = place.left + 6 + index * if (attic) 25 else 32,
                    y = place.floor - 14,
                ),
                scale = if (attic) 0.7f else 0.88f,
                gear = progress.hero(hero).gear,
                kick = sin(seconds * 3 + index * 1.7f).coerceAtLeast(0f) * 0.4f,
            )
        }
        drawSprite(
            sprite = sprites["bunny"],
            at = Offset(
                x = place.left + (if (attic) 112 else 140) + 5 * sin(seconds),
                y = place.floor - 10,
            ),
        )
        if (room == RoomDomain.LIVING_ROOM) {
            drawSprite(
                sprite = sprites["sock"],
                at = Offset(x = 196 + 4 * sin(seconds + 2), y = place.floor - 50),
            )
        }
    }

    private fun DrawScope.drawDust(place: RoomPlace) = repeat(DUST_PILES) { index ->
        val apart = (place.right - place.left) / (DUST_PILES - 1)
        drawSprite(
            sprite = sprites["dust"],
            at = Offset(x = place.left + index * apart, y = place.floor + 1),
        )
    }

    // He is out in the attic himself while you fight him there.
    private fun DrawScope.drawDuke(seconds: Float) = when {
        progress.finished -> drawSprite(
            sprite = sprites["duke_asleep"],
            at = Offset(x = 140f, y = 92f),
            scale = 0.72f,
        )
        progress.room == RoomDomain.ATTIC -> Unit
        else -> drawSprite(
            sprite = sprites["duke"],
            at = Offset(x = 172f, y = 78 + sin(seconds * 1.3f) * 1.5f),
            scale = 0.95f,
        )
    }

    private enum class RoomPlace(
        val floor: Float,
        val left: Float,
        val right: Float,
        val prize: Float,
    ) {
        KITCHEN(floor = 298f, left = 66f, right = 292f, prize = 236f),
        LIVING_ROOM(floor = 204f, left = 66f, right = 292f, prize = 236f),
        ATTIC(floor = 112f, left = 112f, right = 236f, prize = 220f),
        ;

        companion object {
            fun of(room: RoomDomain): RoomPlace = when (room) {
                RoomDomain.KITCHEN -> KITCHEN
                RoomDomain.LIVING_ROOM -> LIVING_ROOM
                RoomDomain.ATTIC -> ATTIC
            }
        }
    }
}
