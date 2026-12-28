package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.LayoutCoordinates
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin

private const val CALMS = 9f
private const val HEATS = 5f
private const val DARKENS = 2.6f
private const val STILL = 0.02f
private const val RING_SECONDS = 0.45f
private const val RING_WIDTH = 190f
private const val COMET_SIZE = 64f

private val Sparks = listOf(Color.White, Gold, Gold)
private val Dust = listOf(Color(0xFF8FB0AE), Color(0xFF5F8482))

/**
 * What flies about while a stair is played: scraps, words, rings and the score on its way. It also
 * knows how hot it is and how much everything shakes. All of it is only for show, and in dp from
 * the corner of the page.
 *
 * It takes frames only while [isBusy].
 */
@Stable
internal class StairsStage(sprites: PixelSheet, private val letters: BoardLetters) {
    private val confetti = Confetti()
    private val words = FloatingWords(letters = letters, outline = Night)
    private val shards = Shards(sprites)
    private val rings = mutableListOf<Ring>()
    private val places = mutableMapOf<StagePlace, LayoutCoordinates>()

    // Where something is, or was before it left: a card on its way from the hand to the table.
    // Whoever draws by it is told when it moves.
    private val lastAreas = mutableStateMapOf<StagePlace, Rect>()
    private var page: LayoutCoordinates? = null
    private var density = 1f
    private var comet: Comet? = null
    private var shake = 0f
    private var flash = 0f
    private var heatTo = 0f
    private var seconds by mutableFloatStateOf(0f)

    var isBusy by mutableStateOf(false)
        private set

    // From 0 to 1. Fire starts somewhere in between.
    var heat by mutableFloatStateOf(0f)
        private set

    // How far everything is out of place right now.
    val shift: Offset
        get() = Offset(x = sin(seconds * 71), y = sin(seconds * 63 + 1)) * shake * density

    /** Everything is measured from the corner of [page], which is where the stage draws, too. */
    fun onPagePlaced(page: LayoutCoordinates, density: Float) {
        this.page = page
        this.density = density
        // Whatever is on it was placed first.
        places.keys.forEach(::remember)
    }

    fun put(place: StagePlace, at: LayoutCoordinates) {
        places[place] = at
        remember(place)
    }

    private fun remember(place: StagePlace) {
        val area = places[place]?.let(::areaOf) ?: return
        if (lastAreas[place] != area) lastAreas[place] = area
    }

    fun areaOf(place: StagePlace): Rect? {
        // Read even when it is not needed, so that whoever draws by it is drawn again.
        val last = lastAreas[place]
        return places[place]?.let(::areaOf) ?: last
    }

    private fun areaOf(place: LayoutCoordinates): Rect? {
        val page = page ?: return null
        if (!page.isAttached || !place.isAttached) return null
        val area = page.localBoundingBoxOf(sourceCoordinates = place, clipBounds = false)
        return Rect(offset = area.topLeft / density, size = area.size / density)
    }

    fun warm(to: Float) {
        heatTo = to
        isBusy = true
    }

    fun shake(strength: Float) {
        shake = maxOf(shake, strength)
        isBusy = true
    }

    fun flash(strength: Float) {
        flash = maxOf(flash, strength)
        isBusy = true
    }

    fun say(text: String, at: Offset, colour: Color, size: Float) {
        words.say(text = text, at = at, colour = colour, size = size)
        isBusy = true
    }

    fun sparks(at: Offset, count: Int, colour: Color = Gold) {
        confetti.burst(at = at, count = count, colours = Sparks + colour, speed = 260f)
        isBusy = true
    }

    fun dust(at: Offset, count: Int) {
        confetti.burst(at = at, count = count, colours = Dust, speed = 90f)
        isBusy = true
    }

    fun ring(at: Offset, colour: Color) {
        rings += Ring(at = at, colour = colour)
        isBusy = true
    }

    fun shatter(name: String, area: Rect, share: Float, piece: Int) {
        shards.burst(name = name, area = area, share = share, piece = piece)
        isBusy = true
    }

    /** Sends the score off. It is there after [seconds]. */
    fun throwScore(text: String, from: Offset, to: Offset, seconds: Float) {
        comet = Comet(text = text, from = from, to = to, seconds = seconds)
        isBusy = true
    }

    fun onFrame(passed: Float) {
        seconds += passed
        shake *= exp(-passed * CALMS)
        flash = (flash - passed * DARKENS).coerceAtLeast(0f)
        heat += (heatTo - heat) * (1 - exp(-passed * HEATS))
        if (abs(heatTo - heat) < STILL / 2) heat = heatTo
        confetti.onFrame(passed)
        words.onFrame(passed)
        shards.onFrame(passed)
        for (ring in rings) ring.age += passed
        rings.removeAll { it.age >= RING_SECONDS }
        comet?.let { flying ->
            flying.age += passed
            confetti.burst(at = flying.at, count = 3, colours = Sparks, speed = 120f)
            if (flying.age >= flying.seconds) comet = null
        }
        if (shake < STILL) shake = 0f
        isBusy = !isSettled()
    }

    private fun isSettled(): Boolean {
        val isStill = shake == 0f && flash == 0f && heat == heatTo && comet == null
        return isStill && rings.isEmpty() && confetti.settled && words.settled && shards.settled
    }

    fun DrawScope.draw() {
        // Reading it draws this again on the next frame.
        if (seconds < 0) return
        scale(scale = density, pivot = Offset.Zero) {
            for (ring in rings) {
                val part = ring.age / RING_SECONDS
                drawCircle(
                    color = ring.colour,
                    radius = RING_WIDTH * (1 - (1 - part) * (1 - part)),
                    center = ring.at,
                    alpha = 1 - part,
                    style = Stroke(width = 10 * (1 - part) + 1),
                )
            }
            with(shards) { draw() }
            with(confetti) { draw() }
            comet?.let { flying ->
                with(letters) {
                    write(
                        text = flying.text,
                        at = flying.at,
                        size = COMET_SIZE * (1 - 0.35f * flying.part),
                        colour = Color.White,
                        outline = Night,
                    )
                }
            }
            with(words) { draw() }
        }
        if (flash > 0) drawRect(color = Color.White, alpha = flash.coerceAtMost(1f))
    }

    private class Ring(val at: Offset, val colour: Color, var age: Float = 0f)

    private class Comet(
        val text: String,
        val from: Offset,
        val to: Offset,
        val seconds: Float,
        var age: Float = 0f,
    ) {
        val part: Float get() = (age / seconds).coerceAtMost(1f)

        val at: Offset get() = from + (to - from) * (part * part)
    }
}
