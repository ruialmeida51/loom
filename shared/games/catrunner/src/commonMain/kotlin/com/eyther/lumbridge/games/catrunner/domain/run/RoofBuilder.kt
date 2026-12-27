package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.catrunner.domain.PlaceTuning
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain

private const val FIRST_ROOF_STARTS = -1_200f

// Leaves some time to find out which way up everything is.
private const val FIRST_ROOF_ENDS = 760f
private const val FIRST_FISH_AT = 330f
private const val FIRST_FISH = 8
private const val HIGHEST = -96f
private const val LOWEST = 42f
private const val GOLDEN_CHANCE = 0.3f

/** Builds the way one roof at a time. The same seed builds the same way. */
internal class RoofBuilder(seed: Int, place: PlaceDomain) {
    private val dice = Dice(seed)
    private val conductor = Conductor(dice = dice, place = place)
    private val furnisher = RoofFurnisher(dice = dice, place = place)

    fun first(): BuiltRoof {
        val roof = RoofDomain(
            x = FIRST_ROOF_STARTS,
            width = FIRST_ROOF_ENDS - FIRST_ROOF_STARTS,
            y = 0f,
            seed = 1,
        )
        val welcome = FishTrails.onRoof(roof = roof, from = FIRST_FISH_AT, count = FIRST_FISH)
        return BuiltRoof(roof = roof, loose = welcome)
    }

    fun next(last: RoofDomain): BuiltRoof {
        val plan = conductor.next(last.end)
        val speed = speedAt(last.end)
        val roof = placed(last = last, plan = plan, speed = speed)
        val built = furnisher.furnished(
            roof = roof,
            marks = plan.marks,
            speed = pace(roof, speed),
        )
        return built.copy(loose = overGap(last = last, roof = roof, speed = speed) + built.loose)
    }

    private fun pace(roof: RoofDomain, speed: Float): Float =
        if (roof.kind == RoofKindDomain.ICE) speed * (1 + PlaceTuning.ICE_FASTER) else speed

    private fun placed(last: RoofDomain, plan: RoofPlan, speed: Float): RoofDomain {
        val kind = plan.kind
        val sways = if (kind == RoofKindDomain.LIFT) PlaceTuning.LIFT_SWAYS else 0f
        val y = (last.y - plan.step * RunTuning.ROOF_STEP).coerceIn(HIGHEST, LOWEST)
        val ice = if (kind == RoofKindDomain.ICE) 1 + PlaceTuning.ICE_FASTER else 1f
        val width = when (kind) {
            RoofKindDomain.AWNING -> PlaceTuning.AWNING_WIDTH
            RoofKindDomain.LIFT ->
                maxOf(speed * PlaceTuning.LIFT_LASTS, PlaceTuning.SHORTEST_LIFT)
            else -> plan.marks.length * RunTuning.BEAT * speed * ice
        }
        val gap = if (last.kind == RoofKindDomain.AWNING) {
            afterAwning(kind = kind, speed = speed)
        } else {
            // Both ends of a gap can be at their worst at the same time.
            val rise = last.y - y + last.sways + sways
            val most = fullJump(speed = speed, rise = rise) * RunTuning.WIDEST_GAP
            (plan.gap * RunTuning.BEAT * pace(last, speed))
                .coerceIn(RunTuning.NARROWEST_GAP, maxOf(most, RunTuning.NARROWEST_GAP))
        }
        return RoofDomain(
            x = last.end + gap,
            width = width,
            y = y,
            seed = dice.below(10_000),
            kind = kind,
            sways = sways,
            section = conductor.section,
            chased = plan.chased,
        )
    }

    private fun afterAwning(kind: RoofKindDomain, speed: Float): Float =
        if (kind == RoofKindDomain.AWNING) {
            speed * PlaceTuning.THROWN_FOR - PlaceTuning.AWNING_WIDTH
        } else {
            speed * (PlaceTuning.THROWN_FOR - PlaceTuning.THROWN_ON_TO_ROOF) -
                PlaceTuning.AWNING_WIDTH / 2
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
