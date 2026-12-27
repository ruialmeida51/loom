package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.domain.run.under
import com.eyther.lumbridge.games.catrunner.presentation.theme.ComboColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.EyeColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.GoldColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.PraiseColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.SoreColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.colour
import com.eyther.lumbridge.games.catrunner.presentation.theme.pieces
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords

private const val PIGEON_LEAVES = 1.2f
private const val NAMED_FOR = 1.1f
private const val HIT_JOLT = 5f
private const val LOWEST_WORDS = 660f
internal const val HALF_CAT_HIGH = 24f
private const val DUST_LASTS = 0.24f
private const val DUST_FRAMES = 3
private const val FLAPS = 12f

private val Ouch = listOf(Color.White, Color(0xFFFFC94A))
private val Feathers = listOf(Color(0xFFC9CFDA), Color.White, Color(0xFF8E97A8))
private val Gold = listOf(GoldColour, Color.White)
private val Neon = listOf(Color(0xFFFF7BD5), PraiseColour, EyeColour)
private val Splinters = listOf(Color(0xFFB8793F), Color(0xFFFFE0B0), Color(0xFFFF8A3C))

/** Everything that flies, falls or is shouted when something happens. The run knows none of it. */
internal class RunEffects(
    private val run: RoofRun,
    private val pictures: RunPictures,
    private val roofs: RoofDrawing,
    private val camera: RunCamera,
    letters: BoardLetters,
    private val shouts: () -> RunShouts,
) {
    private val bits = PixelBits()
    private val words = FloatingWords(letters = letters, outline = OutlineColour)
    private val flung = FlungThings(pictures)
    private val leaving = mutableListOf<Trace>()
    private val dust = mutableListOf<Trace>()
    private var seconds = 0f
    private var mistakes = 0
    private var namedAt = 0f

    fun onFrame(seconds: Float) {
        this.seconds += seconds
        bits.onFrame(seconds)
        words.onFrame(seconds)
        flung.onFrame(seconds)
        for (thing in leaving + dust) thing.goneFor += seconds
        leaving.removeAll { it.goneFor > PIGEON_LEAVES }
        dust.removeAll { it.goneFor > DUST_LASTS }
    }

    fun DrawScope.draw() {
        for (cloud in dust) drawDust(cloud)
        for (pigeon in leaving) drawLeaving(pigeon)
        with(flung) { draw() }
        with(bits) { draw(camera) }
        with(words) { draw() }
    }

    /** Something thrown came down at [at]. */
    fun land(at: Offset) = bits.burst(at = at, count = 8, colours = Splinters, speed = 110f)

    fun show(news: RunNewsDomain) {
        val feet = Offset(x = run.cat.x, y = run.cat.y)
        when (news) {
            is RunNewsDomain.JumpedAgain -> dust += Trace(feet)
            is RunNewsDomain.Landed -> dust += Trace(feet)
            is RunNewsDomain.Bounced -> {
                roofs.give(awning = run.roofs.under(feet.x), seconds = run.seconds)
                dust += Trace(feet)
            }
            is RunNewsDomain.FishCaught -> showFish(news)
            is RunNewsDomain.Smashed -> showSmashed(news)
            is RunNewsDomain.PigeonLeft -> leaving += Trace(Offset(x = news.x, y = news.y))
            is RunNewsDomain.PigeonLandedOn -> showPigeon(news)
            is RunNewsDomain.CloseShave -> praise(
                text = shouts().closeShave,
                at = Offset(x = news.x, y = news.y),
                colour = PraiseColour,
            )
            is RunNewsDomain.Hurt -> showHurt(fell = news.fell, feet = feet)
            is RunNewsDomain.ShieldBurst -> {
                val bubbles = listOf(PowerDomain.SHIELD.colour, Color.White)
                bits.burst(at = cat(), count = 34, colours = bubbles, speed = 260f)
                shout(text = shouts().shield, colour = PowerDomain.SHIELD.colour, size = 24f)
            }
            is RunNewsDomain.ComboEnded -> shout(
                text = shouts().inARow.replace(RunShouts.COUNT, news.count.toString()),
                colour = ComboColour,
                size = 26f,
            )
            is RunNewsDomain.PowerTaken -> {
                val colours = listOf(news.power.colour, Color.White)
                bits.burst(at = cat(), count = 34, colours = colours, speed = 280f)
                words.say(
                    text = shouts().powers.getValue(news.power),
                    // Below the note that says what it does.
                    at = Offset(x = 195f, y = 306f),
                    colour = Color.White,
                    size = 36f,
                    life = 1.3f,
                )
            }
            is RunNewsDomain.GotAway -> showEscape(news)
            is RunNewsDomain.MissionDone ->
                bits.burst(at = feet, count = 20, colours = Neon, speed = 200f)
            is RunNewsDomain.ChaseBegan -> Unit
        }
    }

    private fun showFish(news: RunNewsDomain.FishCaught) {
        val at = Offset(x = news.x, y = news.y)
        if (news.worth == 1) {
            bits.burst(at = at, count = 2, colours = Gold, speed = 110f)
            return
        }
        bits.burst(at = at, count = 18, colours = Gold, speed = 190f)
        praise(text = "+${news.worth}", at = at, colour = GoldColour, size = 24f)
    }

    private fun showPigeon(news: RunNewsDomain.PigeonLandedOn) {
        val at = Offset(x = news.x, y = news.y)
        leaving += Trace(at)
        bits.burst(at = at - Offset(x = 0f, y = 14f), count = 14, colours = Feathers, speed = 150f)
        praise(text = shouts().pigeon, at = at, colour = Color.White)
    }

    private fun showHurt(fell: Boolean, feet: Offset) {
        val ways = if (fell) shouts().fell else shouts().bumped
        val hit = feet + Offset(x = 16f, y = -14f)
        bits.burst(at = hit, count = 20, colours = Ouch, speed = 220f)
        camera.jolt(HIT_JOLT)
        words.say(
            text = ways[mistakes++ % ways.size],
            at = Offset(x = 195f, y = camera.down(feet.y).coerceAtMost(LOWEST_WORDS) - 90),
            colour = SoreColour,
            size = 20f,
            life = 1.1f,
        )
    }

    private fun showEscape(news: RunNewsDomain.GotAway) {
        bits.burst(at = cat(), count = 60, colours = Gold + Neon, speed = 330f)
        shout(
            text = shouts().escapePays.replace(RunShouts.COUNT, news.pay.toString()),
            colour = GoldColour,
            size = 34f,
        )
        if (!news.clean) return
        words.say(
            text = shouts().cleanEscape,
            at = Offset(x = 195f, y = 292f),
            colour = PraiseColour,
            size = 19f,
            life = 1.6f,
        )
    }

    private fun showSmashed(news: RunNewsDomain.Smashed) {
        val at = Offset(x = news.x, y = news.y)
        val loot = news.loot
        val dashes = run.has(PowerDomain.DASH)
        bits.burst(
            at = at - Offset(x = 0f, y = 14f),
            count = if (dashes) 18 else 12,
            colours = loot?.pieces ?: Splinters,
            speed = if (dashes) 340f else 230f,
        )
        if (dashes) fling(news = news, at = at)
        if (loot != null) nameLoot(loot = loot, at = at)
    }

    private fun fling(news: RunNewsDomain.Smashed, at: Offset) {
        val sprite = news.loot?.spriteName ?: run.roofs.under(news.x)
            ?.obstacles
            ?.firstOrNull { it.x == news.x }
            ?.kind
            ?.spriteName
        if (sprite != null) flung.fling(sprite = sprite, at = camera.spot(x = at.x, y = at.y))
    }

    // The first time it breaks. Grandad gets a mention every time.
    private fun nameLoot(loot: LootDomain, at: Offset) {
        val worthNaming = run.counts.loot[loot] == 1 || loot == LootDomain.URN
        if (!worthNaming || seconds - namedAt < NAMED_FOR) return
        namedAt = seconds
        words.say(
            text = shouts().loot.getValue(loot),
            at = Offset(x = 195f, y = camera.down(at.y) - 130),
            colour = Color.White,
            size = 14f,
            life = NAMED_FOR,
        )
    }

    private fun cat() = Offset(x = run.cat.x, y = run.cat.y - HALF_CAT_HIGH)

    private fun shout(text: String, colour: Color, size: Float) = words.say(
        text = text,
        at = Offset(x = 195f, y = 262f),
        colour = colour,
        size = size,
        life = 1.3f,
    )

    private fun praise(text: String, at: Offset, colour: Color, size: Float = 17f) = words.say(
        text = text,
        at = camera.spot(x = at.x, y = at.y - 60).let { it.copy(x = it.x.coerceAtLeast(110f)) },
        colour = colour,
        size = size,
    )

    private fun DrawScope.drawDust(cloud: Trace) = with(pictures) {
        val frame = (cloud.goneFor / DUST_LASTS * DUST_FRAMES).toInt().coerceAtMost(DUST_FRAMES - 1)
        draw(name = "dust_$frame", at = camera.spot(x = cloud.from.x, y = cloud.from.y))
    }

    private fun DrawScope.drawLeaving(pigeon: Trace) = with(pictures) {
        val gone = Offset(x = pigeon.goneFor * 120, y = -pigeon.goneFor * 300)
        val at = pigeon.from + gone
        val flaps = (pigeon.goneFor * FLAPS).toInt() % 2
        draw(
            name = if (flaps == 0) "pigeon_2" else "pigeon_3",
            at = camera.spot(x = at.x, y = at.y),
        )
    }

    // Something that is left behind, or on its way out.
    private class Trace(val from: Offset, var goneFor: Float = 0f)
}

private val ObstacleKindDomain.spriteName: String
    get() = if (this == ObstacleKindDomain.PIGEON) "pigeon_2" else name.lowercase()
