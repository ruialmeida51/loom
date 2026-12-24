package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.PlaceTuning
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.StretchDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice

private const val FIRST_ROOF_STARTS = -1_200f
private const val FIRST_ROOF_WIDTH = 2_350f

// Leaves two seconds to find out which way up everything is.
private const val FIRST_THING_AT = 900f
private const val FIRST_FISH_AT = 330f
private const val FIRST_FISH = 8
private const val HIGHEST = -150f
private const val LOWEST = 120f
private const val MOST_DOWN = -80f
private const val MOST_UP = 95f

// A gap this long at most lies between one roof and the start of the next.
private const val NEXT_IS_ABOUT = 90f
private const val LONGEST_OVERLAP = 160f
private const val NARROWEST_ROOF = 1.7f
private const val GOLDEN_CHANCE = 0.3f
private const val AWNING_ABOVE = 12f

/** Builds the way one roof at a time. The same seed builds the same way. */
internal class RoofBuilder(seed: Int) {
    private val dice = Dice(seed)
    private val furnisher = RoofFurnisher(dice)

    // What comes next where a place does its special thing.
    private val planned = ArrayDeque<RoofKindDomain>()
    private var shownIn = 0

    fun first(): BuiltRoof {
        val built = furnisher.furnished(
            roof = RoofDomain(
                x = FIRST_ROOF_STARTS,
                width = FIRST_ROOF_WIDTH,
                y = 0f,
                seed = 1,
                district = DistrictDomain.OLD_TOWN,
            ),
            stretch = stretchAt(0f),
            from = FIRST_THING_AT - FIRST_ROOF_STARTS,
            speed = speedAt(0f),
        )
        val welcome = FishTrails.onRoof(
            roof = built.roof,
            from = FIRST_FISH_AT,
            count = FIRST_FISH,
        )
        return built.copy(loose = welcome + built.loose)
    }

    fun next(last: RoofDomain): BuiltRoof {
        val stretch = stretchAt(last.end + NEXT_IS_ABOUT)
        val chased = last.end + NEXT_IS_ABOUT >= stretch.chaseFrom
        val speed = speedAt(last.end + NEXT_IS_ABOUT) * 1.02f
        val kind = kind(stretch = stretch, chased = chased)
        val roof = placed(last = last, kind = kind, stretch = stretch, speed = speed)
            .copy(chased = chased)
        val built = furnisher.furnished(
            roof = roof,
            stretch = stretch,
            // Ice throws it further than it meant to go.
            from = pace(last, speed) * RunTuning.ROOM_TO_LAND,
            speed = pace(roof, speed),
        )
        return built.copy(loose = overGap(last = last, roof = roof, speed = speed) + built.loose)
    }

    private fun pace(roof: RoofDomain, speed: Float): Float =
        if (roof.kind == RoofKindDomain.ICE) speed * (1 + PlaceTuning.ICE_FASTER) else speed

    /** Shows the special thing of a place alone first, and mixes it in after that. */
    private fun kind(stretch: StretchDomain, chased: Boolean): RoofKindDomain {
        if (chased) {
            planned.clear()
            return RoofKindDomain.ROOF
        }
        if (shownIn != stretch.index) {
            shownIn = stretch.index
            planned.clear()
            planned += special(place = stretch.place, times = 1)
        }
        if (planned.isEmpty()) planned += plan(stretch)
        return planned.removeFirst()
    }

    private fun plan(stretch: StretchDomain): List<RoofKindDomain> {
        val chance = when (stretch.place) {
            PlaceDomain.ROOFTOPS, PlaceDomain.GARDENS -> 0f
            PlaceDomain.MARKET -> PlaceTuning.AWNING_CHANCE
            PlaceDomain.HARBOUR -> PlaceTuning.CRATE_CHANCE
            PlaceDomain.SNOW -> PlaceTuning.ICE_CHANCE
        }
        if (!dice.chance(chance)) return listOf(RoofKindDomain.ROOF)
        return special(place = stretch.place, times = 1 + dice.below(2 + minOf(stretch.lap, 1)))
    }

    private fun special(place: PlaceDomain, times: Int): List<RoofKindDomain> = when (place) {
        PlaceDomain.ROOFTOPS, PlaceDomain.GARDENS -> listOf(RoofKindDomain.ROOF)
        PlaceDomain.MARKET -> List(times) { RoofKindDomain.AWNING } + RoofKindDomain.ROOF
        PlaceDomain.HARBOUR -> List(times) { RoofKindDomain.CRATE } + RoofKindDomain.ROOF
        PlaceDomain.SNOW -> listOf(RoofKindDomain.ICE)
    }

    private fun placed(
        last: RoofDomain,
        kind: RoofKindDomain,
        stretch: StretchDomain,
        speed: Float,
    ): RoofDomain {
        val hardness = (last.end / RunTuning.HARDEST_FROM).coerceAtMost(1f)
        val sways = if (kind == RoofKindDomain.CRATE) PlaceTuning.CRATE_SWAYS else 0f
        // Both ends of a gap can be at their worst at the same time.
        val worse = last.sways + sways
        val rise = ((dice.roll() - 0.5f) * (70 + hardness * 130))
            .coerceIn(MOST_DOWN, MOST_UP - worse)
        val y = (last.y - rise).coerceIn(HIGHEST, LOWEST)
        val part = RunTuning.GAP_FROM + dice.roll() *
            (RunTuning.GAP_VARIES + hardness * RunTuning.GAP_VARIES_LATER)
        val jumped = (fullJump(speed = speed, rise = last.y - y + worse) * part)
            .coerceAtLeast(RunTuning.NARROWEST_GAP)
        val width = width(kind = kind, speed = speed)
        val gap = when {
            last.kind != RoofKindDomain.AWNING -> jumped
            kind == RoofKindDomain.AWNING ->
                speed * PlaceTuning.THROWN_FOR - (width + last.width) / 2
            else -> speed * (PlaceTuning.THROWN_FOR - PlaceTuning.THROWN_ON_TO_ROOF) -
                last.width / 2
        }
        val x = last.end + gap
        val steps = kind == RoofKindDomain.AWNING || kind == RoofKindDomain.CRATE
        return RoofDomain(
            x = x,
            width = if (steps) width else trimmed(x = x, width = width, stretch, speed),
            y = if (kind == RoofKindDomain.AWNING) y + AWNING_ABOVE else y,
            seed = dice.below(10_000),
            district = stretch.district,
            kind = kind,
            sways = sways,
        )
    }

    private fun width(kind: RoofKindDomain, speed: Float): Float = when (kind) {
        RoofKindDomain.ROOF -> speed * dice.between(from = 1.7f, to = 4.3f) + 60
        RoofKindDomain.ICE -> speed * dice.between(from = 2.4f, to = 4.6f) + 60
        RoofKindDomain.AWNING -> speed * PlaceTuning.AWNING_WIDTH
        RoofKindDomain.CRATE -> speed * dice.between(from = 0.95f, to = 1.3f)
    }

    // Ends near where the place or the chase does, so that neither starts late.
    private fun trimmed(x: Float, width: Float, stretch: StretchDomain, speed: Float): Float {
        val until = if (x < stretch.chaseFrom) stretch.chaseFrom else stretch.end
        return minOf(width, until + LONGEST_OVERLAP - x)
            .coerceAtLeast(speed * NARROWEST_ROOF)
    }

    private fun overGap(
        last: RoofDomain,
        roof: RoofDomain,
        speed: Float,
    ): List<LooseThingDomain> {
        val start = if (last.kind == RoofKindDomain.AWNING) {
            CatDomain(x = last.middle, y = last.y - 1, fall = 1f, onRoof = false)
        } else {
            CatDomain(slide = if (last.kind == RoofKindDomain.ICE) 1f else 0f)
        }
        val trail = FishTrails.acrossGap(from = last, to = roof, start = start, speed = speed)
        val special = roof.kind != RoofKindDomain.ROOF || last.kind != RoofKindDomain.ROOF
        if (!dice.chance(if (special) GOLDEN_CHANCE * 2 else GOLDEN_CHANCE)) return trail
        return trail + FishTrails.goldenAcrossGap(
            from = last,
            to = roof,
            start = start,
            speed = speed,
        )
    }
}
