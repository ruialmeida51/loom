package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun

private const val PRESS = 'p'
private const val LET_GO = 'r'
private const val SWIPE = 's'
private const val LONGEST_MOVE = 6f

private class Move(val name: String, vararg val inputs: Pair<Float, Char>)

private val fromTheRoof = listOf(
    Move("tap", 0f to PRESS, .05f to LET_GO),
    Move("half", 0f to PRESS, .2f to LET_GO),
    Move("hold", 0f to PRESS, .46f to LET_GO),
    Move("slide", 0f to PRESS, .07f to SWIPE, .15f to LET_GO),
) + listOf(.15f, .25f, .35f, .45f, .55f).map { at ->
    Move("dash", 0f to PRESS, at - .04f to LET_GO, at to PRESS, at + .1f to LET_GO)
} + listOf(.2f, .35f, .5f).map { at ->
    Move("slam", 0f to PRESS, at - .04f to LET_GO, at to PRESS, at + .05f to SWIPE, at + .1f to LET_GO)
}

private val inTheAir = listOf(Move("walk")) +
    List(18) { .04f + it * .05f }.map { at ->
        Move("dash", at to PRESS, at + .15f to LET_GO)
    } +
    listOf(.1f, .3f, .5f, .7f).map { at -> Move("slam", at to SWIPE, at + .05f to LET_GO) }

/** Tries every move from everywhere it gets to, without ever touching anything that hurts. */
internal class LevelExplorer(private val level: LevelDomain) {
    val secrets = mutableSetOf<Int>()
    var finished = false
        private set

    // How far the cat gets when it cannot be finished.
    var furthest = 0f
        private set

    // The roofs from which each move goes well, two pixels apart.
    private val worksFrom = mutableMapOf<String, MutableSet<Int>>()

    fun explore() {
        val run = EscapeRun(level)
        run.onPress()
        while (run.phase != RunPhaseDomain.RUNNING) run.step()
        val waiting = ArrayDeque(listOf(run))
        val seen = mutableSetOf<String>()
        while (waiting.isNotEmpty()) {
            val here = waiting.removeLast()
            if (!seen.add(here.place())) continue
            furthest = maxOf(furthest, here.cat.x)
            for (next in here.nexts()) {
                secrets += next.secrets
                if (next.phase == RunPhaseDomain.RUNNING) waiting += next else finished = true
            }
        }
    }

    private fun EscapeRun.place(): String {
        val x = (cat.x / 2).toInt()
        return "$x ${cat.onFeet} ${cat.height.toInt()} ${cat.ledge != null}"
    }

    private fun EscapeRun.nexts(): List<EscapeRun> {
        if (!cat.onFeet) return inTheAir.mapNotNull { copy().after(it) }
        val later = copy()
        repeat(times = 4) { later.step() }
        val walked = when {
            later.isInTrouble -> emptyList()
            later.phase == RunPhaseDomain.RUNNING && !later.cat.onFeet ->
                inTheAir.mapNotNull { later.copy().after(it) }
            else -> listOf(later)
        }
        return walked + fromTheRoof.mapNotNull { move ->
            copy().after(move)?.also {
                worksFrom.getOrPut(move.name, ::mutableSetOf) += (cat.x / 2).toInt()
            }
        }
    }

    private val EscapeRun.isInTrouble: Boolean
        get() = phase == RunPhaseDomain.LOST || chaser.close > 0

    /** Until the cat is on its feet again, or is thrown up. Null when it hurt itself. */
    private fun EscapeRun.after(move: Move): EscapeRun? {
        var seconds = 0f
        val waiting = ArrayDeque(move.inputs.toList())
        while (seconds < LONGEST_MOVE) {
            while (waiting.isNotEmpty() && seconds >= waiting.first().first) {
                when (waiting.removeFirst().second) {
                    PRESS -> onPress()
                    LET_GO -> onRelease()
                    SWIPE -> onSwipeDown()
                }
            }
            step()
            seconds += FeelTuning.STEP
            val thrown = takeNews().any { news ->
                news is EscapeNewsDomain.ThrownUp || news is EscapeNewsDomain.PigeonLandedOn
            }
            val rests = waiting.isEmpty() && cat.onFeet && cat.sliding <= 0 && seconds > .1f
            when {
                isInTrouble -> return null
                phase != RunPhaseDomain.RUNNING || rests || thrown && !cat.onFeet -> return this
            }
        }
        return null
    }
}
