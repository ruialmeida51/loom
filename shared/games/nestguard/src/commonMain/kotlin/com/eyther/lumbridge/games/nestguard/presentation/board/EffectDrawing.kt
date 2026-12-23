package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.battle.NestEffect
import com.eyther.lumbridge.games.nestguard.domain.model.FoeKindDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val COIN_RISE = 50f
private const val STEAM_RADIUS = 40f
private const val BEAM_HALF = 0.28f
private const val SPINNING = 1146f
private const val SWEEP_ARC = 137f

/** What the heroes throw about. Each thing fades by itself and changes nothing. */
internal class EffectDrawing(
    private val sprites: SpriteSheet,
    letters: BoardLetters,
    private val moveNames: Map<HeroDomain, String>,
) {
    private val shown = mutableListOf<Shown>()
    private val dust = Confetti()
    private val words = FloatingWords(letters)

    fun add(effect: NestEffect) {
        when (effect) {
            is NestEffect.Spine -> show(effect = effect, life = 0.14f, delay = effect.delay)
            is NestEffect.Steam -> show(effect = effect, life = 0.4f)
            is NestEffect.Beam -> show(effect = effect, life = 0.3f)
            is NestEffect.Sweep -> show(effect = effect, life = 0.3f)
            is NestEffect.FoeBeaten -> beaten(effect)
            is NestEffect.LevelUp -> dust.burst(
                at = effect.at.toOffset(),
                count = 12,
                colours = listOf(LightColour, Color.White),
            )
            is NestEffect.BigMove -> shout(effect)
        }
    }

    fun onFrame(seconds: Float) {
        for (item in shown) item.age += seconds
        shown.removeAll { it.age >= it.life }
        dust.onFrame(seconds)
        words.onFrame(seconds)
    }

    fun DrawScope.draw() {
        for (item in shown) {
            if (item.age < 0) continue
            val left = item.life - item.age
            when (val effect = item.effect) {
                is NestEffect.Spine -> drawSpine(effect)
                is NestEffect.Steam -> drawSteam(effect = effect, left = left)
                is NestEffect.Beam -> drawBeam(effect = effect, left = left)
                is NestEffect.Sweep -> drawSweep(effect = effect, left = left)
                is NestEffect.FoeBeaten -> drawCoin(effect = effect, item = item)
                is NestEffect.LevelUp, is NestEffect.BigMove -> Unit
            }
        }
        with(dust) { draw() }
        with(words) { draw() }
    }

    private fun show(effect: NestEffect, life: Float, delay: Float = 0f) {
        shown += Shown(effect = effect, life = life, age = -delay)
    }

    private fun beaten(effect: NestEffect.FoeBeaten) {
        show(effect = effect, life = 0.7f)
        dust.burst(
            at = effect.at.toOffset(),
            count = if (effect.kind == FoeKindDomain.BOSS) 40 else 6,
            colours = if (effect.kind == FoeKindDomain.SOCK) {
                listOf(Color(0xFFE07A5F), Color(0xFFFFF3E4))
            } else {
                listOf(Color(0xFFB9B2A6), Color(0xFF8F877B), Color(0xFFD8D2C6))
            },
        )
    }

    private fun shout(effect: NestEffect.BigMove) {
        val name = moveNames.getValue(effect.hero)
        words.say(
            text = if (effect.tapped) "$name!!" else "$name!",
            at = Offset(x = effect.at.x.coerceIn(80f, 310f), y = effect.at.y - 40),
            colour = effect.hero.colour,
            size = if (effect.tapped) 24f else 19f,
            life = 1.1f,
        )
    }

    private fun DrawScope.drawSpine(effect: NestEffect.Spine) {
        val from = effect.from.toOffset()
        val to = effect.to.toOffset()
        drawLine(
            color = Color(0xFF2F6B2B),
            start = from + (to - from) * 0.45f,
            end = to,
            strokeWidth = 2.5f,
            cap = StrokeCap.Round,
        )
    }

    private fun DrawScope.drawSteam(effect: NestEffect.Steam, left: Float) = drawSprite(
        sprite = sprites["steam"],
        at = effect.at.toOffset(),
        scale = effect.radius / STEAM_RADIUS * (1.4f - left),
        alpha = (left * 2.4f).coerceAtMost(0.9f),
    )

    private fun DrawScope.drawBeam(effect: NestEffect.Beam, left: Float) {
        val angle = atan2(effect.to.y - effect.from.y, effect.to.x - effect.from.x)
        val length = hypot(effect.to.x - effect.from.x, effect.to.y - effect.from.y) + 16
        val beam = Path().apply {
            moveTo(x = effect.from.x, y = effect.from.y)
            for (side in listOf(-BEAM_HALF, BEAM_HALF)) {
                lineTo(
                    x = effect.from.x + cos(angle + side) * length,
                    y = effect.from.y + sin(angle + side) * length,
                )
            }
            close()
        }
        drawPath(path = beam, color = LightColour, alpha = (left * 1.6f).coerceAtMost(1f))
    }

    private fun DrawScope.drawSweep(effect: NestEffect.Sweep, left: Float) {
        val radius = effect.radius * 0.75f
        drawArc(
            color = Color(0xFFB98F35),
            startAngle = -left * SPINNING,
            sweepAngle = SWEEP_ARC,
            useCenter = false,
            topLeft = effect.from.toOffset() - Offset(x = radius, y = radius),
            size = Size(width = radius * 2, height = radius * 2),
            alpha = (left * 2.6f).coerceAtMost(1f),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
        )
    }

    private fun DrawScope.drawCoin(effect: NestEffect.FoeBeaten, item: Shown) = drawSprite(
        sprite = sprites["button"],
        at = effect.at.toOffset() - Offset(x = 0f, y = item.age * COIN_RISE),
        alpha = ((item.life - item.age) * 2).coerceAtMost(1f),
    )

    private class Shown(val effect: NestEffect, val life: Float, var age: Float)
}
