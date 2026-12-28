package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords
import com.eyther.lumbridge.games.common.presentation.sound.GameMusic
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.duststorm.domain.night.StormEffect
import com.eyther.lumbridge.games.duststorm.domain.night.StormFoe
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormPage
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val MOST_SCRAPS = 4
private const val BUSY = 120
private const val WHOOSH = 0.3f
private const val OUCH = 0.25f

// How long everything stands still for a hit that counts, and how far the room jumps.
private const val OUCH_HOLDS = 0.05f
private const val OUCH_JOLT = 5f
private const val CROWN_HOLDS = 0.06f
private const val CROWN_JOLT = 6f
private const val BOSS_HOLDS = 0.2f
private const val BOSS_JOLT = 12f
private const val WHOOSH_JOLT = 8f
// The biggest jolt there is: the room is drawn this far past the edges, so that none shows.
private const val MARGIN = BOSS_JOLT
private const val CALM = 0.2f
private const val CROWD = 0.6f
private const val LESSON_UP = 130f
private val BoxColours = listOf(Color(0xFFA8704A), Color(0xFFD89A64), Color(0xFF6B4A3A))
private val StickPlace = Offset(x = 195f, y = 210f)

/**
 * The night as it is seen.
 *
 * @param firstLesson where the explaining starts, or null for somebody who knows.
 * @param lessons the words of each.
 * @param onPlayed moves the night on, with the way a finger points.
 */
internal class StormScene(
    private val night: StormNight,
    private val bright: Boolean,
    firstLesson: StormLesson?,
    private val lessons: Map<StormLesson, String>,
    private val letters: BoardLetters,
    private val sounds: GameSounds,
    private val music: GameMusic,
    private val onPlayed: (seconds: Float, way: StormWay?) -> Unit,
    sprites: PixelSheet,
) : GameScene {
    val finger = StormFinger()
    private val sprites = StormSprites(
        sheet = sprites,
        room = night.progress.room,
        hero = night.progress.hero,
        bright = bright,
    )
    private val scraps = Confetti()
    private val words = FloatingWords(letters = letters, outline = NightInk)
    private val dice = Dice(seed = 1)
    private val guide = StormGuide(first = firstLesson)
    private val jolt = StormJolt()
    private val fallen = StormFallen()
    private var holdsFor = 0f
    private var seconds = 0f
    private var ouch = 0f
    private var whoosh = 0f

    override fun onFrame(seconds: Float) {
        this.seconds += seconds
        ouch -= seconds
        whoosh -= seconds
        holdsFor -= seconds
        if (holdsFor <= 0) onPlayed(seconds, finger.way)
        if (night.page != StormPage.Walking) finger.letGo()
        night.takeEffects().forEach(::show)
        scraps.onFrame(seconds)
        words.onFrame(seconds)
        fallen.onFrame(seconds)
        jolt.onFrame(seconds)
        music.changeIntensity(intensity())
        guide.onFrame(
            seconds = seconds,
            walks = night.walking != StormWay.Still,
            cleared = night.progress.cleared,
            level = night.progress.level,
        )
    }

    override fun DrawScope.draw(area: Rect) {
        val offset = jolt.offset
        translate(left = offset.x, top = offset.y) { drawNight(area) }
        drawFlashes(area)
        drawStick()
        drawLesson()
    }

    // A boss opens the music up, and so does a crowd, but not all the way.
    private fun intensity(): Float = when {
        night.foes.any { it.boss != null } -> 1f
        else -> CALM + CROWD * (night.foes.size / BUSY.toFloat()).coerceAtMost(1f)
    }

    private fun DrawScope.drawNight(area: Rect) {
        val drawn = area.inflate(MARGIN)
        val view = StormView(night = night, area = drawn)
        drawRoom(night = night, area = drawn, sprites = sprites)
        drawPools(night = night, view = view, sprites = sprites)
        drawLamplight(night)
        with(fallen) { draw(view = view, sprites = sprites) }
        drawCrowd(night = night, view = view, sprites = sprites, seconds = seconds)
        if (!bright) {
            drawDark(night = night, area = drawn, seconds = seconds)
            drawEyes(night = night, view = view, sprites = sprites)
        }
        drawCrowns(night = night, view = view, sprites = sprites)
        drawBeams(night)
        drawLoot(
            night = night,
            view = StormView(night = night, area = area),
            area = area,
            sprites = sprites,
            seconds = seconds,
        )
        drawArms(night = night, view = view, sprites = sprites, seconds = seconds)
        drawSpits(night = night, view = view, sprites = sprites, seconds = seconds)
        translate(left = HeroPlace.x - night.x, top = HeroPlace.y - night.y) {
            with(scraps) { draw() }
            with(words) { draw() }
        }
        drawLife(night)
    }

    private fun show(effect: StormEffect) {
        sounds.hear(effect = effect, combo = night.combo)
        when (effect) {
            is StormEffect.Hit -> showHit(effect)
            is StormEffect.Gone -> showGone(effect.foe)
            is StormEffect.Healed -> words.say(
                text = "+${effect.life}",
                at = Offset(x = night.x, y = night.y - 40),
                colour = LifeGreen,
                size = 22f,
            )
            is StormEffect.FoundButtons -> words.say(
                text = "+${effect.count}",
                at = Offset(x = effect.x, y = effect.y - 10),
                colour = Color(0xFFF4B8CB),
                size = 14f,
            )
            is StormEffect.Ouch -> {
                ouch = OUCH
                knock(holds = OUCH_HOLDS, points = OUCH_JOLT)
            }
            is StormEffect.Whoosh -> {
                whoosh = WHOOSH
                jolt.hit(WHOOSH_JOLT)
            }
            is StormEffect.Broke -> scraps.burst(
                at = Offset(x = effect.x, y = effect.y),
                count = 12,
                colours = BoxColours,
                speed = 140f,
            )
            is StormEffect.Cushioned, is StormEffect.Rang -> Unit
        }
    }

    private fun showGone(foe: StormFoe) {
        val isBoss = foe.boss != null
        fallen.add(foe = foe, looksLeft = foe.looksLeft(night))
        scraps.burst(
            at = Offset(x = foe.x, y = foe.y),
            count = if (isBoss) 60 else MOST_SCRAPS,
            colours = if (isBoss) PartyColours else foe.company.scraps,
            speed = if (isBoss) 280f else 100f,
        )
        when {
            isBoss -> knock(holds = BOSS_HOLDS, points = BOSS_JOLT)
            foe.crowned -> knock(holds = CROWN_HOLDS, points = CROWN_JOLT)
        }
    }

    private fun knock(holds: Float, points: Float) {
        holdsFor = maxOf(holdsFor, holds)
        jolt.hit(points)
    }

    // With a full room, most numbers would only hide the others.
    private fun showHit(hit: StormEffect.Hit) {
        if (!hit.lucky && !dice.chance(if (night.foes.size > BUSY) 0.12f else 0.5f)) return
        words.say(
            text = hit.harm.roundToInt().coerceAtLeast(1).toString(),
            at = Offset(x = hit.x + dice.between(from = -6f, to = 6f), y = hit.y - 16),
            colour = if (hit.lucky) NightGoldLight else NightPaper,
            size = if (hit.lucky) 20f else 13f,
            life = 0.5f,
        )
    }

    private fun DrawScope.drawFlashes(area: Rect) {
        drawFlash(area = area, colour = Color(0xFFC22832), alpha = ouch * 0.9f)
        drawFlash(area = area, colour = Color(0xFFFFF0D2), alpha = whoosh * 1.6f)
        drawFlash(area = area, colour = Color(0xFFFFBE78), alpha = night.sunrise * 0.6f)
    }

    private fun DrawScope.drawFlash(area: Rect, colour: Color, alpha: Float) {
        if (alpha <= 0) return
        drawRect(
            color = colour,
            topLeft = area.topLeft,
            size = area.size,
            alpha = alpha.coerceAtMost(1f),
        )
    }

    private fun DrawScope.drawStick() {
        val middle = finger.middle
        if (middle != null) {
            drawKnob(middle = middle, pull = finger.pull)
            return
        }
        if (guide.lesson != StormLesson.WALK) return
        val turn = seconds * 2.4f
        drawKnob(middle = StickPlace, pull = Offset(x = cos(turn), y = sin(turn)) * 22f)
    }

    private fun DrawScope.drawLesson() {
        val text = lessons.getValue(guide.lesson ?: return)
        with(letters) {
            write(
                text = text,
                at = HeroPlace - Offset(x = 0f, y = LESSON_UP),
                size = 16f,
                colour = NightPaper,
                outline = NightInk,
            )
        }
    }

    private fun DrawScope.drawKnob(middle: Offset, pull: Offset) {
        drawCircle(color = Color.White, radius = 50f, center = middle, alpha = 0.18f)
        drawCircle(color = NightPaper, radius = 23f, center = middle + pull, alpha = 0.85f)
    }
}
