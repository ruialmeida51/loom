package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.presentation.theme.ComboColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.EyeColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.GoldColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.PraiseColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.SoreColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.colour
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.sin

private const val PIGEON_LEAVES = 1.2f
private const val NAMED_FOR = 1.1f
private const val HIT_JOLT = 9f
private const val SMASH_JOLT = 5f

private val Puff = listOf(Color.White)
private val Ouch = listOf(Color.White, Color(0xFFFFC94A))
private val Feathers = listOf(Color(0xFFC9CFDA), Color.White, Color(0xFF8E97A8))
private val Gold = listOf(GoldColour, Color.White)
private val Neon = listOf(Color(0xFFFF7BD5), PraiseColour, EyeColour)
private val Splinters = listOf(Color(0xFFB8793F), Color(0xFFFFE0B0), Color(0xFFFF8A3C))

/** Everything that flies, falls or is shouted when something happens. The run knows none of it. */
internal class RunEffects(
    private val run: RoofRun,
    private val sprites: SpriteSheet,
    private val roofs: RoofDrawing,
    private val camera: Camera,
    letters: BoardLetters,
    private val shouts: () -> RunShouts,
) {
    private val confetti = Confetti()
    private val words = FloatingWords(letters = letters, outline = OutlineColour)
    private val flung = FlungThings(sprites)
    private val leaving = mutableListOf<LeavingPigeon>()
    private var seconds = 0f
    private var mistakes = 0
    private var namedAt = 0f

    fun onFrame(seconds: Float) {
        this.seconds += seconds
        if (run.has(PowerDomain.DASH)) {
            puff(at = cat() - Offset(x = 24f, y = 0f), count = 2, colours = Splinters, 90f)
        }
        confetti.onFrame(seconds)
        words.onFrame(seconds)
        flung.onFrame(seconds)
        for (pigeon in leaving) pigeon.goneFor += seconds
        leaving.removeAll { it.goneFor > PIGEON_LEAVES }
    }

    fun DrawScope.draw() {
        for (pigeon in leaving) drawLeaving(pigeon)
        with(flung) { draw() }
        with(confetti) { draw() }
        with(words) { draw() }
    }

    /** Something thrown came down at [at]. */
    fun land(at: Offset) {
        puff(at = at, count = 8, colours = Splinters, speed = 110f)
        camera.jolt(2f)
    }

    fun show(news: RunNewsDomain) {
        val feet = Offset(x = camera.catAt, y = camera.down(run.cat.y))
        when (news) {
            is RunNewsDomain.JumpedAgain -> puff(at = feet, count = 8, colours = Puff, 90f)
            is RunNewsDomain.Landed -> puff(at = feet, count = 3, colours = Puff, speed = 50f)
            is RunNewsDomain.Bounced -> {
                roofs.give(run.seconds)
                puff(at = feet, count = 10, colours = Puff, speed = 130f)
            }
            is RunNewsDomain.FishCaught -> showFish(news)
            is RunNewsDomain.Smashed -> showSmashed(news)
            is RunNewsDomain.PigeonLandedOn -> showPigeon(news)
            is RunNewsDomain.CloseShave -> praise(
                text = shouts().closeShave,
                at = camera.spot(x = news.x, y = news.y),
                colour = PraiseColour,
            )
            is RunNewsDomain.Hurt -> showHurt(fell = news.fell, feet = feet)
            is RunNewsDomain.ShieldBurst -> {
                val bubbles = listOf(PowerDomain.SHIELD.colour, Color.White)
                puff(at = cat(), count = 34, colours = bubbles, speed = 260f)
                camera.jolt(HIT_JOLT)
                shout(text = shouts().shield, colour = PowerDomain.SHIELD.colour, size = 24f)
            }
            is RunNewsDomain.ComboEnded -> shout(
                text = shouts().inARow.replace(RunShouts.COUNT, news.count.toString()),
                colour = ComboColour,
                size = 26f,
            )
            is RunNewsDomain.PowerTaken -> {
                val colours = listOf(news.power.colour, Color.White)
                puff(at = cat(), count = 34, colours = colours, speed = 280f)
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
                puff(at = feet, count = 20, colours = Neon, speed = 200f)
            is RunNewsDomain.ChaseBegan -> camera.jolt(SMASH_JOLT)
        }
    }

    private fun showFish(news: RunNewsDomain.FishCaught) {
        val at = camera.spot(x = news.x, y = news.y)
        if (news.worth == 1) {
            // Little, and above the cat, which it would hide.
            val above = at - Offset(x = 14f, y = 26f)
            puff(at = above, count = 1, colours = Neon, speed = 130f)
            return
        }
        puff(at = at, count = 18, colours = Gold, speed = 190f)
        praise(text = "+${news.worth}", at = at, colour = GoldColour, size = 24f)
    }

    private fun showPigeon(news: RunNewsDomain.PigeonLandedOn) {
        val at = camera.spot(x = news.x, y = news.y)
        leaving += LeavingPigeon(at)
        puff(at = at - Offset(x = 0f, y = 14f), count = 14, colours = Feathers, speed = 150f)
        praise(text = shouts().pigeon, at = at, colour = Color.White)
    }

    private fun showHurt(fell: Boolean, feet: Offset) {
        val ways = if (fell) shouts().fell else shouts().bumped
        puff(at = feet + Offset(x = 24f, y = -14f), count = 20, colours = Ouch, speed = 220f)
        camera.jolt(HIT_JOLT)
        words.say(
            text = ways[mistakes++ % ways.size],
            at = Offset(x = camera.catAt + 74, y = feet.y.coerceAtMost(660f) - 70),
            colour = SoreColour,
            size = 20f,
            life = 1.1f,
        )
    }

    private fun showEscape(news: RunNewsDomain.GotAway) {
        puff(at = Offset(x = 195f, y = 300f), count = 60, colours = Gold + Neon, speed = 330f)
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
        val at = camera.spot(x = news.x, y = news.y)
        val roof = run.roofs.firstOrNull { news.x in it.x..it.end }
        val loot = news.loot
        val pieces = if (loot == null) {
            Splinters
        } else {
            sprites[loot.spriteName].parts.mapNotNull { it.fill }.distinct()
        }
        val dashes = run.has(PowerDomain.DASH)
        puff(
            at = at - Offset(x = 0f, y = 14f),
            count = if (dashes) 18 else 12,
            colours = pieces,
            speed = if (dashes) 340f else 230f,
        )
        roofs.wake(roof = roof, seconds = run.seconds)
        if (dashes) {
            camera.jolt(SMASH_JOLT)
            fling(news = news, roof = roof, at = at)
        }
        if (loot != null) nameLoot(loot = loot, at = at)
    }

    private fun fling(news: RunNewsDomain.Smashed, roof: RoofDomain?, at: Offset) {
        val loot = news.loot
        val sprite = if (loot == null) {
            val hit: ObstacleDomain? = roof?.obstacles?.firstOrNull { it.x == news.x }
            if (roof == null || hit == null) return
            hit.kind.spriteIn(roof.district)
        } else {
            loot.spriteName
        }
        flung.fling(sprite = sprite, at = at, scale = camera.zoom)
    }

    // The first time it breaks. Grandad gets a mention every time.
    private fun nameLoot(loot: LootDomain, at: Offset) {
        val worthNaming = run.counts.loot[loot] == 1 || loot == LootDomain.URN
        if (!worthNaming || seconds - namedAt < NAMED_FOR) return
        namedAt = seconds
        words.say(
            text = shouts().loot.getValue(loot),
            at = Offset(x = at.x.coerceIn(130f, 270f), y = at.y - 130),
            colour = Color.White,
            size = 14f,
            life = NAMED_FOR,
        )
    }

    private fun cat() = Offset(x = camera.catAt, y = camera.down(run.cat.y) - 20 * camera.zoom)

    private fun puff(at: Offset, count: Int, colours: List<Color>, speed: Float) =
        confetti.burst(at = at, count = count, colours = colours, speed = speed)

    private fun shout(text: String, colour: Color, size: Float) = words.say(
        text = text,
        at = Offset(x = 195f, y = 262f),
        colour = colour,
        size = size,
        life = 1.3f,
    )

    private fun praise(text: String, at: Offset, colour: Color, size: Float = 17f) = words.say(
        text = text,
        at = Offset(x = at.x.coerceAtLeast(80f), y = at.y - 40),
        colour = colour,
        size = size,
    )

    private fun DrawScope.drawLeaving(pigeon: LeavingPigeon) {
        val at = pigeon.from - Offset(x = pigeon.goneFor * 60, y = 20 + pigeon.goneFor * 330)
        drawSprite(sprite = sprites["pigeon_flying"], at = at)
        drawSprite(
            sprite = sprites["pigeon_wing"],
            at = at,
            turn = sin(pigeon.goneFor * 40) * 50,
        )
    }

    private class LeavingPigeon(val from: Offset, var goneFor: Float = 0f)
}
