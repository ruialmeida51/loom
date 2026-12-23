package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.SpotDomain
import kotlin.math.abs
import kotlin.math.hypot

private const val SEARCH_STEP = 9f
private const val SEARCH_FROM = 150f
private const val CROWDED = 3

/** Finds each hero a good place to stand. Heroes put somewhere by hand stay there. */
internal class NestTeam(private val road: NestRoad, private val rules: NestRules) {

    fun place(
        hero: HeroDomain,
        standing: List<NestGuardian>,
        kept: SpotDomain?,
    ): SpotDomain {
        val taken = standing.map(NestGuardian::spot)
        if (kept != null && road.isBeside(kept) && kept !in taken) return kept
        val spots = (0 until NestRoad.COLUMNS).flatMap { column ->
            (0 until NestRoad.ROWS - 1).map { row -> SpotDomain(column = column, row = row) }
        }
        return spots
            .filter { spot -> road.isBeside(spot) && spot !in taken }
            .maxBy { spot -> worth(hero = hero, spot = spot, taken = taken) }
    }

    // How much of the path is in reach. Standing on top of each other counts against it.
    private fun worth(hero: HeroDomain, spot: SpotDomain, taken: List<SpotDomain>): Double {
        val middle = NestRoad.middle(spot)
        val reach = rules.power(hero).reach
        var worth = 0.0
        var distance = SEARCH_FROM
        while (distance < road.length) {
            val at = road.at(distance)
            if (hypot(at.x - middle.x, at.y - middle.y) < reach) {
                worth += partWorth(hero = hero, along = distance / road.length)
            }
            distance += SEARCH_STEP
        }
        for (other in taken) {
            val steps = abs(other.column - spot.column) + abs(other.row - spot.row)
            if (steps < CROWDED) worth *= 0.55 + steps * 0.12
        }
        return worth
    }

    // Slowing and sweeping help most a little past halfway.
    private fun partWorth(hero: HeroDomain, along: Float): Double = when (hero) {
        HeroDomain.WICK, HeroDomain.BRAM -> 1.3 - abs(along - 0.6)
        HeroDomain.PIP, HeroDomain.MOSS -> 1.0
    }
}
