package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val FIRST_ROOF_STARTS = -400f
private const val FIRST_ROOF_WIDTH = 1_500f

// Leaves two seconds to find out which way up everything is.
private const val FIRST_THING_AT = 860f
private const val HIGHEST = -150f
private const val LOWEST = 120f
private const val MOST_DOWN = -80f
private const val MOST_UP = 95f
private const val DISTRICT_LENGTH = 200 * RunTuning.METRE
private const val FISH_OVER_GAP = 3
private const val FISH_APART = 34f
private const val LOOT_APART = 52f
private const val OWN_LOOT_CHANCE = 0.55f

/** Builds the town one roof at a time. The same seed builds the same town. */
internal class RoofBuilder(seed: Int) {
    private val dice = Dice(seed)
    private var nextPower = RunTuning.FIRST_POWER

    fun first(): BuiltRoof = furnished(
        roof = RoofDomain(
            x = FIRST_ROOF_STARTS,
            width = FIRST_ROOF_WIDTH,
            y = 0f,
            seed = 1,
            district = DistrictDomain.OLD_TOWN,
        ),
        from = FIRST_THING_AT,
        speed = RunTuning.FIRST_SPEED,
    )

    fun next(last: RoofDomain): BuiltRoof {
        val speed = speedAt(last.end) * 1.02f
        val hardness = (last.end / RunTuning.HARDEST_FROM).coerceAtMost(1f)
        val rise = ((dice.roll() - 0.5f) * (70 + hardness * 130)).coerceIn(MOST_DOWN, MOST_UP)
        val y = (last.y - rise).coerceIn(HIGHEST, LOWEST)
        val part = RunTuning.GAP_FROM + dice.roll() *
            (RunTuning.GAP_VARIES + hardness * RunTuning.GAP_VARIES_LATER)
        val gap = (fullJump(speed = speed, rise = last.y - y) * part)
            .coerceAtLeast(RunTuning.NARROWEST_GAP)
        val roof = RoofDomain(
            x = last.end + gap,
            width = speed * dice.between(from = 1.7f, to = 4.3f) + 60,
            y = y,
            seed = dice.below(10_000),
            district = districtAt(last.end),
        )
        val built = furnished(
            roof = roof,
            from = speed * RunTuning.ROOM_TO_LAND,
            speed = speed,
        )
        val overGap = List(FISH_OVER_GAP) { index ->
            val way = (index + 1f) / (FISH_OVER_GAP + 1)
            fish(
                x = last.end + gap * way,
                y = minOf(last.y, y) - 56 - sin(way * PI.toFloat()) * 46,
            )
        }
        return built.copy(loose = overGap + built.loose + listOfNotNull(power(roof)))
    }

    // The old town comes back between the others.
    private fun districtAt(x: Float): DistrictDomain {
        val stretch = (x / DISTRICT_LENGTH).toInt()
        val special = DistrictDomain.entries.drop(1)
        return if (stretch % 2 == 0) {
            DistrictDomain.OLD_TOWN
        } else {
            special[stretch / 2 % special.size]
        }
    }

    private fun furnished(roof: RoofDomain, from: Float, speed: Float): BuiltRoof {
        val obstacles = mutableListOf<ObstacleDomain>()
        val loose = mutableListOf<LooseThingDomain>()
        val obstacleChance = 0.5f + (roof.x / 90_000).coerceIn(0f, 0.25f)
        val end = roof.end - speed * RunTuning.ROOM_TO_LEAVE
        var x = roof.x + from
        while (x < end) {
            if (dice.chance(obstacleChance)) {
                val obstacle = ObstacleDomain(kind = obstacleKind(), x = x)
                obstacles += obstacle
                if (dice.chance(0.6f)) loose += fishOver(obstacle, roof, speed)
                x += speed * RunTuning.APART
            } else {
                val row = row(roof = roof, from = x, end = end + speed * 0.4f)
                loose += row
                x += row.size * row.apart + speed * 0.5f
            }
        }
        return BuiltRoof(roof = roof.copy(obstacles = obstacles), loose = loose)
    }

    private fun obstacleKind(): ObstacleKindDomain = if (dice.chance(0.34f)) {
        ObstacleKindDomain.PIGEON
    } else {
        dice.pick(
            listOf(ObstacleKindDomain.BLOCK, ObstacleKindDomain.POLE, ObstacleKindDomain.LOW),
        )
    }

    private fun fishOver(
        obstacle: ObstacleDomain,
        roof: RoofDomain,
        speed: Float,
    ): List<LooseThingDomain> = (-2..2).map { place ->
        fish(
            x = obstacle.x + obstacle.kind.width / 2 + place * speed * 0.09f,
            y = roof.y - obstacle.kind.height - 52 + place * place * 7,
        )
    }

    private val List<LooseThingDomain>.apart: Float
        get() = if (first().what is LooseDomain.Fish) FISH_APART else LOOT_APART

    private fun row(roof: RoofDomain, from: Float, end: Float): List<LooseThingDomain> {
        val isFish = dice.chance(0.4f)
        val apart = if (isFish) FISH_APART else LOOT_APART
        val room = ((end - from) / apart).toInt().coerceAtLeast(1)
        return List((2 + dice.below(4)).coerceAtMost(room)) { index ->
            val x = from + index * apart
            if (isFish) {
                fish(x = x, y = roof.y - 24)
            } else {
                LooseThingDomain(
                    what = LooseDomain.Breakable(loot(roof.district)),
                    x = x,
                    y = roof.y,
                )
            }
        }
    }

    private fun loot(district: DistrictDomain): LootDomain {
        val own = district.ownLoot
        if (own.isNotEmpty() && dice.chance(OWN_LOOT_CHANCE)) return dice.pick(own)
        return dice.pick(CommonLoot)
    }

    private fun power(roof: RoofDomain): LooseThingDomain? {
        if (roof.x < nextPower) return null
        nextPower = roof.x + RunTuning.POWERS_APART + dice.roll() * RunTuning.POWERS_VARY
        return LooseThingDomain(
            what = LooseDomain.Power(dice.pick(PowerDomain.entries)),
            x = roof.x + roof.width / 2,
            y = roof.y - 88,
        )
    }

    private fun fish(x: Float, y: Float) = LooseThingDomain(what = LooseDomain.Fish, x = x, y = y)

    private companion object {
        val CommonLoot = LootDomain.entries.filter { loot ->
            DistrictDomain.entries.none { loot in it.ownLoot }
        }
    }
}

/** Faster with distance, and never quite as fast as it can be. */
internal fun speedAt(x: Float): Float = RunTuning.FIRST_SPEED +
    (RunTuning.TOP_SPEED - RunTuning.FIRST_SPEED) *
    (1 - exp(-x.coerceAtLeast(0f) / RunTuning.SPEED_GROWS_OVER))
