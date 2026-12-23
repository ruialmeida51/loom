package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.domain.run.stepped
import com.eyther.lumbridge.games.catrunner.domain.run.under
import kotlinx.coroutines.flow.firstOrNull

/** Looks ahead with the cat's own rules and jumps at the last moment that is safe. */
internal class CarefulBot(private val run: RoofRun) {
    private var release = 0f

    fun step() {
        val cat = run.cat
        if (cat.onRoof && !cat.held && !isSafe(cat, hold = null, more = 0)) {
            val hold = Holds.firstOrNull { isSafe(cat, hold = it, more = 2) }
            if (hold != null) {
                run.onPress()
                release = hold
            }
        }
        run.advance(RunTuning.STEP)
        if (!run.cat.held) return
        release -= RunTuning.STEP
        if (release <= 0) run.onRelease()
    }

    // Stays on the roof for a while when it does not jump. A jump has to land, and leave a way on.
    private fun isSafe(start: CatDomain, hold: Float?, more: Int): Boolean {
        var cat = start.copy(secondJump = false)
        if (hold != null) cat = cat.copy(held = true, wants = RunTuning.EARLY_JUMP)
        var seconds = 0f
        while (seconds < if (hold == null) LOOKS_AHEAD else LONGEST) {
            cat = cat.stepped(speed = run.speed, roofs = run.roofs).copy(secondJump = false)
            seconds += RunTuning.STEP
            if (hold != null && seconds >= hold) cat = cat.copy(held = false, holdLeft = 0f)
            if (isHit(cat)) return false
            if (hold == null && !cat.onRoof) return false
            if (hold != null && cat.onRoof) return more == 0 || hasWayOn(cat, more - 1)
        }
        return hold == null
    }

    private fun hasWayOn(cat: CatDomain, more: Int): Boolean =
        isSafe(cat, hold = null, more = 0) || Holds.any { isSafe(cat, hold = it, more = more) }

    private fun isHit(cat: CatDomain): Boolean {
        val roof = run.roofs.under(cat.x) ?: return false
        return roof.obstacles.any { obstacle ->
            val over = cat.x + REACH > obstacle.x &&
                cat.x - REACH < obstacle.x + obstacle.kind.width
            !obstacle.gone && over && cat.y > roof.y - obstacle.kind.height
        }
    }

    private companion object {
        val Holds = listOf(0f, 0.06f, 0.12f, 0.18f, 0.26f)
        const val LOOKS_AHEAD = 0.12f
        const val LONGEST = 2f
        const val REACH = 17f
    }
}
