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
import com.eyther.lumbridge.games.nestguard.domain.PowerTuning
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.battle.NestEffect
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import kotlin.math.cos
import kotlin.math.sin

private const val COIN_RISE = 50f
private const val STEAM_RADIUS = 34f
private const val SWEEP_ARC = 137f
private const val SHAKES = 60f
private const val STRONGEST_SHAKE = 7f

/** What flies about for a moment. Each thing fades by itself and changes nothing. */
internal class EffectDrawing(
    private val sprites: SpriteSheet,
    private val view: BoardView,
    letters: BoardLetters,
) {
    private val shown = mutableListOf<Shown>()
    private val dust = Confetti()
    private val words = FloatingWords(letters)
    private var shake = 0f

    // Nothing flies about and nothing shakes.
    val settled: Boolean
        get() = shown.isEmpty() && shake == 0f && dust.settled && words.settled

    fun add(effect: NestEffect) {
        when (effect) {
            is NestEffect.Spine -> show(effect = effect, life = if (effect.big) 0.3f else 0.15f)
            is NestEffect.Steam -> show(effect = effect, life = if (effect.big) 0.6f else 0.42f)
            is NestEffect.Beam -> show(effect = effect, life = 0.22f)
            is NestEffect.Sweep -> show(effect = effect, life = 0.28f)
            is NestEffect.Cast -> cast(effect)
            is NestEffect.Beaten -> beaten(effect)
            is NestEffect.Hit -> say(
                text = effect.damage.toString(),
                at = effect.at,
                colour = Color(0xFFE05A4E),
            )
            is NestEffect.Patched -> say(text = "+", at = effect.at, colour = Color(0xFF3E9B52))
            is NestEffect.Built -> puff(at = effect.at, colours = listOf(Color.White, LightColour))
            is NestEffect.Better -> better(effect)
            is NestEffect.Sold -> say(
                text = "+${effect.buttons}",
                at = effect.at,
                colour = Color(0xFF8E3F5E),
            )
            is NestEffect.Woken -> say(text = "!", at = effect.at, colour = StarColour)
            is NestEffect.DoorstopBroke -> puff(at = effect.at, colours = Bristles)
            is NestEffect.GotIn -> shake = STRONGEST_SHAKE * 0.6f
            is NestEffect.BossTrick -> trick(effect)
            is NestEffect.Met -> if (effect.dust.boss) shake = STRONGEST_SHAKE
            is NestEffect.WaveCame -> Unit
        }
    }

    fun onFrame(seconds: Float) {
        for (item in shown) item.age += seconds
        shown.removeAll { it.age >= it.life }
        shake = (shake - seconds * STRONGEST_SHAKE * 1.6f).coerceAtLeast(0f)
        dust.onFrame(seconds)
        words.onFrame(seconds)
    }

    /** How far the whole board is off its place right now. */
    fun shaken(seconds: Float): Offset = Offset(
        x = sin(seconds * SHAKES) * shake,
        y = cos(seconds * SHAKES * 0.8f) * shake * 0.6f,
    )

    fun DrawScope.draw() {
        for (item in shown) {
            val left = 1 - item.age / item.life
            when (val effect = item.effect) {
                is NestEffect.Spine -> drawSpine(effect = effect, left = left)
                is NestEffect.Steam -> drawSteam(effect = effect, left = left)
                is NestEffect.Beam -> drawBeam(effect = effect, left = left)
                is NestEffect.Sweep -> drawSweep(effect = effect, left = left)
                is NestEffect.Cast -> drawCast(effect = effect, left = left)
                is NestEffect.Beaten -> drawCoin(effect = effect, item = item)
                else -> Unit
            }
        }
        with(dust) { draw() }
        with(words) { draw() }
    }

    private fun show(effect: NestEffect, life: Float) {
        if (shown.size == MOST_SHOWN) shown.removeAt(0)
        shown += Shown(effect = effect, life = life)
    }

    private fun say(text: String, at: BoardSpot, colour: Color, size: Float = 17f) = words.say(
        text = text,
        at = view.place(at) - Offset(x = 0f, y = 22f),
        colour = colour,
        size = size,
    )

    private fun puff(at: BoardSpot, colours: List<Color>, count: Int = 12) =
        dust.burst(at = view.place(at), count = count, colours = colours)

    private fun cast(effect: NestEffect.Cast) {
        show(effect = effect, life = if (effect.power == PowerDomain.SCARE) 1.1f else 0.7f)
        if (effect.power == PowerDomain.STEAM) shake = STRONGEST_SHAKE * 0.4f
    }

    private fun better(effect: NestEffect.Better) {
        puff(
            at = effect.at,
            colours = listOf(LightColour, Color.White),
            count = if (effect.way == null) 14 else 36,
        )
    }

    private fun trick(effect: NestEffect.BossTrick) {
        shake = STRONGEST_SHAKE * 0.7f
        if (effect.dust == DustDomain.DUKE) {
            say(text = "Zzz", at = effect.at, colour = Color(0xFF6B7FC4), size = 30f)
        } else {
            puff(at = effect.at, colours = Fluff, count = 20)
        }
    }

    private fun beaten(effect: NestEffect.Beaten) {
        if (effect.dust != DustDomain.CRUMB) show(effect = effect, life = 0.7f)
        if (effect.dust.boss) shake = STRONGEST_SHAKE
        puff(
            at = effect.at,
            colours = when (effect.dust) {
                DustDomain.SOCK, DustDomain.LEFT_SOCK -> listOf(Color(0xFFE07A5F), Color.White)
                DustDomain.CLUMP -> listOf(Color(0xFFA9CFDF), Color(0xFFD8EEF6))
                DustDomain.CRUMB -> listOf(Color(0xFFD9A25F), Color(0xFFB57B3C))
                else -> Fluff
            },
            count = when {
                effect.dust.boss -> 60
                effect.dust == DustDomain.CRUMB -> 3
                else -> 7
            },
        )
    }

    private fun DrawScope.drawSpine(effect: NestEffect.Spine, left: Float) {
        val from = view.place(effect.from)
        val to = view.place(effect.to)
        val tail = if (effect.big) 0f else 0.45f
        drawLine(
            color = InkColour,
            start = from + (to - from) * tail,
            end = to,
            strokeWidth = if (effect.big) 9f else 4f,
            cap = StrokeCap.Round,
            alpha = left,
        )
        drawLine(
            color = if (effect.big) LightColour else Color(0xFF6DB565),
            start = from + (to - from) * tail,
            end = to,
            strokeWidth = if (effect.big) 5f else 2f,
            cap = StrokeCap.Round,
            alpha = left,
        )
    }

    private fun DrawScope.drawSteam(effect: NestEffect.Steam, left: Float) {
        val from = view.place(effect.from) + Offset(x = 20f, y = -10f)
        val to = view.place(effect.at)
        val jet = Path().apply {
            moveTo(x = from.x, y = from.y)
            quadraticTo(
                x1 = (from.x + to.x) / 2,
                y1 = minOf(from.y, to.y) - 26,
                x2 = to.x,
                y2 = to.y,
            )
        }
        drawPath(
            path = jet,
            color = Color(0xFF3FA7A3),
            alpha = left * 0.8f,
            style = Stroke(width = if (effect.big) 9f else 5f, cap = StrokeCap.Round),
        )
        drawCircle(
            color = Color(0xFFBFE6E4),
            radius = effect.radius * (1.05f - left * 0.35f),
            center = to,
            alpha = left * 0.75f,
        )
        drawSprite(
            sprite = sprites["steam"],
            at = to,
            scale = effect.radius / STEAM_RADIUS * (1.1f - left * 0.5f),
            alpha = left * 0.85f,
        )
    }

    private fun DrawScope.drawBeam(effect: NestEffect.Beam, left: Float) {
        val from = view.place(effect.from) - Offset(x = 0f, y = 10f)
        val to = view.place(effect.to)
        for ((width, alpha) in listOf(12f to 0.35f, 5f to 0.9f)) {
            drawLine(
                color = LightColour,
                start = from,
                end = to,
                strokeWidth = width,
                cap = StrokeCap.Round,
                alpha = alpha * left,
            )
        }
    }

    private fun DrawScope.drawSweep(effect: NestEffect.Sweep, left: Float) {
        val radius = effect.radius * 0.85f
        drawArc(
            color = Color(0xFFB98F35),
            startAngle = -left * 330,
            sweepAngle = SWEEP_ARC,
            useCenter = false,
            topLeft = view.place(effect.from) - Offset(x = radius, y = radius),
            size = Size(width = radius * 2, height = radius * 2),
            alpha = left,
            style = Stroke(width = 8f, cap = StrokeCap.Round),
        )
    }

    private fun DrawScope.drawCast(effect: NestEffect.Cast, left: Float) {
        val at = view.place(effect.at)
        val radius = PowerTuning.radius(effect.power)
        drawCircle(
            color = effect.power.colour,
            radius = radius * (1.15f - left * 0.6f),
            center = at,
            alpha = left * 0.45f,
        )
        when (effect.power) {
            PowerDomain.STEAM -> drawSprite(
                sprite = sprites["steam"],
                at = at,
                scale = radius / STEAM_RADIUS * (1.4f - left * 0.7f),
                alpha = left,
            )
            PowerDomain.SCARE -> drawSprite(
                sprite = sprites["ghost"],
                at = at - Offset(x = 0f, y = 34 * (1 - left)),
                scale = 1.7f - left * 0.8f,
                alpha = (left * 2).coerceAtMost(1f),
            )
            PowerDomain.HONEY -> Unit
        }
    }

    private fun DrawScope.drawCoin(effect: NestEffect.Beaten, item: Shown) = drawSprite(
        sprite = sprites["button"],
        at = view.place(effect.at) - Offset(x = 0f, y = item.age * COIN_RISE),
        alpha = ((item.life - item.age) * 2).coerceAtMost(1f),
    )

    private class Shown(val effect: NestEffect, val life: Float, var age: Float = 0f)

    private companion object {
        const val MOST_SHOWN = 90
        val Fluff = listOf(Color(0xFFB9B2A6), Color(0xFF8F877B), Color(0xFFD8D2C6))
        val Bristles = listOf(Color(0xFFE9C46A), Color(0xFFB98F35))
    }
}
