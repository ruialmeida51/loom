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

    // One way to get there, with the most secrets of all it tried.
    var wayHome = Way()
        private set

    fun explore() {
        val run = EscapeRun(level)
        run.onPress()
        val waiting = ArrayDeque(listOf(Tried(run, Way(inputs = listOf(0 to PRESS)))))
        while (run.phase != RunPhaseDomain.RUNNING) waiting.first().step()
        val seen = mutableSetOf<String>()
        while (waiting.isNotEmpty()) {
            val here = waiting.removeLast()
            if (!seen.add(here.run.place())) continue
            furthest = maxOf(furthest, here.run.cat.x)
            for (next in here.nexts()) {
                secrets += next.run.secrets
                if (next.run.phase == RunPhaseDomain.RUNNING) waiting += next else getHome(next)
            }
        }
    }

    private fun getHome(tried: Tried) {
        val way = tried.way.copy(secrets = tried.run.secrets.size)
        if (!finished || way.secrets > wayHome.secrets) wayHome = way
        finished = true
    }

    private fun EscapeRun.place(): String {
        val x = (cat.x / 2).toInt()
        return "$x ${cat.onFeet} ${cat.height.toInt()} ${cat.ledge != null}"
    }

    private fun Tried.nexts(): List<Tried> {
        if (!run.cat.onFeet) return inTheAir.mapNotNull { copy().after(it) }
        val later = copy()
        repeat(times = 4) { later.step() }
        val walked = when {
            later.run.isInTrouble -> emptyList()
            later.run.phase == RunPhaseDomain.RUNNING && !later.run.cat.onFeet ->
                inTheAir.mapNotNull { later.copy().after(it) }
            else -> listOf(later)
        }
        return walked + fromTheRoof.mapNotNull { move -> copy().after(move) }
    }

    private val EscapeRun.isInTrouble: Boolean
        get() = phase == RunPhaseDomain.LOST || chaser.close > 0 || cat.safe > 0

    /** Until the cat is on its feet again, or is thrown up. Null when it hurt itself. */
    private fun Tried.after(move: Move): Tried? {
        var seconds = 0f
        val waiting = ArrayDeque(move.inputs.toList())
        while (seconds < LONGEST_MOVE) {
            while (waiting.isNotEmpty() && seconds >= waiting.first().first) {
                give(waiting.removeFirst().second)
            }
            step()
            seconds += FeelTuning.STEP
            val thrown = run.takeNews().any { news ->
                news is EscapeNewsDomain.ThrownUp || news is EscapeNewsDomain.PigeonLandedOn
            }
            val onFeet = run.cat.onFeet
            val rests = waiting.isEmpty() && onFeet && run.cat.sliding <= 0 && seconds > .1f
            when {
                run.isInTrouble -> return null
                run.phase != RunPhaseDomain.RUNNING || rests || thrown && !onFeet -> return this
            }
        }
        return null
    }

    /** @param inputs what was done, and after how many steps of the run. */
    data class Way(
        val inputs: List<Pair<Int, Char>> = emptyList(),
        val steps: Int = 0,
        val secrets: Int = 0,
    )

    private class Tried(val run: EscapeRun, var way: Way) {
        fun copy() = Tried(run = run.copy(), way = way)

        fun step() {
            run.step()
            way = way.copy(steps = way.steps + 1)
        }

        fun give(input: Char) {
            run.give(input)
            way = way.copy(inputs = way.inputs + (way.steps to input))
        }
    }
}

internal fun EscapeRun.give(input: Char) = when (input) {
    PRESS -> onPress()
    LET_GO -> onRelease()
    else -> onSwipeDown()
}
