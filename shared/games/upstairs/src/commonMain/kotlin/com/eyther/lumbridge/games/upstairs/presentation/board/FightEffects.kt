package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.upstairs.domain.fight.FightFoe
import com.eyther.lumbridge.games.upstairs.domain.fight.FightNews
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.presentation.text.text
import kotlin.math.sqrt

private const val FLIGHT_SECONDS = 0.4f
private const val HARD_HIT = 60
private const val LIFTING = 3f
private const val CALMING = 26f
private const val MOST_SHAKE = 16f
private val Dust = listOf(Color(0xFF8D84A3), Color(0xFF5E5672), Color(0xFFC9C2D6), Gold)

/** Turns what the fight reports into something to look at. */
internal class FightEffects(
    private val fight: StairsFight,
    private val words: FightWords,
    letters: BoardLetters,
    private val sounds: GameSounds,
) {
    private val dice = Dice(seed = 1)
    private val floating = FloatingWords(letters = letters, outline = Ink)
    private val confetti = Confetti()
    private val motions = mutableMapOf<FightFoe, FoeMotion>()
    private var shake = 0f

    var flying = emptyList<FlyingCard>()
        private set

    // From 1 when the multiplier has just gone up, or more after a big jump, down to 0.
    var bump = 0f
        private set

    // From 0.3 just after being hit down to 0.
    var hurt = 0f
        private set
    var sinceDealt = 0f
        private set

    // Those still standing, and those still falling over.
    val foes: List<FightFoe> get() = fight.foes.filter { it.standing || motion(it).leaving }

    fun motion(foe: FightFoe): FoeMotion = motions.getOrPut(foe) { FoeMotion(x = 195f) }

    fun shaken(): Offset = Offset(
        x = (dice.roll() - 0.5f) * shake,
        y = (dice.roll() - 0.5f) * shake,
    )

    fun onFrame(seconds: Float) {
        for (item in fight.takeNews()) show(item)
        val showing = foes
        showing.forEachIndexed { index, foe ->
            motion(foe).onFrame(seconds = seconds, place = foePlace(index, showing.size))
        }
        flying = flying
            .map { it.copy(part = it.part + seconds / FLIGHT_SECONDS) }
            .filter { it.part < 1 }
        bump = (bump - seconds * LIFTING).coerceAtLeast(0f)
        shake = (shake - seconds * CALMING).coerceAtLeast(0f)
        hurt = (hurt - seconds).coerceAtLeast(0f)
        sinceDealt += seconds
        floating.onFrame(seconds)
        confetti.onFrame(seconds)
    }

    fun DrawScope.draw() {
        with(confetti) { draw() }
        with(floating) { draw() }
    }

    private fun show(item: FightNews) {
        sounds.hear(news = item, multiplier = fight.multiplier)
        when (item) {
            is FightNews.Struck -> showStrike(item)
            is FightNews.Fell -> {
                val motion = motion(item.foe)
                motion.onFell()
                confetti.burst(at = middle(motion), count = 36, colours = Dust, speed = 240f)
            }
            is FightNews.SweptAway ->
                over(item.foe, text = words[FightWord.WHAT_FOE], colour = Gold, size = 26f)
            is FightNews.Burned -> {
                over(item.foe, item.damage.toString(), colour = BurnOrange, size = 24f)
                val at = middle(motion(item.foe))
                confetti.burst(at = at, count = 10, colours = listOf(BurnOrange, Gold))
            }
            is FightNews.GotAngry ->
                over(item.foe, text = words[FightWord.ANGRIER], colour = HurtRed, size = 20f)
            is FightNews.Moved -> motion(item.foe).onLunge()
            is FightNews.Hurt -> showHurt(item)
            is FightNews.Blocked -> floating.say(
                text = "+${item.amount}",
                at = Offset(x = 74f, y = 472f),
                colour = ShieldBlue,
                size = 22f,
            )
            is FightNews.Matched -> {
                bump = 1f
                floating.say(
                    text = words[FightWord.MATCH],
                    at = Offset(x = 236f, y = 440f),
                    colour = item.suit.colours.bright,
                    size = 20f,
                )
            }
            is FightNews.Played -> flying = flying + FlyingCard(card = item.card)
            is FightNews.Said -> floating.say(
                text = words.line(item.line),
                at = Offset(x = 195f, y = 172f),
                colour = Paper,
                size = 19f,
                life = 1.6f,
            )
            is FightNews.MultiplierRose -> bump = 1.6f
            is FightNews.Dealt -> sinceDealt = 0f
        }
    }

    private fun showStrike(item: FightNews.Struck) {
        val motion = motion(item.foe)
        val blocked = item.damage == 0 && item.blocked > 0
        motion.onStruck()
        floating.say(
            text = if (blocked) words[FightWord.BLOCKED] else item.damage.toString(),
            at = Offset(
                x = motion.x + (dice.roll() - 0.5f) * 44,
                y = 262f - dice.roll() * 50,
            ),
            colour = if (item.damage > HARD_HIT) Gold else Color(0xFFFFF7E6),
            size = (18 + sqrt(item.damage.toFloat()) * 3.2f).coerceIn(20f, 64f),
        )
        shake = (2 + item.damage * 0.12f).coerceAtMost(MOST_SHAKE)
        confetti.burst(
            at = middle(motion),
            count = (5 + item.damage / 5).coerceAtMost(30),
            colours = listOf((fight.lastSuit ?: SuitDomain.FLUFF).colours.card, Paper),
            speed = 150f + (item.damage * 2).coerceAtMost(200),
        )
    }

    private fun showHurt(item: FightNews.Hurt) {
        val unhurt = item.damage == 0
        floating.say(
            text = if (unhurt) words[FightWord.BLOCKED] else "-${item.damage}",
            at = Offset(x = 92f + dice.roll() * 40, y = 462f),
            colour = if (unhurt) ShieldBlue else HurtRed,
            size = if (unhurt) 20f else 30f,
        )
        val foe = item.foe ?: return
        motion(foe).onLunge()
        shake = (item.damage * 0.7f).coerceAtMost(MOST_SHAKE)
        if (!unhurt) hurt = 0.3f
    }

    private fun over(foe: FightFoe, text: String, colour: Color, size: Float) =
        floating.say(
            text = text,
            at = Offset(x = motion(foe).x, y = 246f),
            colour = colour,
            size = size,
        )

    private fun middle(motion: FoeMotion) = Offset(x = motion.x, y = 282f)

    private fun foePlace(index: Int, count: Int): Float = when (count) {
        1 -> 195f
        2 -> 112f + index * 166
        else -> 70f + index * 125
    }
}
