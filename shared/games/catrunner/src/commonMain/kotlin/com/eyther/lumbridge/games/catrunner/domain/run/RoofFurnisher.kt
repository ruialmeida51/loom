package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain

private const val OWN_LOOT_CHANCE = 0.55f
private const val POWER_ABOVE = 40f
private const val FISH_ABOVE = 18f
private const val GOLDEN_ABOVE = 168f
private const val FISH_UNDER = 3
private const val HALF = 0.5f

// Two this close together take one jump.
private const val PAIR_BEATS = 1.5f

/** Puts everything on a roof that its phrase says: what to jump, to break and to follow. */
internal class RoofFurnisher(private val dice: Dice, private val place: PlaceDomain) {
    private val powers = ArrayDeque<PowerDomain>()

    /**
     * @param marks see [Phrases].
     * @param speed how fast the cat gets there.
     */
    fun furnished(roof: RoofDomain, marks: String, speed: Float): BuiltRoof {
        val beat = RunTuning.BEAT * speed
        val obstacles = mutableListOf<ObstacleDomain>()
        val loose = mutableListOf<LooseThingDomain>()
        marks.forEachIndexed { index, mark ->
            val x = roof.x + (index + HALF) * beat
            obstacleOf(mark)?.let { kind ->
                obstacles += ObstacleDomain(kind = kind, x = x - kind.width / 2)
            }
            looseOf(mark)?.let { what ->
                loose += LooseThingDomain(what = what, x = x, y = roof.y - above(what))
            }
        }
        return BuiltRoof(
            roof = roof.copy(obstacles = obstacles),
            loose = loose + trails(roof = roof, obstacles = obstacles, speed = speed),
        )
    }

    private fun trails(
        roof: RoofDomain,
        obstacles: List<ObstacleDomain>,
        speed: Float,
    ): List<LooseThingDomain> {
        val apart = RunTuning.BEAT * speed * PAIR_BEATS
        val jumps = mutableListOf<List<ObstacleDomain>>()
        for (obstacle in obstacles.filter { it.kind != ObstacleKindDomain.WASHING }) {
            val before = jumps.lastOrNull()
            if (before != null && obstacle.x - before.last().x < apart) {
                jumps[jumps.lastIndex] = before + obstacle
            } else {
                jumps += listOf(obstacle)
            }
        }
        val under = obstacles.filter { it.kind == ObstacleKindDomain.WASHING }
            .flatMap { FishTrails.onRoof(roof = roof, from = it.x, count = FISH_UNDER) }
        return under + jumps.filter { jump -> jump.all { it.kind.hurts } }
            .flatMap { jump -> FishTrails.over(obstacles = jump, roof = roof, speed = speed) }
    }

    private fun above(what: LooseDomain): Float = when (what) {
        is LooseDomain.Fish -> FISH_ABOVE
        is LooseDomain.GoldenFish -> GOLDEN_ABOVE
        is LooseDomain.Breakable -> 0f
        is LooseDomain.Power -> POWER_ABOVE
    }

    private fun obstacleOf(mark: Char): ObstacleKindDomain? = when (mark) {
        'c' -> ObstacleKindDomain.CACTUS
        'h' -> ObstacleKindDomain.CHIMNEY
        'w' -> ObstacleKindDomain.WASHING
        't' -> ObstacleKindDomain.CRATE
        'p' -> ObstacleKindDomain.PIGEON
        else -> null
    }

    private fun looseOf(mark: Char): LooseDomain? = when (mark) {
        'f' -> LooseDomain.Fish
        'g' -> LooseDomain.GoldenFish
        'b' -> LooseDomain.Breakable(loot())
        'o' -> LooseDomain.Power(nextPower())
        else -> null
    }

    // Every power comes by before one comes again.
    private fun nextPower(): PowerDomain {
        if (powers.isEmpty()) powers += dice.shuffle(PowerDomain.entries)
        return powers.removeFirst()
    }

    private fun loot(): LootDomain {
        val own = place.ownLoot
        return dice.pick(if (own.isNotEmpty() && dice.chance(OWN_LOOT_CHANCE)) own else CommonLoot)
    }

    private companion object {
        val CommonLoot = LootDomain.entries.filter { loot ->
            PlaceDomain.entries.none { loot in it.ownLoot }
        }
    }
}
