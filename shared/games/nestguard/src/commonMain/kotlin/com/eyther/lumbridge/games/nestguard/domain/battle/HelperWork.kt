package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.HelperTuning
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.pow

private const val KICK_FADES = 5f
private const val SLOW_SECONDS = 1.3f

// A light that never goes out is renewed on every step.
private const val GLOW_SECONDS = 0.25f
private const val WORTH_A_NUMBER = 80f

/** What every helper does with its go. */
internal class HelperWork(private val board: NestBoard) {

    fun onStep(seconds: Float) {
        for (helper in board.helpers) {
            helper.kick = (helper.kick - seconds * KICK_FADES).coerceAtLeast(0f)
            helper.doorstop?.let { doorstop -> mend(doorstop = doorstop, seconds = seconds) }
            if (helper.asleep) {
                helper.asleepFor -= seconds
                helper.rain = null
                continue
            }
            if (helper.helper == HelperDomain.WICK) shine(helper)
            when (helper.way) {
                WayDomain.LIGHTHOUSE -> turnBeam(helper = helper, seconds = seconds)
                WayDomain.NIGHT_LIGHT -> glow(helper = helper, seconds = seconds)
                else -> takeTurns(helper = helper, seconds = seconds)
            }
        }
    }

    /** Where a doorstop goes for a helper that stands [at], on every way that passes there. */
    fun doorstop(at: BoardSpot): NestDoorstop {
        val nearest = board.map.onPath(at)
        val along = board.map.routes.mapNotNull { route ->
            route.closestTo(spot = nearest, reach = SAME_PATH)?.let { route to it }
        }
        return NestDoorstop(
            at = nearest,
            along = along.toMap(),
            fullStrength = HelperTuning.DOORSTOP_STRENGTH,
        )
    }

    private fun mend(doorstop: NestDoorstop, seconds: Float) {
        if (doorstop.up) return
        doorstop.backIn -= seconds
        if (doorstop.up) doorstop.strength = doorstop.fullStrength
    }

    private fun takeTurns(helper: NestHelper, seconds: Float) {
        helper.wait -= seconds * hurry(helper)
        if (helper.wait > 0) return
        val targets = targets(helper)
        if (targets.isEmpty()) {
            helper.wait = 0f
            helper.rain = null
            return
        }
        helper.wait += helper.stats.every
        when (helper.helper) {
            HelperDomain.MOSS -> prick(helper = helper, targets = targets)
            HelperDomain.PIP -> pour(helper = helper, target = targets.first())
            HelperDomain.WICK -> light(helper = helper, targets = targets)
            HelperDomain.BRAM -> sweep(helper = helper, targets = targets)
        }
    }

    private fun hurry(helper: NestHelper): Float {
        val lit = board.helpers.any { other ->
            other.way == WayDomain.NIGHT_LIGHT &&
                !other.asleep &&
                other.at.distanceTo(helper.at) <= other.stats.reach
        }
        return if (lit) HelperTuning.NIGHT_LIGHT_HURRY else 1f
    }

    // Whoever is closest to the prize goes first. The big thorn picks the toughest instead.
    private fun targets(helper: NestHelper): List<NestFoe> {
        val seen = board.near(at = helper.at, reach = helper.stats.reach).filter { foe ->
            !foe.hidden && foe.distance > 0 && (helper.reachesFlying || !foe.dust.flying)
        }
        if (helper.way == WayDomain.BIG_THORN) return listOfNotNull(seen.maxByOrNull { it.health })
        return seen.sortedBy { it.left }.take(helper.stats.targets)
    }

    private fun prick(helper: NestHelper, targets: List<NestFoe>) {
        helper.kick = 1f
        for (foe in targets) {
            board.effects += NestEffect.Spine(
                from = helper.at,
                to = foe.at,
                big = helper.way == WayDomain.BIG_THORN,
            )
            hit(helper = helper, foe = foe)
        }
    }

    private fun pour(helper: NestHelper, target: NestFoe) {
        val raining = helper.way == WayDomain.TEA_RAIN
        if (raining) {
            helper.rain = target.at
            helper.kick = maxOf(helper.kick, DRIZZLE)
        } else {
            helper.kick = 1f
            board.effects += NestEffect.Steam(
                from = helper.at,
                at = target.at,
                radius = helper.stats.splash,
                big = helper.way == WayDomain.PRESSURE,
            )
        }
        for (foe in board.near(at = target.at, reach = helper.stats.splash)) {
            if (foe.dust.flying && !helper.reachesFlying) continue
            hit(helper = helper, foe = foe)
            if (helper.stats.stun > 0) board.stun(foe = foe, seconds = helper.stats.stun)
        }
    }

    private fun light(helper: NestHelper, targets: List<NestFoe>) {
        helper.kick = 1f
        for (foe in targets) {
            board.effects += NestEffect.Beam(from = helper.at, to = foe.at)
            hit(helper = helper, foe = foe)
            board.slow(foe = foe, slow = helper.stats.slow, seconds = SLOW_SECONDS)
        }
    }

    private fun sweep(helper: NestHelper, targets: List<NestFoe>) {
        helper.kick = 1f
        if (helper.way != WayDomain.WHIRL) {
            board.effects += NestEffect.Sweep(from = helper.at, radius = helper.stats.reach)
        }
        for (foe in targets) {
            hit(helper = helper, foe = foe)
            push(foe = foe, push = helper.stats.push)
        }
    }

    private fun push(foe: NestFoe, push: Float) {
        val tired = HelperTuning.PUSHED_AGAIN.pow(foe.pushes).coerceAtLeast(HelperTuning.LEAST_PUSH)
        val part = if (foe.dust.boss) tired * BOSS_PUSH else tired
        foe.pushes++
        foe.distance = (foe.distance - push * part).coerceAtLeast(0f)
        foe.at = foe.route.at(foe.distance)
    }

    private fun shine(helper: NestHelper) {
        for (foe in board.near(at = helper.at, reach = helper.stats.reach)) {
            if (foe.dust.hiding) foe.shownFor = maxOf(foe.shownFor, GLOW_SECONDS)
        }
    }

    private fun glow(helper: NestHelper, seconds: Float) {
        for (foe in board.near(at = helper.at, reach = helper.stats.reach)) {
            board.slow(foe = foe, slow = helper.stats.slow, seconds = GLOW_SECONDS)
            foe.health -= helper.stats.damage * seconds
        }
    }

    private fun turnBeam(helper: NestHelper, seconds: Float) {
        val turn = HelperTuning.BEAM_TURN * hurry(helper)
        helper.angle = (helper.angle + turn * seconds).mod(FULL_TURN)
        for (foe in board.near(at = helper.at, reach = helper.stats.reach)) {
            val towards = atan2(foe.at.y - helper.at.y, foe.at.x - helper.at.x)
            if (apart(towards, helper.angle) > HelperTuning.BEAM_HALF) continue
            // The beam takes this long to pass, so all of it together is one full hit.
            val part = turn * seconds / (HelperTuning.BEAM_HALF * 2)
            if (foe.dust.hiding) foe.shownFor = maxOf(foe.shownFor, SLOW_SECONDS)
            board.hit(foe = foe, damage = helper.stats.damage * part, touch = helper.touch)
        }
    }

    private fun apart(first: Float, second: Float): Float {
        val turn = (first - second).mod(FULL_TURN)
        return abs(if (turn > FULL_TURN / 2) turn - FULL_TURN else turn)
    }

    private fun hit(helper: NestHelper, foe: NestFoe) {
        val damage = helper.stats.damage
        board.hit(
            foe = foe,
            damage = damage,
            touch = helper.touch,
            piercing = helper.piercing,
        )
        if (damage >= WORTH_A_NUMBER) {
            board.effects += NestEffect.Hit(at = foe.at, damage = damage.toInt())
        }
    }

    private companion object {
        const val FULL_TURN = 2 * PI.toFloat()
        const val SAME_PATH = 5f
        const val DRIZZLE = 0.35f
        const val BOSS_PUSH = 0.25f
    }
}
