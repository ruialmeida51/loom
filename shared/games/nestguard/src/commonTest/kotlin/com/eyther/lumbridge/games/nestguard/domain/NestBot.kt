package com.eyther.lumbridge.games.nestguard.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestFoe
import com.eyther.lumbridge.games.nestguard.domain.battle.NestHelper
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain

/**
 * Plays like somebody who looks at the board and thinks for a moment. It never saves up for long,
 * misses nothing on purpose and is not especially clever.
 *
 * @param team who it wants, one after another and then from the start again.
 * @param ways which of the two ways each helper goes.
 */
class NestBot(
    private val battle: NestBattle,
    private val team: List<HelperDomain>,
    private val ways: Set<WayDomain>,
) {
    fun onLook() {
        if (battle.nextWaveIn == null && battle.wavesCome == 0) prepare()
        battle.helpers.firstOrNull { it.asleep }?.let { battle.onWoken(it.built.spot) }
        usePowers()
        spend()
    }

    private fun prepare() {
        while (battle.helpers.size < 2 && build()) Unit
        battle.onNextWave()
    }

    private fun usePowers() {
        val crowd = battle.foes.filter { it.distance > 0 }
        if (crowd.isEmpty()) return
        val front = crowd.minBy(NestFoe::left)
        val middle = crowd.maxBy { foe -> crowd.count { near(it.at, foe.at, 50f) } }
        val together = crowd.count { near(it.at, middle.at, 50f) }
        val boss = crowd.firstOrNull { it.dust.boss }
        if (together >= 5 || front.left < 260) {
            battle.onPower(PowerDomain.STEAM, if (front.left < 260) front.at else middle.at)
        }
        if (front.left < 170) battle.onPower(PowerDomain.SCARE, front.at)
        if (together >= 5 || boss != null) {
            battle.onPower(PowerDomain.HONEY, (boss ?: middle).at)
        }
    }

    private fun spend() {
        val wanted = 3 + battle.wavesCome / 2
        val choosing = battle.helpers.firstOrNull(NestHelper::choosing)
        if (choosing != null) {
            battle.onWay(choosing.built.spot, ways.first { it.helper == choosing.helper })
            return
        }
        val next = battle.helpers.firstOrNull { it.levelPrice != null }
        val full = battle.helpers.size == battle.map.spots.size
        if (full || battle.helpers.size >= wanted && next != null) {
            next?.let { battle.onLevelUp(it.built.spot) }
        } else {
            build()
        }
    }

    private fun build(): Boolean {
        val helper = team[battle.helpers.size % team.size]
        val spots = battle.map.spots.indices.filter { battle.helperOn(it) == null }
        val best = spots.maxByOrNull { seen(spot = it, reach = battle.reach(helper)) }
        return best != null && battle.onBuild(spot = best, helper = helper)
    }

    // How much of the path is in reach. What two ways share counts twice.
    private fun seen(spot: Int, reach: Float): Int {
        val at = battle.map.spots[spot]
        return battle.map.routes.sumOf { route ->
            (0..(route.length / STEP).toInt()).count { step ->
                near(route.at(step * STEP), at, reach)
            }
        }
    }

    private fun near(first: BoardSpot, second: BoardSpot, reach: Float): Boolean =
        first.distanceTo(second) <= reach

    companion object {
        private const val STEP = 12f
        private const val LOOKS_EVERY = 0.5f

        /** Plays on until it is over, or for [longest] seconds. */
        fun play(battle: NestBattle, longest: Float = 3_600f, look: () -> Unit) {
            while (battle.over == null && battle.time < longest) {
                look()
                battle.onFrame(LOOKS_EVERY)
                battle.takeEffects()
            }
        }
    }
}

/** Puts anybody anywhere, now and then, and thinks that will do. */
class CarelessBot(private val battle: NestBattle, private val dice: Dice) {
    fun onLook() {
        if (battle.wavesCome == 0) battle.onNextWave()
        if (!dice.chance(0.06f)) return
        battle.onBuild(
            spot = dice.below(battle.map.spots.size),
            helper = dice.pick(battle.allowedHelpers.toList()),
        )
    }
}
