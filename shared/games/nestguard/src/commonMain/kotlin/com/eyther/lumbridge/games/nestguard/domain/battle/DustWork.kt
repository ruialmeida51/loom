package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.DustTuning
import com.eyther.lumbridge.games.nestguard.domain.HelperTuning
import com.eyther.lumbridge.games.nestguard.domain.PowerTuning
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import kotlin.math.abs
import kotlin.math.sqrt

/** What the dust does: it walks, and some of it has a trick. */
internal class DustWork(private val board: NestBoard) {

    fun onStep(seconds: Float) {
        for (foe in board.foes) {
            foe.age += seconds
            foe.flash -= seconds
            foe.shownFor -= seconds
            foe.slowFor -= seconds
            doTrick(foe = foe, seconds = seconds)
            move(foe = foe, seconds = seconds)
        }
    }

    /** What is left of a bundle when it falls apart. */
    fun leftovers(foe: NestFoe): List<NestFoe> {
        if (foe.dust != DustDomain.BUNDLE) return emptyList()
        return List(DustTuning.CRUMBS_IN_A_BUNDLE) { index ->
            crumb(from = foe, behind = (index - 1) * CRUMBS_APART)
        }
    }

    private fun move(foe: NestFoe, seconds: Float) {
        if (foe.stunnedFor > 0) {
            foe.stunnedFor -= seconds
            return
        }
        val speed = foe.stats.speed * hurry(foe)
        if (foe.scaredFor > 0) {
            foe.scaredFor -= seconds
            put(foe = foe, distance = foe.distance - speed * PowerTuning.SCARED_SPEED * seconds)
            return
        }
        val next = foe.distance + speed * slowness(foe) * seconds
        val doorstop = doorstopBefore(foe = foe, next = next)
        if (doorstop == null) {
            put(foe = foe, distance = next)
        } else {
            wearDown(doorstop = doorstop, foe = foe, seconds = seconds)
        }
    }

    // What has been here for ages gets impatient, so nothing can go on forever.
    private fun hurry(foe: NestFoe): Float {
        val waited = (foe.age - DustTuning.PATIENCE_SECONDS).coerceAtLeast(0f)
        val dash = foe.dust == DustDomain.LEFT_SOCK && foe.trickFor > 0
        return (1 + waited * DustTuning.HURRY_PER_SECOND) * if (dash) DustTuning.DASH_SPEED else 1f
    }

    private fun slowness(foe: NestFoe): Float {
        if (!foe.dust.flying && foe.trickFor <= 0) {
            val sticky = board.puddles.any { it.at.distanceTo(foe.at) <= it.radius }
            if (sticky) board.slow(foe = foe, slow = PowerTuning.HONEY_SLOW, seconds = 0.1f)
        }
        return if (foe.slowFor > 0) foe.slow else 1f
    }

    private fun put(foe: NestFoe, distance: Float) {
        foe.distance = distance.coerceIn(0f, foe.route.length)
        foe.at = foe.route.at(foe.distance)
    }

    private fun doorstopBefore(foe: NestFoe, next: Float): NestDoorstop? {
        if (foe.dust.flying || foe.heldFor >= HelperTuning.LONGEST_HELD) return null
        return board.helpers.firstNotNullOfOrNull { helper ->
            val doorstop = helper.doorstop
            val along = doorstop?.along?.get(foe.route)
            if (along == null || !doorstop.up) return@firstNotNullOfOrNull null
            val stop = along - foe.stats.size - abs(foe.side) * QUEUE_DEPTH
            if (next >= stop && foe.distance < along) doorstop else null
        }
    }

    private fun wearDown(doorstop: NestDoorstop, foe: NestFoe, seconds: Float) {
        foe.heldFor += seconds
        foe.health -= HelperTuning.DOORSTOP_PRICKS * seconds
        doorstop.strength -= foe.stats.bite * sqrt(foe.toughness) * seconds
        if (doorstop.strength > 0) return
        doorstop.backIn = HelperTuning.DOORSTOP_SECONDS
        board.effects += NestEffect.DoorstopBroke(doorstop.at)
    }

    private fun doTrick(foe: NestFoe, seconds: Float) {
        foe.trickFor -= seconds
        foe.trickIn -= seconds
        when (foe.dust) {
            DustDomain.NURSE -> if (foe.trickIn <= 0) patchUp(foe)
            DustDomain.BIG_BUN -> shed(foe)
            DustDomain.LEFT_SOCK -> if (foe.trickIn <= 0) dash(foe)
            DustDomain.DUKE -> if (foe.trickIn <= 0) yawn(foe)
            DustDomain.BUNNY, DustDomain.CRUMB, DustDomain.SOCK, DustDomain.BUNDLE,
            DustDomain.CLUMP, DustDomain.MOTH, DustDomain.SNEAK -> Unit
        }
    }

    private fun patchUp(nurse: NestFoe) {
        nurse.trickIn = DustTuning.NURSE_EVERY
        val hurt = board.near(at = nurse.at, reach = DustTuning.NURSE_REACH).filter { foe ->
            foe !== nurse && !foe.dust.boss && foe.health < foe.fullHealth
        }
        for (foe in hurt) {
            foe.health += foe.fullHealth * DustTuning.NURSE_PART
            foe.health = foe.health.coerceAtMost(foe.fullHealth)
            board.effects += NestEffect.Patched(foe.at)
        }
    }

    private fun shed(foe: NestFoe) {
        val lost = 1 - foe.health / foe.fullHealth
        if (foe.gone || lost < (foe.shed + 1) * DustTuning.SHED_PART) return
        foe.shed++
        board.effects += NestEffect.BossTrick(dust = foe.dust, at = foe.at)
        repeat(DustTuning.SHED_CRUMBS) { index ->
            fallen += crumb(from = foe, behind = (index - 2) * CRUMBS_APART)
        }
    }

    private fun dash(foe: NestFoe) {
        foe.trickIn = DustTuning.DASH_EVERY
        foe.trickFor = DustTuning.DASH_SECONDS
        foe.slowFor = 0f
        board.effects += NestEffect.BossTrick(dust = foe.dust, at = foe.at)
    }

    private fun yawn(foe: NestFoe) {
        foe.trickIn = DustTuning.YAWN_EVERY
        foe.trickFor = YAWN_SECONDS
        board.effects += NestEffect.BossTrick(dust = foe.dust, at = foe.at)
        board.helpers
            .filter { !it.asleep && it.at.distanceTo(foe.at) <= DustTuning.YAWN_REACH }
            .sortedBy { it.at.distanceTo(foe.at) }
            .take(DustTuning.YAWN_HELPERS)
            .forEach { it.asleepFor = DustTuning.SLEEP_SECONDS }
    }

    private fun crumb(from: NestFoe, behind: Float) = NestFoe(
        dust = DustDomain.CRUMB,
        stats = DustTuning.stats(DustDomain.CRUMB),
        route = from.route,
        wave = from.wave,
        toughness = from.toughness,
        side = board.dice.between(from = -MOST_ASIDE, to = MOST_ASIDE),
        distance = (from.distance - behind).coerceIn(0f, from.route.length - 1),
    )

    // Dropped while everyone is being walked through, so they join in afterwards.
    private val fallen = mutableListOf<NestFoe>()

    fun takeFallen(): List<NestFoe> = fallen.toList().also { fallen.clear() }

    companion object {
        const val MOST_ASIDE = 9f
        private const val CRUMBS_APART = 7f
        private const val QUEUE_DEPTH = 2.4f
        private const val YAWN_SECONDS = 1.2f
    }
}
