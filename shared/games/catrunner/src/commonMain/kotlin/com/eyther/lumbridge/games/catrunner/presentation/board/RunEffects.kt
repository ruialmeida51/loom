package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.ThingKindDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.catrunner.domain.run.heightAt
import com.eyther.lumbridge.games.catrunner.presentation.theme.GoldColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.SoreColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.pieces
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords

private const val LETTERS = 20f
private const val WORDS_UP = 60f

// How far over the edge a thing is when it goes.
private const val PUSHED_OUT = 6f

private val Cream = Color(0xFFFFF6E4)
private val Gold = listOf(GoldColour, Color(0xFFFFF7CF), Color(0xFFFFB03A))
private val Feathers = listOf(Color(0xFFCFD6E6), Color(0xFF9AA3BD), Color(0xFFEEF2FA))
private val Splinters = listOf(Color(0xFFD79A5B), Color(0xFF8A5A3C), Color(0xFFF3C583))
private val Bubbles = listOf(Color(0xFF6FD0F5), Color(0xFFE6FBFF))
private val Sore = listOf(Cream, Color(0xFFFF5B6E))

/** Everything that flies, shakes or is shouted when something happens. The run knows none of it. */
internal class RunEffects(
    private val run: EscapeRun,
    private val camera: RunCamera,
    private val roofs: RoofDrawing,
    private val cat: RunnerDrawing,
    pictures: RunPictures,
    letters: BoardLetters,
    private val shouts: () -> RunShouts,
) {
    private val bits = PixelBits(pictures)
    private val words = FloatingWords(letters = letters, outline = OutlineColour)
    private val feet: Offset get() = Offset(x = run.cat.x, y = run.cat.height)

    fun onFrame(seconds: Float) {
        bits.onFrame(seconds)
        words.onFrame(seconds)
    }

    fun DrawScope.draw() {
        with(bits) { draw(camera) }
        with(words) { draw() }
    }

    /** @param seconds how long the board has been open. */
    fun show(news: EscapeNewsDomain, seconds: Float) {
        when (news) {
            is EscapeNewsDomain.Grabbed -> {
                bits.burst(at = feet + Offset(x = 8f, y = 20f), 10, Gold, speed = 90f)
                cat.press(-0.6f)
            }
            is EscapeNewsDomain.Jumped -> {
                cat.press(-0.75f)
                puff(across = -10f)
            }
            is EscapeNewsDomain.Dashed -> {
                cat.press(-0.35f)
                cat.swing(pace = 60f)
                puff(across = -16f, pace = -40f)
            }
            is EscapeNewsDomain.Slid -> {
                cat.press(0.35f)
                puff(across = -14f)
            }
            is EscapeNewsDomain.Climbed -> {
                cat.press(-0.4f)
                puff(across = 8f, pace = -20f)
            }
            is EscapeNewsDomain.Landed -> showLanding(news)
            is EscapeNewsDomain.WentThrough -> {
                camera.jolt(points = 5f)
                val middle = Offset(
                    x = (news.planks.x + news.planks.end) / 2,
                    y = news.planks.height,
                )
                bits.burst(at = middle, count = 18, colours = Splinters, speed = 110f, size = 5)
            }
            is EscapeNewsDomain.ThrownUp -> {
                roofs.give(awning = news.awning, seconds = seconds)
                cat.press(-1f)
                if (news.slammed) bits.burst(at = feet, 14, Gold, speed = 150f)
            }
            is EscapeNewsDomain.FishCaught ->
                bits.burst(at = news.thing.spot, count = 4, colours = Gold, speed = 50f, size = 1)
            is EscapeNewsDomain.SecretFound -> {
                bits.burst(at = news.thing.spot, count = 22, colours = Gold, speed = 130f)
                say(text = shouts().secret, at = news.thing.spot, colour = GoldColour)
            }
            is EscapeNewsDomain.PowerTaken ->
                bits.burst(at = news.thing.spot, count = 14, colours = Bubbles, speed = 110f)
            is EscapeNewsDomain.Smashed -> showSmashed(news.thing)
            is EscapeNewsDomain.PigeonLandedOn -> {
                bits.burst(at = news.thing.spot, count = 12, colours = Feathers, speed = 80f)
                cat.press(-0.7f)
            }
            is EscapeNewsDomain.PigeonLeft -> {
                bits.burst(at = news.thing.spot, count = 6, colours = Feathers, speed = 60f)
                bits.fling(sprite = "pigeon_2", at = news.thing.spot, across = 70f, rises = 260f)
            }
            is EscapeNewsDomain.LanternLit -> {
                val lamp = Offset(x = news.x, y = run.level.heightAt(news.x) + 40)
                bits.burst(at = lamp, count = 12, colours = Gold, speed = 70f)
            }
            is EscapeNewsDomain.BubbleBurst -> {
                bits.burst(at = feet + Offset(x = 0f, y = 16f), 20, Bubbles, speed = 140f)
                fling(news.thing)
            }
            is EscapeNewsDomain.Bumped -> {
                camera.jolt(points = 7f)
                cat.press(0.7f)
                bits.burst(at = feet + Offset(x = 10f, y = 16f), 10, Sore, speed = 90f)
                fling(news.thing)
            }
            is EscapeNewsDomain.Caught -> camera.jolt(points = 8f)
            is EscapeNewsDomain.StartedAgain -> {
                bits.clear()
                camera.jumpTo(run)
            }
            is EscapeNewsDomain.Leapt,
            is EscapeNewsDomain.SlamBegan,
            is EscapeNewsDomain.Fell,
            is EscapeNewsDomain.JumpedHome,
            is EscapeNewsDomain.CameHome,
            -> Unit
        }
    }

    /** Behind a cat that slides. */
    fun dust() = puff(across = -18f, pace = -20f)

    /** What stood on the edge goes over it. */
    fun push(loot: LootDomain) = bits.fling(
        sprite = loot.spriteName,
        at = Offset(x = run.level.shelf + PUSHED_OUT, y = 0f),
        across = 34f,
        rises = 40f,
    )

    fun shout(text: String) = words.say(
        text = text,
        at = Offset(x = 195f, y = 230f),
        colour = SoreColour,
        size = LETTERS,
        life = 2.2f,
    )

    private fun showLanding(news: EscapeNewsDomain.Landed) {
        if (!news.isFelt) return
        if (news.slammed) {
            camera.jolt(points = 6f)
            cat.press(1f)
            cat.swing(pace = -120f)
            for (side in listOf(-1f, 1f)) {
                puff(across = side * 14, pace = side * 90)
                puff(across = side * 24, pace = side * 60)
            }
            bits.burst(at = feet, count = 10, colours = listOf(Cream), speed = 120f)
        } else {
            cat.press((news.speed / 420).coerceIn(0.25f, 0.9f))
            cat.swing(pace = -news.speed / 4)
            puff(across = -12f, pace = -30f)
            puff(across = 14f, pace = 30f)
        }
    }

    private fun showSmashed(thing: LevelThingDomain) {
        val middle = thing.spot + Offset(x = 0f, y = 12f)
        val loot = thing.loot
        if (loot == null) {
            bits.burst(at = middle, count = 16, colours = Splinters, speed = 150f, size = 3)
            return
        }
        bits.burst(at = middle, count = 12, colours = loot.pieces, speed = 130f)
        bits.fling(sprite = loot.spriteName, at = middle)
    }

    // Washing stays where it hangs.
    private fun fling(thing: LevelThingDomain?) {
        if (thing == null || thing.kind == ThingKindDomain.WASHING) return
        bits.fling(sprite = thing.kind.name.lowercase(), at = thing.spot, across = 210f)
    }

    private fun puff(across: Float, pace: Float = 0f) =
        bits.dust(at = feet + Offset(x = across, y = 0f), across = pace)

    private fun say(text: String, at: Offset, colour: Color) = words.say(
        text = text,
        at = camera.spot(x = at.x, height = at.y) - Offset(x = 0f, y = WORDS_UP),
        colour = colour,
        size = LETTERS,
        life = 1.1f,
    )

    private val LevelThingDomain.spot: Offset get() = Offset(x = x, y = height)
}
