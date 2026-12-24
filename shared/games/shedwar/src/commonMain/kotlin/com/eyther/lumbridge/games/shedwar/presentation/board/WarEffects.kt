package com.eyther.lumbridge.games.shedwar.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.shedwar.domain.battle.Fighter
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedBattle
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedNews
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SpecialDomain
import com.eyther.lumbridge.games.shedwar.presentation.text.text

private const val MOST_SHAKE = 1f
private const val HALF = 0.5f
private const val LAST = 0.2f
private const val CHANGING = 1.2f
private const val SHED_HIT = 0.3f
private const val BIG_FALL = 0.55f

/** Turns what the war reports into something to look at. */
internal class WarEffects(
    private val battle: ShedBattle,
    private val words: WarWords,
    letters: BoardLetters,
    private val sounds: GameSounds,
) {
    private val floating = FloatingWords(letters = letters, outline = Color.White)
    private val confetti = Confetti()
    private val motions = mutableMapOf<Fighter, FighterMotion>()
    private val shaken = mutableMapOf(SideDomain.YOU to 0f, SideDomain.NEIGHBOUR to 0f)
    private val said = mutableSetOf<GnomeLine>()
    private var line: GnomeLine? = GnomeLine.START
    private var fighters = 0

    var shots = emptyList<Shot>()
        private set
    var leavers = emptyList<Leaver>()
        private set
    var shows = emptyList<SpecialShow>()
        private set

    // From 1 when your age has just changed down to 0, and the one before it.
    var changing = 0f
        private set
    var ageBefore = battle.you.age
        private set

    // How hard the ground shakes, up to 1.
    var quake = 0f
        private set

    // From 0 up to 1 once a shed has lost.
    var fallen = 0f
        private set

    fun motion(fighter: Fighter): FighterMotion =
        motions.getOrPut(fighter) { FighterMotion(number = fighters++) }

    fun shaken(side: SideDomain): Float = shaken.getValue(side)

    /** @param look where a line is written so that everybody sees it. */
    fun onFrame(seconds: Float, look: Float) {
        for (item in battle.takeNews()) show(item = item, look = look)
        for (side in listOf(battle.you, battle.neighbour)) {
            for (fighter in side.fighters) motion(fighter).onFrame(seconds, fighter.at)
            shaken[side.side] = (shaken(side.side) - seconds * 4).coerceAtLeast(0f)
        }
        motions.keys.retainAll { it.standing || leavers.any { leaver -> leaver.fighter == it } }
        shots.forEach { it.onFrame(seconds) }
        for (leaver in leavers) {
            val waited = leaver.waiting
            leaver.onFrame(seconds)
            if (waited && !leaver.waiting && !leaver.taken) topple(leaver)
        }
        quake = (quake - seconds * 3).coerceAtLeast(0f)
        shows.forEach { it.onFrame(seconds) }
        shots = shots.filter { !it.done }
        leavers = leavers.filter { !it.done }
        shows = shows.filter { !it.done }
        changing = (changing - seconds / CHANGING).coerceAtLeast(0f)
        if (battle.loser != null) fall(seconds)
        watchTheSheds()
        speak(look)
        floating.onFrame(seconds)
        confetti.onFrame(seconds)
    }

    fun DrawScope.draw() {
        with(confetti) { draw() }
        with(floating) { draw() }
    }

    private fun show(item: ShedNews, look: Float) {
        sounds.hear(item)
        when (item) {
            is ShedNews.CameOut -> confetti.burst(
                at = Offset(x = item.fighter.at, y = Garden.GROUND - 8),
                count = 6,
                colours = Smoke,
                speed = 70f,
            )
            is ShedNews.Swung -> showSwing(item)
            is ShedNews.Struck -> showStruck(item.fighter)
            is ShedNews.Fell -> showFall(item)
            is ShedNews.TurretShot -> {
                motion(item.target).onShotAt()
                val age = battle.side(item.side).turrets[item.place].age
                shots = shots + Shot(
                    sprite = age.shot,
                    from = Garden.turret(side = item.side, place = item.place),
                    to = middle(item.target),
                    high = false,
                )
            }
            is ShedNews.ShedStruck -> {
                shaken[item.side] = MOST_SHAKE
                if (item.side == SideDomain.YOU) quake = maxOf(quake, SHED_HIT)
                floating.say(
                    text = "-${item.damage}",
                    at = Garden.shed(item.side) - Offset(x = 0f, y = 60f),
                    colour = item.side.colour,
                    size = 18f,
                )
            }
            is ShedNews.AgedUp -> showAge(side = item.side, look = look)
            is ShedNews.Unleashed -> {
                quake = 1f
                shows = shows + SpecialShow(special = item.special, by = item.side)
                val yours = item.side == SideDomain.YOU
                say(if (yours) GnomeLine.YOUR_SPECIAL else GnomeLine.HIS_SPECIAL)
                shout(words.special(item.special), look = look, colour = item.side.colour)
                if (item.special == SpecialDomain.TEA_BREAK) showTea(item.side)
            }
            is ShedNews.TakenAway -> leavers = leavers + Leaver(
                fighter = item.fighter,
                from = place(item.fighter),
                depth = motion(item.fighter).depth,
                taken = true,
            )
        }
    }

    private fun showSwing(item: ShedNews.Swung) {
        val fighter = item.fighter
        motion(fighter).onSwing()
        if (fighter.kind.role != RoleDomain.FAR) return
        val target = item.target
        if (target != null) motion(target).onShotAt()
        shots = shots + Shot(
            sprite = fighter.kind.age.shot,
            from = middle(fighter),
            to = if (target != null) middle(target) else Garden.shed(fighter.side.other),
            high = fighter.kind.age == AgeDomain.STONE,
        )
    }

    private fun showStruck(fighter: Fighter) {
        motion(fighter).onStruck()
        // A shot still has to get there.
        if (motion(fighter).untilHit > 0) return
        confetti.burst(
            at = middle(fighter) + Offset(x = fighter.ahead * 14, y = -4f),
            count = 4,
            colours = Sparks,
            speed = 130f,
        )
    }

    private fun topple(leaver: Leaver) {
        val big = leaver.fighter.kind.role == RoleDomain.BIG
        if (big) quake = maxOf(quake, BIG_FALL)
        confetti.burst(
            at = middle(leaver.fighter),
            count = if (big) 26 else 14,
            colours = Smoke,
            speed = if (big) 190f else 140f,
        )
    }

    private fun showFall(item: ShedNews.Fell) {
        val fighter = item.fighter
        if (leavers.none { it.fighter == fighter }) {
            leavers = leavers + Leaver(
                fighter = fighter,
                from = place(fighter),
                depth = motion(fighter).depth,
                taken = false,
                waits = motion(fighter).untilHit,
            )
        }
        if (fighter.side == SideDomain.NEIGHBOUR) {
            floating.say(
                text = "+${item.coins}",
                at = middle(fighter) - Offset(x = 0f, y = 26f),
                colour = Coin,
                size = 17f,
            )
        }
    }

    private fun showAge(side: SideDomain, look: Float) {
        val shed = battle.side(side)
        confetti.burst(
            at = Garden.shed(side),
            count = 60,
            colours = Party,
            speed = 260f,
        )
        shout(words.age(shed.age), look = look, colour = side.colour)
        if (side == SideDomain.NEIGHBOUR) {
            say(GnomeLine.HIS_AGE)
            return
        }
        ageBefore = AgeDomain.entries[shed.age.ordinal - 1]
        changing = 1f
        say(GnomeLine.YOUR_AGE)
    }

    private fun showTea(side: SideDomain) {
        for (fighter in battle.side(side).fighters) {
            confetti.burst(at = middle(fighter), count = 8, colours = listOf(Healed, Color.White))
        }
    }

    private fun fall(seconds: Float) {
        val loser = battle.loser ?: return
        if (fallen == 0f) {
            val won = loser == SideDomain.NEIGHBOUR
            sounds.play(if (won) GameSoundDomain.WIN else GameSoundDomain.LOSE)
            confetti.burst(at = Garden.shed(loser), count = 90, colours = Smoke, speed = 300f)
            if (won) {
                confetti.burst(at = Garden.shed(loser), count = 90, colours = Party, speed = 340f)
            }
        }
        fallen = (fallen + seconds).coerceAtMost(1f)
    }

    private fun watchTheSheds() {
        val his = battle.neighbour.life / battle.neighbour.mostLife
        val yours = battle.you.life / battle.you.mostLife
        when {
            battle.loser != null -> return
            his < LAST -> say(GnomeLine.HIS_LAST)
            his < HALF -> say(GnomeLine.HIS_HALF)
            yours < HALF -> say(GnomeLine.YOUR_HALF)
            battle.crumbling -> say(GnomeLine.CRUMBLING)
        }
    }

    // He says each thing once.
    private fun say(next: GnomeLine) {
        if (said.add(next)) line = next
    }

    private fun speak(look: Float) {
        val next = line ?: return
        line = null
        floating.say(
            text = words.line(next),
            at = Offset(x = look, y = 96f),
            colour = HisColour,
            size = 17f,
            life = 2.4f,
        )
    }

    private fun shout(text: String, look: Float, colour: Color) = floating.say(
        text = text,
        at = Offset(x = look, y = 176f),
        colour = colour,
        size = 34f,
        life = 1.5f,
    )

    private fun middle(fighter: Fighter) =
        Offset(x = place(fighter), y = Garden.GROUND - 26 + motion(fighter).depth)

    // Somebody who has just come out has not been drawn anywhere yet.
    private fun place(fighter: Fighter): Float {
        val at = motion(fighter).at
        return if (at.isNaN()) fighter.at else at
    }
}
