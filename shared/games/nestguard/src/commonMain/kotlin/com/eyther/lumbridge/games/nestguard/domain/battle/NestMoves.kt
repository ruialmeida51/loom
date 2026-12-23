package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroPowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TrickDomain
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sqrt

private const val KICK_FADE = 5f
private const val SPARE_CHARGE = 9f
private const val SPINES = 14
private const val STEAM_RADIUS = 40f
private const val BIG_STEAM_RADIUS = 34f
private const val BIG_SWEEP_RADIUS = 220f
private const val CLEAN_SWEEP_RADIUS = 200f

/** What each hero does, over and over, and now and then in a big way. */
internal class NestMoves(private val battle: NestBattle, private val dice: Dice) {
    private val rules get() = battle.rules

    fun onFrame(guardian: NestGuardian, seconds: Float, charging: Boolean) {
        val needed = rules.chargeNeeded(guardian.hero)
        guardian.kick = (guardian.kick - seconds * KICK_FADE).coerceAtLeast(0f)
        if (charging) {
            guardian.charge = (guardian.charge + seconds).coerceAtMost(needed + SPARE_CHARGE)
        }
        val worthIt = battle.foes.size > 2 || battle.foes.any(NestFoe::isBoss)
        if (guardian.charge >= needed + NestTuning.BIG_MOVE_WAIT && worthIt) {
            bigMove(guardian = guardian, tapped = false)
        }
        guardian.pause -= seconds
        if (guardian.pause > 0) return
        val power = rules.power(guardian.hero)
        val near = near(guardian = guardian, reach = power.reach)
        if (near.isEmpty()) return
        guardian.pause = power.pause
        guardian.kick = 1f
        guardian.goes++
        when (guardian.hero) {
            HeroDomain.PIP -> steam(guardian = guardian, power = power, near = near)
            HeroDomain.MOSS -> spines(guardian = guardian, power = power, near = near)
            HeroDomain.WICK -> light(guardian = guardian, power = power, near = near)
            HeroDomain.BRAM -> sweep(guardian = guardian, power = power, near = near)
        }
    }

    fun bigMove(guardian: NestGuardian, tapped: Boolean) {
        val strength = if (tapped) NestTuning.TAPPED_MOVE else 1f
        val damage = rules.power(guardian.hero).damage * strength
        guardian.charge = 0f
        guardian.kick = 1f
        battle.show(
            NestEffect.BigMove(hero = guardian.hero, at = guardian.middle, tapped = tapped),
        )
        when (guardian.hero) {
            HeroDomain.PIP -> boilOver(damage)
            HeroDomain.MOSS -> spineStorm(from = guardian.middle, damage = damage)
            HeroDomain.WICK -> lightsOn(damage = damage, strength = strength)
            HeroDomain.BRAM ->
                bigSweep(from = guardian.middle, damage = damage, strength = strength)
        }
    }

    /** What is left of a walking pace in Wick's light. */
    fun slowness(): Float {
        val warm = rules.knows(TrickDomain.WARM_GLOW)
        return (if (warm) 0.42f else 0.6f) * 0.88f.pow(rules.helpers(HelperDomain.GLOW))
    }

    fun slowed(foe: NestFoe, slowness: Float): Float {
        val shrugsItOff = foe.isBoss && !rules.knows(TrickDomain.SPOTLIGHT)
        return if (shrugsItOff) sqrt(slowness) else slowness
    }

    // The furthest along come first.
    private fun near(guardian: NestGuardian, reach: Float): List<NestFoe> {
        val middle = guardian.middle
        return battle.foes
            .filter { foe -> foe.health > 0 && apart(middle, spot(foe)) <= reach }
            .sortedByDescending(NestFoe::distance)
    }

    private fun steam(guardian: NestGuardian, power: HeroPowerDomain, near: List<NestFoe>) {
        val radius = STEAM_RADIUS * 1.25f.pow(rules.helpers(HelperDomain.STEAM)) *
            if (rules.knows(TrickDomain.ROLLING_BOIL)) 1.4f else 1f
        val second = rules.knows(TrickDomain.DOUBLE_SPOUT) && near.size > 1
        val aims = if (second) listOf(near.first(), near.last()) else listOf(near.first())
        val whistles = rules.knows(TrickDomain.WHISTLE) && guardian.goes % 3 == 0
        for (aim in aims.map(::spot)) {
            for (foe in battle.foes) {
                if (apart(aim, spot(foe)) >= radius) continue
                battle.hit(foe = foe, damage = power.damage, hero = guardian.hero)
                if (whistles) foe.stopped = 0.7f
                if (rules.knows(TrickDomain.SCALDING)) {
                    foe.burning = 3f
                    foe.burn = power.damage * 0.3
                }
            }
            battle.show(NestEffect.Steam(at = aim, radius = radius))
        }
    }

    private fun spines(guardian: NestGuardian, power: HeroPowerDomain, near: List<NestFoe>) {
        val extra = if (rules.knows(TrickDomain.TWO_SPINES)) 1 else 0
        for (foe in near.take(1 + extra + rules.helpers(HelperDomain.SPINE))) {
            battle.hit(foe = foe, damage = power.damage, hero = guardian.hero)
            if (rules.knows(TrickDomain.PRICKLY)) foe.marked = 2f
            battle.show(NestEffect.Spine(from = guardian.middle, to = spot(foe)))
        }
    }

    private fun light(guardian: NestGuardian, power: HeroPowerDomain, near: List<NestFoe>) {
        val lasts = if (rules.knows(TrickDomain.FAIRY_LIGHTS)) 2.8f else 1.4f
        for (foe in near.take(if (rules.knows(TrickDomain.WIDE_SHADE)) 6 else 3)) {
            battle.hit(foe = foe, damage = power.damage, hero = guardian.hero)
            foe.slowed = maxOf(foe.slowed, lasts)
        }
        battle.show(NestEffect.Beam(from = guardian.middle, to = spot(near.first())))
    }

    private fun sweep(guardian: NestGuardian, power: HeroPowerDomain, near: List<NestFoe>) {
        val everyone = rules.knows(TrickDomain.CLEAN_SWEEP) && guardian.goes % 5 == 0
        val distance = 1.4f.pow(rules.helpers(HelperDomain.PUSH)) *
            (if (rules.knows(TrickDomain.LONG_SWEEP)) 2 else 1) / battle.haste.pow(2)
        for (foe in if (everyone) battle.foes else near) {
            battle.hit(foe = foe, damage = power.damage, hero = guardian.hero)
            foe.swept = true
            battle.push(foe = foe, by = (if (foe.isBoss) 3 else 13) * distance)
        }
        battle.show(
            NestEffect.Sweep(
                from = guardian.middle,
                radius = if (everyone) CLEAN_SWEEP_RADIUS else power.reach,
            ),
        )
    }

    private fun boilOver(damage: Double) {
        val full = if (rules.knows(TrickDomain.FULL_KETTLE)) 2 else 1
        for (foe in battle.foes) {
            battle.hit(foe = foe, damage = damage * 3.2 * full, hero = HeroDomain.PIP)
            battle.show(NestEffect.Steam(at = spot(foe), radius = BIG_STEAM_RADIUS))
        }
    }

    private fun spineStorm(from: BoardSpot, damage: Double) {
        repeat(SPINES) { index ->
            val foe = dice.pick(battle.foes)
            battle.hit(foe = foe, damage = damage * 1.6, hero = HeroDomain.MOSS)
            battle.show(NestEffect.Spine(from = from, to = spot(foe), delay = index * 0.03f))
        }
    }

    private fun lightsOn(damage: Double, strength: Float) {
        val seconds = 4 * strength
        battle.lightUp(seconds)
        for (foe in battle.foes) {
            foe.slowed = maxOf(foe.slowed, seconds)
            battle.hit(foe = foe, damage = damage * 2, hero = HeroDomain.WICK)
        }
    }

    private fun bigSweep(from: BoardSpot, damage: Double, strength: Float) {
        for (foe in battle.foes) {
            battle.hit(foe = foe, damage = damage * 1.6, hero = HeroDomain.BRAM)
            val distance = (if (foe.isBoss) 25 else 90) * strength
            battle.push(foe = foe, by = distance / battle.haste.pow(2))
        }
        battle.show(NestEffect.Sweep(from = from, radius = BIG_SWEEP_RADIUS))
    }

    private fun spot(foe: NestFoe): BoardSpot = battle.road.at(foe.distance)

    private fun apart(from: BoardSpot, to: BoardSpot): Float =
        hypot(to.x - from.x, to.y - from.y)
}
