package com.eyther.lumbridge.games.nestguard.domain

import com.eyther.lumbridge.games.nestguard.domain.battle.HelperStats
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain

/** What helpers cost and what they can do. */
object HelperTuning {
    // What one rank of an upgrade adds.
    const val STRONGER_PER_RANK = 0.06f
    const val REACH_PER_RANK = 0.04f

    // The night light also hurries everybody else it shines on.
    const val NIGHT_LIGHT_HURRY = 1.35f

    // The beam of the lighthouse, in radians.
    const val BEAM_TURN = 2.4f
    const val BEAM_HALF = 0.2f

    // Rows of bristles on the path, and how long until new ones are up.
    const val DOORSTOP_STRENGTH = 480f
    const val DOORSTOP_SECONDS = 6f

    // Leaning on bristles hurts, this much a second.
    const val DOORSTOP_PRICKS = 70f

    // Everyone stands a little apart in front of a doorstop, and squeezes past in the end.
    const val LONGEST_HELD = 9f

    // Being swept back works less each time.
    const val PUSHED_AGAIN = 0.86f
    const val LEAST_PUSH = 0.12f

    fun price(helper: HelperDomain): Int = when (helper) {
        HelperDomain.MOSS -> 70
        HelperDomain.PIP -> 95
        HelperDomain.WICK -> 80
        HelperDomain.BRAM -> 75
    }

    /** @param level the one it would get to. */
    fun levelPrice(helper: HelperDomain, level: Int): Int =
        (price(helper) * if (level == 2) 0.8f else 1.2f).toInt() / 5 * 5

    fun wayPrice(way: WayDomain): Int = when (way) {
        WayDomain.NEEDLE_STORM -> 180
        WayDomain.BIG_THORN -> 190
        WayDomain.PRESSURE -> 210
        WayDomain.TEA_RAIN -> 200
        WayDomain.LIGHTHOUSE -> 190
        WayDomain.NIGHT_LIGHT -> 150
        WayDomain.DOORSTOP -> 160
        WayDomain.WHIRL -> 180
    }

    fun stats(helper: HelperDomain, level: Int): HelperStats = when (helper) {
        HelperDomain.MOSS -> Moss[level - 1]
        HelperDomain.PIP -> Pip[level - 1]
        HelperDomain.WICK -> Wick[level - 1]
        HelperDomain.BRAM -> Bram[level - 1]
    }

    fun stats(way: WayDomain): HelperStats = when (way) {
        WayDomain.NEEDLE_STORM ->
            HelperStats(reach = 118f, every = 0.6f, damage = 22f, targets = 5)
        WayDomain.BIG_THORN -> HelperStats(reach = 230f, every = 2.1f, damage = 210f)
        WayDomain.PRESSURE ->
            HelperStats(reach = 105f, every = 2.6f, damage = 175f, splash = 70f, stun = 0.8f)
        WayDomain.TEA_RAIN ->
            HelperStats(reach = 110f, every = 0.25f, damage = 12f, splash = 48f)
        WayDomain.LIGHTHOUSE -> HelperStats(reach = 165f, every = 0f, damage = 60f)
        WayDomain.NIGHT_LIGHT ->
            HelperStats(reach = 128f, every = 0f, damage = 8f, slow = 0.42f)
        WayDomain.DOORSTOP -> Bram.last().copy(damage = 66f)
        WayDomain.WHIRL ->
            HelperStats(reach = 84f, every = 0.35f, damage = 19f, targets = 99, push = 3f)
    }

    private val Moss = listOf(
        HelperStats(reach = 104f, every = 0.7f, damage = 9f),
        HelperStats(reach = 110f, every = 0.65f, damage = 14.5f),
        HelperStats(reach = 116f, every = 0.6f, damage = 22f),
    )
    private val Pip = listOf(
        HelperStats(reach = 94f, every = 1.5f, damage = 16f, splash = 38f),
        HelperStats(reach = 98f, every = 1.4f, damage = 26f, splash = 41f),
        HelperStats(reach = 102f, every = 1.3f, damage = 40f, splash = 44f),
    )
    private val Wick = listOf(
        HelperStats(reach = 92f, every = 0.9f, damage = 3f, targets = 2, slow = 0.62f),
        HelperStats(reach = 98f, every = 0.85f, damage = 5f, targets = 3, slow = 0.57f),
        HelperStats(reach = 104f, every = 0.8f, damage = 7f, targets = 4, slow = 0.52f),
    )
    private val Bram = listOf(
        HelperStats(reach = 66f, every = 1.7f, damage = 17f, targets = 5, push = 22f),
        HelperStats(reach = 69f, every = 1.6f, damage = 28f, targets = 6, push = 26f),
        HelperStats(reach = 72f, every = 1.5f, damage = 44f, targets = 7, push = 30f),
    )
}
