package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.upstairs.domain.fight.FightFoe
import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeMoveDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.plan
import com.eyther.lumbridge.games.upstairs.presentation.text.name
import com.eyther.lumbridge.games.upstairs.presentation.text.text
import kotlin.math.sin

private const val FEET = 388f
private const val WIDE_BAR = 124f
private const val NARROW_BAR = 100f
private const val CROWD = 3

/** The foes with their life, their marks and what they are about to do. */
internal class FoeDrawing(
    private val sprites: SpriteSheet,
    private val words: FightWords,
    private val letters: BoardLetters,
) {
    /** @param crowded three of them have to stand closer together. */
    fun DrawScope.draw(foe: FightFoe, motion: FoeMotion, crowded: Boolean, seconds: Float) {
        val size = foe.boardSize(crowded) * motion.size
        val alpha = if (foe.standing) 1f else motion.fade
        val squash = 1 + sin(seconds * 2.4f + motion.x) * 0.025f + if (motion.struck) 0.12f else 0f
        drawShadow(foe = foe, x = motion.x + 26, size = size * SHADOW_SIZE, alpha = alpha * 0.45f)
        drawOval(
            color = Color.Black.copy(alpha = 0.4f * alpha),
            topLeft = Offset(x = motion.x - 50 * size, y = 370 - 9 * size),
            size = Size(width = 100 * size, height = 18 * size),
        )
        drawBody(
            foe = foe,
            feet = Offset(x = motion.x, y = FEET + motion.reach * 42),
            size = size,
            squash = squash,
            seconds = seconds,
            alpha = alpha,
            tint = if (motion.struck) Color.White else null,
        )
        if (foe.standing) drawLife(foe = foe, x = motion.x, crowded = crowded)
    }

    fun DrawScope.drawPlan(foe: FightFoe, plan: FoeMoveDomain, x: Float, crowded: Boolean) {
        val y = when {
            foe.foe.size == FoeSizeDomain.BOSS -> 190f
            foe.foe.size == FoeSizeDomain.BIG -> 212f
            crowded -> 256f
            else -> 234f
        }
        val word = plan.word
        with(letters) {
            when {
                word != null -> write(
                    text = words.plan(word),
                    at = Offset(x = x, y = y),
                    size = 18f,
                    colour = word.colour,
                    outline = Ink,
                )
                plan is FoeMoveDomain.Hit -> {
                    val text = if (plan.times > 1) {
                        "${plan.damage} × ${plan.times}"
                    } else {
                        plan.damage.toString()
                    }
                    write(
                        text = text,
                        at = Offset(x = x + 10, y = y),
                        size = 24f,
                        colour = HurtRed,
                        outline = Ink,
                    )
                    drawSprite(
                        sprite = sprites["sword"],
                        at = Offset(x = x - 6 - text.length * 6, y = y + 2),
                        scale = 0.85f,
                        turn = 34f,
                    )
                }
            }
        }
    }

    // One layer in one colour, or every line of the drawing would show.
    private fun DrawScope.drawShadow(foe: FightFoe, x: Float, size: Float, alpha: Float) {
        val canvas = drawContext.canvas
        val reach = SHADOW_REACH * size
        canvas.saveLayer(
            bounds = Rect(
                left = x - reach,
                top = SKIRTING - reach * 2,
                right = x + reach,
                bottom = SKIRTING,
            ),
            paint = Paint().apply {
                this.alpha = alpha
                colorFilter = ColorFilter.tint(Shade)
            },
        )
        drawBody(
            foe = foe,
            feet = Offset(x = x, y = SKIRTING),
            size = size,
            squash = 1f,
            seconds = 0f,
            alpha = 1f,
            tint = null,
        )
        canvas.restore()
    }

    private fun DrawScope.drawBody(
        foe: FightFoe,
        feet: Offset,
        size: Float,
        squash: Float,
        seconds: Float,
        alpha: Float,
        tint: Color?,
    ) = withTransform(
        transformBlock = {
            translate(left = feet.x, top = feet.y)
            scale(scaleX = size * squash, scaleY = size * (2 - squash), pivot = Offset.Zero)
        },
    ) {
        val body = foe.foe.body
        val sprite = { name: String ->
            drawSprite(
                sprite = sprites[name],
                at = Offset(x = 0f, y = body.y),
                scale = body.scale,
                alpha = alpha,
                tint = tint,
            )
        }
        sprite(body.sprite)
        if (foe.foe == FoeDomain.OLD_LIGHTS) sprite("bulbs_${(seconds * 2).toInt() % 4}")
    }

    private fun DrawScope.drawLife(foe: FightFoe, x: Float, crowded: Boolean) {
        val width = if (crowded) NARROW_BAR else WIDE_BAR
        drawMeter(
            topLeft = Offset(x = x - width / 2, y = 386f),
            width = width,
            part = foe.life.toFloat() / foe.mostLife,
            colour = if (foe.block > 0) Color(0xFF7FB8E0) else Color(0xFFE8674A),
        )
        val marks = listOf(
            Mark(word = FightWord.BURN, number = foe.burn, colour = BurnOrange),
            Mark(word = FightWord.WEAK, number = foe.weak, colour = SpellLilac),
            Mark(word = FightWord.EXPOSED, number = foe.exposed, colour = Gold),
            Mark(word = FightWord.ANGRY, number = foe.anger, colour = HurtRed),
        ).filter { it.number > 0 }
        with(letters) {
            write(
                text = if (foe.block > 0) "${foe.life}  +${foe.block}" else foe.life.toString(),
                at = Offset(x = x, y = 410f),
                size = 14f,
                colour = Paper,
                outline = Ink,
            )
            marks.forEachIndexed { index, mark ->
                write(
                    text = words.with(word = mark.word, number = mark.number),
                    at = Offset(x = x, y = 427f + index * 16),
                    size = 13f,
                    colour = mark.colour,
                    outline = Ink,
                )
            }
        }
    }

    private companion object {
        const val SHADOW_SIZE = 1.7f
        const val SHADOW_REACH = 80f
        val Shade = Color(0xFF04080C)
    }
}

/**
 * How a foe's drawing stands on the floor at full size.
 *
 * @param y how far its middle is above its feet.
 */
private data class FoeBody(val sprite: String, val y: Float, val scale: Float)

private val FoeDomain.body: FoeBody
    get() = when (this) {
        FoeDomain.UNDER_BED_THING -> FoeBody(sprite = "bunny", y = -58f, scale = 2.7f)
        FoeDomain.TOOTHED_SOCK -> FoeBody(sprite = "sock", y = -58f, scale = 2.7f)
        FoeDomain.SUSPICIOUS_PLUSH -> FoeBody(sprite = "plush", y = -58f, scale = 1.7f)
        FoeDomain.POLITE_GHOST -> FoeBody(sprite = "ghost", y = -68f, scale = 1.7f)
        FoeDomain.HAUNTED_CABINET -> FoeBody(sprite = "cabinet", y = -68f, scale = 1.75f)
        FoeDomain.OLD_LIGHTS -> FoeBody(sprite = "lights", y = -70f, scale = 1.6f)
        FoeDomain.BIG_BUN -> FoeBody(sprite = "big_bun", y = -66f, scale = 1.8f)
        FoeDomain.LEFT_SOCK -> FoeBody(sprite = "left_sock", y = -66f, scale = 1.8f)
        FoeDomain.DUKE_DUSTIN -> FoeBody(sprite = "duke", y = -66f, scale = 1.8f)
    }

private fun FightFoe.boardSize(crowded: Boolean): Float = when {
    foe.size == FoeSizeDomain.BOSS -> 1.12f
    foe.size == FoeSizeDomain.BIG -> 1f
    crowded -> 0.7f
    else -> 0.84f
}
