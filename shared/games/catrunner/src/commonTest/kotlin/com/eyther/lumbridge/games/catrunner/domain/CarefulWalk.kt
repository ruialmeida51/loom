package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofBuilder
import com.eyther.lumbridge.games.catrunner.domain.run.speedAt
import com.eyther.lumbridge.games.catrunner.domain.run.stepped
import com.eyther.lumbridge.games.catrunner.domain.run.under

/**
 * Walks the roofs of one seed with nothing to help it: no power and no jump in the air. It looks
 * ahead with the cat's own rules and jumps at the last moment that is safe.
 */
internal class CarefulWalk(seed: Int, place: PlaceDomain) {
    private val builder = RoofBuilder(seed = seed, place = place)
    private val roofs = mutableListOf(builder.first().roof)
    private var cat = CatDomain(airJumps = 0, mostAirJumps = 0)
    private var release = 0f
    private var seconds = 0f

    val metres: Float get() = cat.x / RunTuning.METRE

    /** One step on. False when it was caught or fell. */
    fun step(): Boolean {
        while (roofs.last().end < cat.x + BUILT_AHEAD) roofs += builder.next(roofs.last()).roof
        while (roofs[1].x < cat.x - KEPT_BEHIND) roofs.removeAt(0)
        if (cat.onRoof && !cat.held && !isSafe(cat, hold = null, more = 0)) {
            val hold = Holds.firstOrNull { hold ->
                // Nobody lets go at exactly the right moment.
                isSafe(cat, hold = hold, more = 2) &&
                    isSafe(cat, hold = hold - OFF, more = 0) &&
                    isSafe(cat, hold = hold + OFF, more = 0)
            }
            if (hold != null) {
                cat = cat.copy(held = true, wants = RunTuning.EARLY_JUMP)
                release = hold
            }
        }
        seconds += RunTuning.STEP
        cat = cat.stepped(speed = speedAt(cat.x), roofs = roofs, seconds = seconds)
        if (cat.held) {
            release -= RunTuning.STEP
            if (release <= 0) cat = cat.copy(held = false)
        }
        return !isHit(cat) && cat.y < DEEP
    }

    fun whereItIs(): String {
        val roof = roofs.under(cat.x) ?: roofs.first { it.x > cat.x }
        val things = roof.obstacles.map { "${it.kind} ${(it.x - roof.x).toInt()}" }
        val from = (cat.x - roof.x).toInt()
        return "${metres.toInt()} m, $from into ${roof.kind} of ${roof.width}: $things"
    }

    // Stays on the roof for a while when it does not jump. A jump has to land, and leave a way on.
    private fun isSafe(start: CatDomain, hold: Float?, more: Int, at: Float = seconds): Boolean {
        var cat = start
        if (hold != null) cat = cat.copy(held = true, wants = RunTuning.EARLY_JUMP)
        val speed = speedAt(start.x)
        var passed = 0f
        while (passed < if (hold == null) LOOKS_AHEAD else LONGEST) {
            passed += RunTuning.STEP
            cat = cat.stepped(speed = speed, roofs = roofs, seconds = at + passed)
            if (hold != null && passed >= hold) cat = cat.copy(held = false)
            if (isHit(cat) || cat.y > DEEP) return false
            if (hold == null && !cat.onRoof) return false
            if (hold != null && cat.onRoof) {
                return more == 0 || hasWayOn(cat, more - 1, at + passed)
            }
        }
        return hold == null
    }

    private fun hasWayOn(cat: CatDomain, more: Int, at: Float): Boolean =
        isSafe(cat, hold = null, more = 0, at) || Holds.any { isSafe(cat, hold = it, more, at) }

    private fun isHit(cat: CatDomain): Boolean {
        val roof: RoofDomain = roofs.under(cat.x) ?: return false
        return roof.obstacles.any { it.kind.hurts && it.isHitBy(cat = cat, floor = roof.y) }
    }

    private companion object {
        val Holds = listOf(0f, 0.05f, 0.1f, 0.15f, 0.2f, 0.4f)
        const val OFF = 0.02f
        const val LOOKS_AHEAD = 0.12f
        const val LONGEST = 7f
        const val DEEP = 330f
        const val BUILT_AHEAD = 2_400f
        const val KEPT_BEHIND = 100f
    }
}
