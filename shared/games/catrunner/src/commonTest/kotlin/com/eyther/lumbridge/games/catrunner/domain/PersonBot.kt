package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.domain.run.under
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlinx.coroutines.flow.firstOrNull

/**
 * Somebody who reacts late and holds for as long as it feels right.
 *
 * @param misses how often a jump is forgotten.
 * @param late how far off a jump can be, in seconds.
 */
internal class PersonBot(
    private val run: RoofRun,
    seed: Int,
    private val misses: Float,
    private val late: Float,
) {
    private val dice = Dice(seed)
    private var jumpIn: Float? = null
    private var forgets = false
    private var hold = 0f

    fun step() {
        val cat = run.cat
        if (cat.onRoof && jumpIn == null) plan(cat)
        val wait = jumpIn
        if (wait != null) {
            jumpIn = wait - RunTuning.STEP
            if (wait <= RunTuning.STEP) {
                if (!forgets) run.onPress()
                jumpIn = null
            }
        }
        val missedTheRoof = !cat.onRoof && cat.fall > 420 && cat.secondJump &&
            run.roofs.under(cat.x + 8) == null
        if (missedTheRoof && dice.chance(0.12f)) {
            run.onPress()
            hold = 0.15f
        }
        run.advance(RunTuning.STEP)
        if (!run.cat.held) return
        hold -= RunTuning.STEP
        if (hold <= 0) run.onRelease()
    }

    private fun plan(cat: CatDomain) {
        val roof = run.roofs.under(cat.x) ?: return
        val edge = roof.end - cat.x - 22
        val next = roof.obstacles.firstOrNull { !it.gone && it.x > cat.x - 10 }
        val obstacle = next?.let { it.x - cat.x - 20 } ?: Float.MAX_VALUE
        val away = minOf(edge, obstacle)
        val lead = run.speed * if (obstacle < edge) 0.12f else 0.05f
        if (away >= lead + run.speed * 0.12f) return
        forgets = dice.chance(misses)
        val off = if (forgets) FORGOTTEN_FOR else dice.between(from = -late, to = late)
        jumpIn = (away - lead) / run.speed + off
        val gap = run.roofs[run.roofs.indexOf(roof) + 1].x - roof.end
        hold = when {
            obstacle < edge -> dice.between(from = 0.1f, to = 0.2f)
            gap > run.speed * 0.38f -> 0.26f
            else -> 0.12f
        }
    }

    private companion object {
        const val FORGOTTEN_FOR = 0.6f
    }
}
