package com.eyther.lumbridge.games.shedwar.domain.battle

import com.eyther.lumbridge.games.shedwar.domain.ShedTuning
import com.eyther.lumbridge.games.shedwar.domain.model.SpecialDomain
import kotlin.math.abs

internal class ShedSpecials(
    private val hits: ShedHits,
    private val news: MutableList<ShedNews>,
) {
    fun unleash(own: ShedSide, others: ShedSide): Boolean {
        if (own.untilSpecial > 0) return false
        val special = own.age.special
        val power = ShedTuning.power(own.age)
        own.untilSpecial = ShedTuning.SPECIAL_SECONDS
        news += ShedNews.Unleashed(side = own.side, special = special)
        when (special) {
            SpecialDomain.BOULDERS ->
                strikeAll(others = others, damage = ShedTuning.BOULDERS_HIT * power)
            SpecialDomain.MIDNIGHT -> {
                for (fighter in others.everybody) {
                    fighter.frightFor = ShedTuning.MIDNIGHT_SECONDS
                }
                strikeAll(others = others, damage = ShedTuning.MIDNIGHT_HIT * power)
            }
            SpecialDomain.TEA_BREAK -> patchUp(own)
            SpecialDomain.TURBO -> own.turboFor = ShedTuning.TURBO_SECONDS
            SpecialDomain.ABDUCTION -> takeAway(own = own, others = others)
        }
        return true
    }

    private fun strikeAll(others: ShedSide, damage: Float) {
        for (fighter in others.everybody) hits.strike(fighter = fighter, damage = damage)
    }

    private fun patchUp(own: ShedSide) {
        for (fighter in own.everybody) {
            val healed = fighter.life + fighter.mostLife * ShedTuning.TEA_HEALS
            fighter.life = healed.coerceAtMost(fighter.mostLife)
        }
        val mended = own.life + own.mostLife * ShedTuning.TEA_MENDS
        own.life = mended.coerceAtMost(own.mostLife)
    }

    private fun takeAway(own: ShedSide, others: ShedSide) {
        val nearest = others.everybody.sortedBy { abs(it.at - own.door) }.take(ShedTuning.TAKEN)
        for (fighter in nearest) {
            fighter.life = 0f
            news += ShedNews.TakenAway(fighter)
        }
    }
}
