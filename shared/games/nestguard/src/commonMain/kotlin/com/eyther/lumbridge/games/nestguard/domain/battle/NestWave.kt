package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.FoeKindDomain
import com.eyther.lumbridge.games.nestguard.domain.model.LandingDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import kotlin.math.ceil

private const val STAIRS_CROWD_FLOORS = 12
private const val MOST_EXTRA = 8
private const val BOSS_COMPANY = 6
private const val BOSS_PLACE = 3

/** Who comes through the door in one wave, and how far apart. */
internal object NestWave {
    fun foes(progress: NestProgressDomain, rules: NestRules): List<FoeKindDomain> {
        val boss = rules.wave == NestTuning.WAVES
        var count = if (boss) BOSS_COMPANY else 6 + (rules.wave * 0.9f).toInt()
        if (progress.climbing) {
            val floor = progress.climb?.floor ?: 0
            count += (floor / STAIRS_CROWD_FLOORS).coerceAtMost(MOST_EXTRA)
        }
        count = ceil(count * rules.landingTuning.crowd).toInt()
        if (progress.twist == TwistDomain.HEAVY) count = ceil(count / 2f).toInt()

        val later = progress.climbing || progress.room != RoomDomain.KITCHEN
        val foes = List(count) { index ->
            when {
                (later || rules.wave >= 4) && index % 4 == 3 -> FoeKindDomain.CLUMP
                (later || rules.wave >= 2) && index % 3 == 1 -> FoeKindDomain.SOCK
                else -> FoeKindDomain.BUNNY
            }
        }
        if (!boss) return foes
        val before = foes.take(BOSS_PLACE)
        return before + FoeKindDomain.BOSS + foes.drop(BOSS_PLACE)
    }

    fun secondsApart(progress: NestProgressDomain, rules: NestRules): Float = when {
        rules.landing == LandingDomain.CROWD -> 0.65f
        progress.climbing -> 0.9f
        else -> 1.05f
    }

    fun health(kind: FoeKindDomain, progress: NestProgressDomain, rules: NestRules): Double {
        var health = NestTuning.foe(kind).health * rules.toughness * rules.landingTuning.health
        if (progress.twist == TwistDomain.HEAVY) health *= 2
        if (progress.climbing && kind == FoeKindDomain.BOSS) health *= NestTuning.FLOOR_BOSS
        return health * (1 + NestTuning.TOUGHER_SPRING_CLEAN * progress.springCleans)
    }
}
