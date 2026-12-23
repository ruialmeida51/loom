package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import kotlin.math.sin

/** The hero's corner of the board: life, block, steam and the multiplier. */
internal class HeroCorner(
    private val hero: HeroDomain,
    private val mostLife: Int,
    private val sprites: SpriteSheet,
    private val words: FightWords,
    private val letters: BoardLetters,
) {
    /** @param acting the hero leans in while a card is being carried out. */
    fun DrawScope.drawHero(fight: StairsFight, acting: Boolean, seconds: Float) {
        drawSprite(
            sprite = sprites[hero.picture.sprite],
            at = Offset(x = 62f, y = 538f + sin(seconds * 2.2f) * 1.5f),
            scale = 1.5f,
            turn = if (acting) -5f else 0f,
        )
        drawMeter(
            topLeft = Offset(x = 12f, y = 582f),
            width = 100f,
            part = fight.life.toFloat() / mostLife,
            colour = if (fight.block > 0) Color(0xFF7FB8E0) else Color(0xFF7FC98B),
        )
        val marks = listOf(
            Mark(word = FightWord.BLOCK, number = fight.block, colour = ShieldBlue),
            Mark(word = FightWord.THORNS, number = fight.thorns, colour = GrowGreen),
            Mark(word = FightWord.HARDER, number = fight.strength, colour = GrowGreen),
            Mark(word = FightWord.WEAK, number = fight.weak, colour = SpellLilac),
            Mark(word = FightWord.EXPOSED, number = fight.exposed, colour = Gold),
            Mark(word = FightWord.TWICE, number = fight.repeats, colour = Gold),
        ).filter { it.number > 0 }
        with(letters) {
            write(
                text = "${fight.life} / $mostLife",
                at = Offset(x = 62f, y = 607f),
                size = 14f,
                colour = Paper,
                outline = Ink,
            )
            marks.forEachIndexed { index, mark ->
                write(
                    text = words.with(word = mark.word, number = mark.number),
                    at = Offset(x = 12f, y = 490f - index * 17),
                    size = 14f,
                    colour = mark.colour,
                    outline = Ink,
                    fromLeft = true,
                )
            }
        }
        drawSteam(fight)
    }

    fun DrawScope.drawMultiplier(fight: StairsFight, bump: Float, hint: Boolean, seconds: Float) {
        val suit = fight.lastSuit
        val multiplier = fight.multiplier
        val colour = suit?.colours?.bright ?: Paper
        if (multiplier > 3) {
            drawRays(
                at = Middle,
                radius = 60f + (multiplier * 5).coerceAtMost(80),
                turn = seconds * 0.7f,
                colour = colour,
                alpha = (multiplier * 0.05f).coerceAtMost(0.5f),
            )
        }
        with(letters) {
            write(
                text = "×$multiplier",
                at = Middle,
                size = (36 + multiplier * 4.4f).coerceAtMost(76f) * (1 + bump * 0.5f),
                colour = colour,
                outline = Ink,
            )
            if (hint && suit != null) {
                write(
                    text = words.againForMore(suit),
                    at = Offset(x = 236f, y = 542f),
                    size = 13f,
                    colour = Paper,
                    outline = Ink,
                )
            }
        }
    }

    private fun DrawScope.drawSteam(fight: StairsFight) {
        val puffs = maxOf(StairsTuning.STEAM, fight.steam)
        for (puff in 0 until puffs) {
            val at = Offset(x = 20f + puff % 6 * 18, y = 634f + puff / 6 * 18)
            drawCircle(
                color = if (puff < fight.steam) Gold else Color(0xFF223A3E),
                radius = 7.5f,
                center = at,
            )
            drawCircle(color = Ink, radius = 7.5f, center = at, style = Stroke(width = 1.6f))
        }
        with(letters) {
            write(
                text = words[FightWord.STEAM],
                at = Offset(x = 15f + minOf(6, puffs) * 18, y = 634f),
                size = 13f,
                colour = Paper,
                outline = Ink,
                fromLeft = true,
            )
        }
    }

    private companion object {
        val Middle = Offset(x = 236f, y = 490f)
    }
}
