package com.eyther.lumbridge.games.shedwar.domain.battle

import com.eyther.lumbridge.games.shedwar.domain.ShedTuning
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import kotlin.math.abs
import kotlin.math.roundToInt

/** Who hits whom, and how hard. */
internal class ShedHits(private val news: MutableList<ShedNews>) {
    fun shootTurrets(own: ShedSide, others: ShedSide, seconds: Float) {
        own.turrets.forEachIndexed { place, turret ->
            turret.untilShot -= seconds
            if (turret.untilShot > 0) return@forEachIndexed
            val target = others.everybody
                .filter { it.standing && abs(it.at - own.door) < ShedTuning.TURRET_RANGE }
                .minByOrNull { abs(it.at - own.door) } ?: return@forEachIndexed
            turret.untilShot = ShedTuning.TURRET_SECONDS
            news += ShedNews.TurretShot(side = own.side, place = place, target = target)
            strike(fighter = target, damage = turret.hit)
        }
    }

    fun swing(fighter: Fighter, own: ShedSide, others: ShedSide, seconds: Float) {
        fighter.untilHit -= seconds * if (own.hurrying) ShedTuning.TURBO else 1f
        if (fighter.untilHit > 0 || fighter.frightened || !fighter.standing) return
        val near = others.everybody
            .filter { it.standing && fighter.distance(it) in -ShedTuning.GAP..fighter.range }
            .sortedBy { fighter.distance(it) }
            .take(if (fighter.kind.role == RoleDomain.BIG) ShedTuning.BIG_HITS else 1)
        val atShed = abs(others.door - fighter.at) <= fighter.range
        if (near.isEmpty() && !atShed) return
        fighter.untilHit = fighter.rest
        news += ShedNews.Swung(fighter = fighter, target = near.firstOrNull())
        for (foe in near) {
            strike(fighter = foe, damage = fighter.hit * advantage(fighter = fighter, foe = foe))
        }
        if (near.isEmpty()) {
            val damage = fighter.hit
            others.life = (others.life - damage).coerceAtLeast(0f)
            news += ShedNews.ShedStruck(side = others.side, damage = damage.roundToInt())
        }
    }

    fun strike(fighter: Fighter, damage: Float) {
        fighter.life = (fighter.life - damage).coerceAtLeast(0f)
        news += ShedNews.Struck(fighter = fighter, damage = damage.roundToInt())
    }

    private fun advantage(fighter: Fighter, foe: Fighter): Float {
        val good = when (fighter.kind.role) {
            RoleDomain.QUICK -> foe.kind.role == RoleDomain.FAR
            RoleDomain.FAR -> foe.kind.role == RoleDomain.BIG
            RoleDomain.BIG -> foe.kind.role == RoleDomain.QUICK
        }
        return if (good) ShedTuning.GOOD_AGAINST else 1f
    }
}
