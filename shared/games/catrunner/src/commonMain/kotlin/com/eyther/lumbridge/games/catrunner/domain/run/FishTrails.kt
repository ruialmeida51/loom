package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain

private const val APART = 34f
private const val AT_NOSE = 6f
private const val AT_BACK = 18f
private const val LANDS_IN = 14f
private const val LONGEST_FLIGHT = 3f
private const val TAP = 0.1f
private const val GOLDEN_ABOVE = 78f
private const val LEAVES_BEFORE = 0.05f
private val Holds = listOf(0.05f, 0.1f, 0.16f, 0.21f, RunTuning.HOLD)

/** Lays fish where a good jump goes, so whoever follows them gets across. */
internal object FishTrails {

    /** Over the gap between two roofs, or off an awning, which needs no jump. */
    fun acrossGap(from: RoofDomain, to: RoofDomain, start: CatDomain, speed: Float) =
        along(flightAcross(from = from, to = to, start = start, speed = speed))

    /** One above the highest point of the way over, for a second jump. */
    fun goldenAcrossGap(
        from: RoofDomain,
        to: RoofDomain,
        start: CatDomain,
        speed: Float,
    ): LooseThingDomain {
        val top = flightAcross(from = from, to = to, start = start, speed = speed)
            .minBy(CatDomain::y)
        return LooseThingDomain(
            what = LooseDomain.GoldenFish,
            x = top.x + AT_NOSE,
            y = top.y - GOLDEN_ABOVE,
        )
    }

    fun over(obstacle: ObstacleDomain, roof: RoofDomain, speed: Float): List<LooseThingDomain> {
        val long = roof.copy(width = roof.width + speed)
        fun jump(x: Float) = flight(
            start = CatDomain(x = x, y = roof.y),
            hold = TAP,
            speed = speed,
            roofs = listOf(long),
        )
        val length = jump(roof.x).last().x - roof.x
        return along(jump(obstacle.x + obstacle.kind.width / 2 - length / 2))
    }

    fun onRoof(roof: RoofDomain, from: Float, count: Int): List<LooseThingDomain> =
        List(count) { index -> fish(x = from + index * APART, y = roof.y - AT_BACK) }

    private fun flightAcross(
        from: RoofDomain,
        to: RoofDomain,
        start: CatDomain,
        speed: Float,
    ): List<CatDomain> {
        val still = listOf(from.copy(sways = 0f), to.copy(sways = 0f))
        if (!start.onRoof) {
            return flight(start = start, hold = null, speed = speed, roofs = still + still.last())
        }
        val edge = start.copy(x = from.end - speed * LEAVES_BEFORE, y = from.y)
        val flights = Holds.asSequence().map { hold ->
            flight(start = edge, hold = hold, speed = speed, roofs = still + still.last())
        }
        return flights.firstOrNull { it.last().x > to.x + LANDS_IN } ?: flights.last()
    }

    /** Every step from [start] until it lands or is thrown on. */
    private fun flight(
        start: CatDomain,
        hold: Float?,
        speed: Float,
        roofs: List<RoofDomain>,
    ): List<CatDomain> {
        val steps = mutableListOf<CatDomain>()
        var cat = start
        if (hold != null) cat = cat.copy(held = true, wants = RunTuning.EARLY_JUMP)
        // An awning throws it first, and that throw is the one to follow.
        val throws = if (hold == null) 2 else 1
        var seconds = 0f
        while (seconds < LONGEST_FLIGHT) {
            cat = cat.stepped(speed = speed, roofs = roofs, seconds = 0f)
            seconds += RunTuning.STEP
            if (hold != null && seconds >= hold) cat = cat.copy(held = false, holdLeft = 0f)
            steps += cat
            if (cat.onRoof || cat.bounces == throws) return steps
        }
        return steps
    }

    private fun along(flight: List<CatDomain>): List<LooseThingDomain> {
        val trail = mutableListOf<LooseThingDomain>()
        var next = flight.first().x + APART / 2
        for (cat in flight) {
            if (cat.x < next) continue
            trail += fish(x = cat.x + AT_NOSE, y = cat.y - AT_BACK)
            next = cat.x + APART
        }
        return trail
    }

    private fun fish(x: Float, y: Float) = LooseThingDomain(what = LooseDomain.Fish, x = x, y = y)
}
