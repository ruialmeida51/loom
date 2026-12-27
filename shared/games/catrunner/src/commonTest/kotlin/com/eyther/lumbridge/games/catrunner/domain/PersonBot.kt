package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.domain.run.under
import com.eyther.lumbridge.games.common.domain.chance.Dice

/**
 * Somebody who reacts late and holds for as long as it feels right.
 *
 * @param misses how often a jump is forgotten, and how often one is made into the washing.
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
    private var washing: Float? = null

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
        val missedTheRoof = !cat.onRoof && cat.fall > 420 && cat.airJumps > 0 &&
            run.roofs.under(cat.x + 8) == null
        if (missedTheRoof && dice.chance(0.12f)) {
            run.onPress()
            hold = 0.15f
        }
        advance()
    }

    private fun advance() {
        run.advance(RunTuning.STEP)
        if (!run.cat.held) return
        hold -= RunTuning.STEP
        if (hold <= 0) run.onRelease()
    }

    private fun plan(cat: CatDomain) {
        val roof = run.roofs.under(cat.x) ?: return
        meetWashing(cat, roof)
        val edge = roof.end - cat.x - 22
        val next = roof.obstacles.firstOrNull {
            it.kind.hurts && !it.gone && it.x > cat.x - 10 &&
                it.kind != ObstacleKindDomain.WASHING
        }
        val obstacle = next?.let { it.x - cat.x - 20 } ?: Float.MAX_VALUE
        val away = minOf(edge, obstacle)
        val speed = run.speed * (1 + cat.slide * PlaceTuning.ICE_FASTER)
        val lead = speed * if (obstacle < edge) 0.1f else 0.05f
        if (away >= lead + speed * 0.12f) return
        forgets = dice.chance(misses)
        val off = if (forgets) FORGOTTEN_FOR else dice.between(from = -late, to = late)
        jumpIn = (away - lead) / speed + off
        val after = run.roofs[run.roofs.indexOf(roof) + 1]
        val gap = after.x - roof.end
        hold = when {
            obstacle < edge -> dice.between(from = 0.14f, to = 0.24f)
            gap > run.speed * 0.45f || after.kind == RoofKindDomain.LIFT -> 0.4f
            else -> 0.16f
        }
    }

    // Now and then somebody jumps when they should not.
    private fun meetWashing(cat: CatDomain, roof: RoofDomain) {
        val next = roof.obstacles.firstOrNull {
            it.kind == ObstacleKindDomain.WASHING && it.x in cat.x..cat.x + SEES_WASHING
        } ?: return
        if (washing == next.x) return
        washing = next.x
        if (!dice.chance(misses * 2)) return
        jumpIn = 0f
        forgets = false
        hold = 0.1f
    }

    private companion object {
        const val FORGOTTEN_FOR = 0.6f
        const val SEES_WASHING = 60f
    }
}
