package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.PlaceTuning
import com.eyther.lumbridge.games.catrunner.domain.PowerTuning
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.StretchDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice

private const val LOOT_APART = 52f
private const val FISH_APART = 34f
private const val OWN_LOOT_CHANCE = 0.55f
private const val OBSTACLE_CHANCE = 0.52f
private const val OBSTACLES_GROW_OVER = 90_000f
private const val PIGEON_CHANCE = 0.34f
private const val LEADS_TO_POWER = 3
private const val LEADS_TO_CHANCE = 0.65f
private const val POWER_ABOVE = 46f

/** Puts everything on a roof: what to jump, what to break and what to follow. */
internal class RoofFurnisher(private val dice: Dice) {
    private var nextPower = PowerTuning.FIRST
    private val powers = ArrayDeque<PowerDomain>()
    private var washedIn = -1

    /**
     * @param from how far along the roof the first thing can be.
     * @param speed how fast the cat gets there.
     */
    fun furnished(
        roof: RoofDomain,
        stretch: StretchDomain,
        from: Float,
        speed: Float,
    ): BuiltRoof {
        val steps = roof.kind == RoofKindDomain.AWNING || roof.kind == RoofKindDomain.CRATE
        if (steps) return BuiltRoof(roof = roof, loose = emptyList())
        val layout = Layout(roof = roof, speed = speed, x = roof.x + from)
        if (roof.chased) throwOnto(layout, stretch) else furnish(layout, stretch)
        return BuiltRoof(
            roof = roof.copy(obstacles = layout.obstacles),
            loose = layout.loose,
        )
    }

    private fun furnish(layout: Layout, stretch: StretchDomain) {
        val grown = (layout.roof.x / OBSTACLES_GROW_OVER).coerceIn(0f, 0.25f)
        while (layout.x < layout.end) {
            when {
                layout.x >= nextPower && layout.hasRoomForPower -> power(layout)
                dice.chance(OBSTACLE_CHANCE + grown) -> obstacle(layout, stretch)
                else -> row(layout)
            }
        }
    }

    /** One thing after another, each on the beat. */
    private fun throwOnto(layout: Layout, stretch: StretchDomain) {
        val beat = if (stretch.lap == 0) {
            PlaceTuning.CHASE_BEAT
        } else {
            PlaceTuning.CHASE_BEAT_LATER
        }
        while (layout.x < layout.end) {
            layout.add(ObstacleDomain(kind = ObstacleKindDomain.THROWN, x = layout.x))
            layout.x += layout.speed * beat
        }
    }

    private fun obstacle(layout: Layout, stretch: StretchDomain) {
        val kind = kind(layout, stretch)
        if (kind == ObstacleKindDomain.WASHING) {
            washedIn = stretch.index
            layout.obstacles += ObstacleDomain(kind = kind, x = layout.x)
            layout.loose += FishTrails.onRoof(
                roof = layout.roof,
                from = layout.x + FISH_APART / 2,
                count = 3,
            )
            layout.x += kind.width + layout.speed * RunTuning.APART
            return
        }
        val first = ObstacleDomain(kind = kind, x = layout.x)
        layout.add(first)
        val pairs = stretch.lap > 0 && kind == ObstacleKindDomain.LOW &&
            layout.x + PlaceTuning.PAIR_APART < layout.end &&
            dice.chance(PlaceTuning.PAIR_CHANCE)
        if (pairs) {
            layout.x += PlaceTuning.PAIR_APART
            layout.obstacles += ObstacleDomain(kind = kind, x = layout.x)
        }
        layout.x += layout.speed * RunTuning.APART
        if (dice.chance(LEADS_TO_CHANCE)) leadOn(layout)
    }

    // Three more on the ground on the way to whatever is next.
    private fun leadOn(layout: Layout) {
        layout.loose += FishTrails.onRoof(
            roof = layout.roof,
            from = layout.x - layout.speed * RunTuning.APART / 2,
            count = LEADS_TO_POWER,
        )
    }

    private fun kind(layout: Layout, stretch: StretchDomain): ObstacleKindDomain {
        val hasWashing = stretch.place == PlaceDomain.GARDENS &&
            layout.x + ObstacleKindDomain.WASHING.width < layout.end
        val washes = hasWashing &&
            (washedIn != stretch.index || dice.chance(PlaceTuning.WASHING_CHANCE))
        return when {
            washes -> ObstacleKindDomain.WASHING
            dice.chance(PIGEON_CHANCE) -> ObstacleKindDomain.PIGEON
            else -> dice.pick(Standing)
        }
    }

    /** On its own, so that it never hides anything, with fish leading up to it. */
    private fun power(layout: Layout) {
        val room = layout.speed * PowerTuning.ROOM
        val at = layout.x + room
        layout.loose += FishTrails.onRoof(
            roof = layout.roof,
            from = at - LEADS_TO_POWER * FISH_APART,
            count = LEADS_TO_POWER,
        )
        layout.loose += LooseThingDomain(
            what = LooseDomain.Power(nextPower()),
            x = at,
            y = layout.roof.y - POWER_ABOVE,
        )
        layout.x = at + room
        nextPower = at + PowerTuning.APART + dice.roll() * PowerTuning.VARY
    }

    // Every power comes by before one comes again.
    private fun nextPower(): PowerDomain {
        if (powers.isEmpty()) powers += dice.shuffle(PowerDomain.entries)
        return powers.removeFirst()
    }

    private fun row(layout: Layout) {
        val isFish = dice.chance(0.4f)
        val apart = if (isFish) FISH_APART else LOOT_APART
        val end = layout.end + layout.speed * 0.4f
        val room = ((end - layout.x) / apart).toInt().coerceAtLeast(1)
        val count = (2 + dice.below(4)).coerceAtMost(room)
        layout.loose += if (isFish) {
            FishTrails.onRoof(roof = layout.roof, from = layout.x, count = count)
        } else {
            List(count) { index ->
                LooseThingDomain(
                    what = LooseDomain.Breakable(loot(layout.roof.district)),
                    x = layout.x + index * apart,
                    y = layout.roof.y,
                )
            }
        }
        layout.x += count * apart + layout.speed * 0.5f
    }

    private fun loot(district: DistrictDomain): LootDomain {
        val own = district.ownLoot
        if (own.isNotEmpty() && dice.chance(OWN_LOOT_CHANCE)) return dice.pick(own)
        return dice.pick(CommonLoot)
    }

    /** One roof while it is being filled, from [x] up to its [end]. */
    private class Layout(val roof: RoofDomain, val speed: Float, var x: Float) {
        val obstacles = mutableListOf<ObstacleDomain>()
        val loose = mutableListOf<LooseThingDomain>()
        val end: Float = roof.end - speed * RunTuning.ROOM_TO_LEAVE
        val hasRoomForPower: Boolean get() = x + speed * PowerTuning.ROOM < end

        fun add(obstacle: ObstacleDomain) {
            obstacles += obstacle
            loose += FishTrails.over(obstacle = obstacle, roof = roof, speed = speed)
        }
    }

    private companion object {
        val Standing = listOf(
            ObstacleKindDomain.BLOCK,
            ObstacleKindDomain.POLE,
            ObstacleKindDomain.LOW,
        )
        val CommonLoot = LootDomain.entries.filter { loot ->
            DistrictDomain.entries.none { loot in it.ownLoot }
        }
    }
}
