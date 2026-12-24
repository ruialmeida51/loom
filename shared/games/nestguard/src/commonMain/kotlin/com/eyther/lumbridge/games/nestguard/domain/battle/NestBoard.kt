package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.DustTuning
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TouchDomain

/** The room with everything in it, for whoever does something there. */
internal class NestBoard(val map: NestMap, val dice: Dice) {
    val foes = mutableListOf<NestFoe>()
    val helpers = mutableListOf<NestHelper>()
    val puddles = mutableListOf<HoneyPuddle>()
    val effects = mutableListOf<NestEffect>()

    fun near(at: BoardSpot, reach: Float): List<NestFoe> =
        foes.filter { foe -> !foe.gone && foe.at.distanceTo(at) <= reach + foe.stats.size / 2 }

    /** @param piercing armour does nothing against it. */
    fun hit(foe: NestFoe, damage: Float, touch: TouchDomain, piercing: Boolean = false) {
        if (foe.gone) return
        val through = if (foe.dust.armoured && !piercing) DustTuning.throughArmour(touch) else 1f
        foe.health -= damage * through
        foe.flash = FLASH_SECONDS
    }

    fun slow(foe: NestFoe, slow: Float, seconds: Float) {
        if (foe.dust == DustDomain.LEFT_SOCK && foe.trickFor > 0) return
        val left = if (foe.dust.boss) 1 - (1 - slow) * DustTuning.BOSS_MINDS else slow
        foe.slow = if (foe.slowFor > 0) minOf(foe.slow, left) else left
        foe.slowFor = maxOf(foe.slowFor, seconds)
    }

    fun stun(foe: NestFoe, seconds: Float) {
        foe.stunnedFor = maxOf(foe.stunnedFor, minded(foe = foe, amount = seconds))
    }

    fun scare(foe: NestFoe, seconds: Float) {
        foe.scaredFor = maxOf(foe.scaredFor, minded(foe = foe, amount = seconds))
    }

    private fun minded(foe: NestFoe, amount: Float): Float =
        if (foe.dust.boss) amount * DustTuning.BOSS_MINDS else amount

    private companion object {
        const val FLASH_SECONDS = 0.08f
    }
}
