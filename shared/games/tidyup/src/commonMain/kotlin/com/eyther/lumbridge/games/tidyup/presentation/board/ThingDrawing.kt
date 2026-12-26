package com.eyther.lumbridge.games.tidyup.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain
import com.eyther.lumbridge.games.tidyup.domain.model.ThingDomain
import com.eyther.lumbridge.games.tidyup.presentation.theme.InkColour
import com.eyther.lumbridge.games.tidyup.presentation.theme.OldPaint
import com.eyther.lumbridge.games.tidyup.presentation.theme.Rainbow
import com.eyther.lumbridge.games.tidyup.presentation.theme.ToyPaint
import kotlin.math.sin

private const val DRAWN_HEIGHT = 62f
private const val CORNER = 3f
private const val LINE = 1.8f
private const val BOOK_LOOKS = 3
private const val FILLINGS = 3
private const val FRAMES = 3
private const val ART = 4
private const val BURNS_FROM = 0.3f

private val Paper = Color(0xBFFFF0C8)
private val Fillings = listOf(
    Color(0xFF7BC95F),
    Color(0xFF4FB0D9),
    Color(0xFFD9558B),
    Color(0xFF9A6BD1),
    Color(0xFFE8A62C),
)
private val Wax = listOf(Color(0xFFF3E7CF), Color(0xFFC8402F), Color(0xFF6A56A8))
private val Hulls = listOf(Color(0xFFF7F1E4), Color(0xFFBFE3E0), Color(0xFFFFE1A8))
private val Inside = Offset(x = -40f, y = 0f)

/** Draws things with their feet at a point. What changes along a shelf is drawn to measure. */
internal class ThingDrawing(private val sprites: SpriteSheet) {

    /** Eyes that look about, bubbles and flames, which move for as long as they are seen. */
    fun isAlive(thing: StoodThingDomain, lit: Float): Boolean = when (thing.kind) {
        ThingDomain.BOTTLE, ThingDomain.POTION -> hasEye(thing) || hasBubbles(thing)
        ThingDomain.CANDLE -> lit > BURNS_FROM
        else -> false
    }

    /**
     * @param lit from 0 to 1, once the shelf is tidy.
     * @param tilt as it is seen now, on its way to hanging straight.
     */
    fun DrawScope.draw(
        thing: StoodThingDomain,
        at: Offset,
        seconds: Float,
        lit: Float,
        tilt: Float = thing.tilt,
    ) = translate(left = at.x, top = at.y) {
        when (thing.kind) {
            ThingDomain.BOOK -> drawBook(thing = thing, colour = Rainbow[thing.rank])
            ThingDomain.TALL_BOOK -> drawBook(thing = thing, colour = OldPaint[thing.shade])
            ThingDomain.CARTRIDGE ->
                drawPainted("cartridge", Rainbow[thing.rank], "cartridge_${thing.look % 3}")
            ThingDomain.CRAYON -> drawPainted("crayon", Rainbow[thing.rank], "crayon_paper")
            ThingDomain.ROCKET -> drawRocket(thing)
            ThingDomain.BOTTLE -> drawBottle(thing = thing, seconds = seconds)
            ThingDomain.POTION -> drawPotion(thing = thing, seconds = seconds)
            ThingDomain.CAT ->
                drawSized(thing, "cat_${thing.home}" + if (thing.rank == 0) "_tiny" else "")
            ThingDomain.GHOST -> drawSized(thing, "ghost_${thing.of % 2}")
            ThingDomain.ROBOT -> drawSized(thing, "robot_${thing.of % 2}")
            ThingDomain.BEAR -> drawSized(thing, "bear_${thing.of % 2}")
            ThingDomain.MUG, ThingDomain.DUCK, ThingDomain.DINOSAUR -> drawFacing(thing)
            ThingDomain.PICTURE -> drawHung(thing = thing, art = "picture", tilt = tilt)
            ThingDomain.POSTER -> drawHung(thing = thing, art = "poster", tilt = tilt)
            ThingDomain.CANDLE -> drawCandle(thing = thing, seconds = seconds, lit = lit)
        }
    }

    private fun DrawScope.drawPart(name: String) =
        drawSprite(sprite = sprites[name], at = Offset.Zero)

    private fun DrawScope.drawPainted(body: String, colour: Color, details: String) {
        drawSprite(sprite = sprites[body], at = Offset.Zero, tint = colour)
        drawPart(details)
    }

    private fun DrawScope.drawBox(
        left: Float,
        top: Float,
        size: Size,
        colour: Color,
        corner: Float = CORNER,
    ) {
        val at = Offset(x = left, y = top)
        drawRoundRect(
            color = colour,
            topLeft = at,
            size = size,
            cornerRadius = CornerRadius(corner),
        )
        drawRoundRect(
            color = InkColour,
            topLeft = at,
            size = size,
            cornerRadius = CornerRadius(corner),
            style = Stroke(width = LINE),
        )
    }

    private fun DrawScope.drawBand(left: Float, top: Float, width: Float, height: Float) =
        drawRect(
            color = Paper,
            topLeft = Offset(x = left, y = top),
            size = Size(width = width, height = height),
        )

    private fun DrawScope.drawBook(thing: StoodThingDomain, colour: Color) {
        val width = thing.width
        val top = -thing.height
        val left = -width / 2
        drawBox(left, top, Size(width = width, height = thing.height), colour)
        when (thing.look % BOOK_LOOKS) {
            0 -> for (down in listOf(top + 9, top + 15, -12f)) {
                drawBand(left = left + 3, top = down, width = width - 6, height = 3f)
            }
            1 -> drawLabel(left = left, top = top, width = width, height = thing.height)
            else -> {
                drawCircle(Paper, radius = 5f, center = Offset(x = 0f, y = top * 0.55f))
                for (down in listOf(top + 6, -9f)) {
                    drawBand(left = left + 2, top = down, width = width - 4, height = 2.5f)
                }
            }
        }
        drawRect(
            color = Color.White,
            topLeft = Offset(x = left + 2, y = top + 3),
            size = Size(width = 3f, height = thing.height - 6),
            alpha = 0.18f,
        )
    }

    private fun DrawScope.drawLabel(left: Float, top: Float, width: Float, height: Float) {
        drawBand(left = left + 4, top = top + 12, width = width - 8, height = height * 0.34f)
        repeat(3) { row ->
            drawRect(
                color = Color(0x801E1E1E),
                topLeft = Offset(x = left + 7, y = top + 17 + row * 5),
                size = Size(width = width - 14, height = 2f),
            )
        }
    }

    private fun DrawScope.drawRocket(thing: StoodThingDomain) {
        val top = -thing.height + 26
        drawPart("rocket_fins")
        drawBox(
            left = -11f,
            top = top,
            size = Size(width = 22f, height = -top - 5),
            colour = Hulls[thing.shade % Hulls.size],
        )
        drawSprite(sprite = sprites["rocket_nose"], at = Offset(x = 0f, y = top))
    }

    private fun level(thing: StoodThingDomain): Float = 5 + thing.way * 43

    // An eye needs something to swim in.
    private fun hasEye(thing: StoodThingDomain): Boolean {
        val meant = if (thing.kind == ThingDomain.BOTTLE) {
            thing.look < 3
        } else {
            thing.look % FILLINGS == 1
        }
        return meant && level(thing) > 20
    }

    private fun hasBubbles(thing: StoodThingDomain): Boolean =
        if (thing.kind == ThingDomain.BOTTLE) thing.look > 4 else thing.look % FILLINGS == 2

    private fun DrawScope.drawBottle(thing: StoodThingDomain, seconds: Float) {
        val level = level(thing)
        drawFilled(glass = "bottle", level = level, colour = Fillings[thing.home])
        if (hasEye(thing)) {
            drawEye(at = Offset(x = 3f, y = -16f), seconds = seconds + thing.id)
        }
        if (hasBubbles(thing)) drawBubbles(thing = thing, level = level, seconds = seconds)
        drawPart("bottle_top")
    }

    private fun DrawScope.drawPotion(thing: StoodThingDomain, seconds: Float) {
        val level = level(thing)
        drawFilled(glass = "potion", level = level, colour = Fillings[thing.home + 1])
        if (thing.look % FILLINGS == 0) drawPart("potion_skull")
        if (hasEye(thing)) {
            drawEye(at = Offset(x = 4f, y = -14f), seconds = seconds + thing.id)
        }
        if (hasBubbles(thing)) drawBubbles(thing = thing, level = level, seconds = seconds)
        drawPart("potion_top")
    }

    // The liquid is cut to the glass, so it can stand at any height.
    private fun DrawScope.drawFilled(glass: String, level: Float, colour: Color) {
        val shape = sprites[glass].parts.first().path
        clipPath(shape) {
            drawRect(
                color = colour,
                topLeft = Inside.copy(y = -level),
                size = Size(width = 80f, height = level),
            )
            drawRect(
                color = Color.White,
                topLeft = Inside.copy(y = -level),
                size = Size(width = 80f, height = 3f),
                alpha = 0.4f,
            )
        }
        drawPart(glass)
    }

    private fun DrawScope.drawEye(at: Offset, seconds: Float) {
        drawSprite(sprite = sprites["eye"], at = at)
        drawSprite(
            sprite = sprites["pupil"],
            at = at + Offset(x = sin(seconds * 0.7f) * 2.4f, y = 0f),
        )
    }

    private fun DrawScope.drawBubbles(thing: StoodThingDomain, level: Float, seconds: Float) {
        val rise = (level * 0.7f).coerceAtLeast(8f)
        repeat(3) { index ->
            val up = (seconds * 9 + index * 13 + thing.id * 7) % rise
            drawCircle(
                color = Color.White,
                radius = 2f,
                center = Offset(x = index * 8f - 8, y = -4 - up),
                alpha = 0.7f,
            )
        }
    }

    private fun DrawScope.drawSized(thing: StoodThingDomain, name: String) = drawSprite(
        sprite = sprites[name],
        at = Offset.Zero,
        scale = thing.height / DRAWN_HEIGHT,
    )

    private fun DrawScope.drawFacing(thing: StoodThingDomain) = scale(
        scaleX = if (thing.flipped) -1f else 1f,
        scaleY = 1f,
        pivot = Offset.Zero,
    ) {
        when (thing.kind) {
            ThingDomain.DUCK ->
                drawPainted("duck", ToyPaint[thing.shade % ToyPaint.size], "duck_face")
            ThingDomain.DINOSAUR ->
                drawPainted("dinosaur", ToyPaint[thing.look % ToyPaint.size], "dinosaur_face")
            else -> {
                val front = if (thing.look % 2 == 0) "mug_bands" else "mug_face"
                drawPainted("mug", OldPaint[thing.shade], "mug_handle")
                drawPart(front)
            }
        }
    }

    private fun DrawScope.drawHung(thing: StoodThingDomain, art: String, tilt: Float) =
        withTransform(
            transformBlock = {
                translate(left = 0f, top = -thing.height - 4)
                rotate(degrees = tilt, pivot = Offset.Zero)
            },
        ) {
            drawPart("frame_${thing.shade % FRAMES}")
            drawPart("${art}_${thing.look % ART}")
        }

    private fun DrawScope.drawCandle(thing: StoodThingDomain, seconds: Float, lit: Float) {
        val top = -thing.height + 10
        drawPart("candle_dish")
        drawBox(
            left = -8f,
            top = top,
            size = Size(width = 16f, height = -top - 4),
            colour = Wax[thing.of % Wax.size],
        )
        drawLine(
            color = InkColour,
            start = Offset(x = 0f, y = top),
            end = Offset(x = 0f, y = top - 6),
            strokeWidth = LINE,
        )
        if (lit > BURNS_FROM) {
            drawSprite(
                sprite = sprites["flame"],
                at = Offset(x = 0f, y = top - 10),
                scale = 1 + sin(seconds * 9 + thing.id * 2) * 0.1f,
            )
        }
    }
}
