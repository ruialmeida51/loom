package com.eyther.lumbridge.games.shedwar.domain

import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import kotlin.math.pow
import kotlin.math.roundToInt

/** Every number that decides how hard the war is. */
internal object ShedTuning {
    // From one door to the other.
    const val FIELD = 560f

    const val FIRST_COINS = 70
    const val INCOME = 3.2f
    const val COST_PER_AGE = 2.2f
    const val POWER_PER_AGE = 1.85f
    const val QUEUE = 5

    val Quick = RoleTuning(
        cost = 15,
        life = 62f,
        hit = 12f,
        seconds = 0.9f,
        range = 26f,
        speed = 46f,
        training = 1.3f,
    )
    val Far = RoleTuning(
        cost = 25,
        life = 40f,
        hit = 9f,
        seconds = 1.1f,
        range = 108f,
        speed = 40f,
        training = 1.9f,
    )
    val Big = RoleTuning(
        cost = 85,
        life = 240f,
        hit = 30f,
        seconds = 1.6f,
        range = 32f,
        speed = 27f,
        training = 3.6f,
    )
    const val GOOD_AGAINST = 1.5f
    const val BIG_HITS = 2

    // Nobody walks through a friend or a foe. Every range has to be longer than this, or two who
    // meet stand face to face without reaching each other.
    const val GAP = 25f
    const val FIRST_STEP = 8f

    // A fighter who falls pays the other side, and both sides learn from it.
    const val PAYS = 1.15f
    const val TEACHES = 1f
    const val TEACHES_OWN = 0.45f
    val ExperienceNeeded = listOf(260, 620, 1450, 3300)

    const val SHED_LIFE = 900f
    const val SHED_PER_AGE = 1.7f

    const val TURRET_COST = 90
    const val TURRET_HIT = 8f
    const val TURRET_SECONDS = 0.85f
    const val TURRET_RANGE = 190f
    const val PLACE_COST = 130
    const val PLACES = 3

    const val SPECIAL_SECONDS = 42f
    const val FIRST_SPECIAL_SECONDS = 25f
    const val BOULDERS_HIT = 58f
    const val MIDNIGHT_HIT = 22f
    const val MIDNIGHT_SECONDS = 3.5f
    const val TEA_HEALS = 0.7f
    const val TEA_MENDS = 0.12f
    const val TURBO_SECONDS = 8f
    const val TURBO = 2f
    const val TAKEN = 4

    // Two equal crowds can meet in the middle for ever. After this long both sheds give way by
    // themselves, so whoever did more damage wins.
    const val SHEDS_LAST_SECONDS = 360f
    const val CRUMBLES_SECONDS = 200f

    fun plan(feud: FeudDomain): PlanTuning = when (feud) {
        FeudDomain.SQUABBLE -> PlanTuning(pay = 0.76f, thinks = 1.9f, care = 0.35f)
        FeudDomain.FEUD -> PlanTuning(pay = 0.94f, thinks = 1.2f, care = 0.65f)
        FeudDomain.WAR -> PlanTuning(pay = 1.07f, thinks = 0.7f, care = 0.95f)
    }

    /** Every neighbour down the street is a little worse than the one before. */
    fun plan(number: Int): PlanTuning = PlanTuning(
        pay = 0.56f + number * 0.06f,
        thinks = (2.1f - number * 0.13f).coerceAtLeast(0.6f),
        care = (0.25f + number * 0.07f).coerceAtMost(1f),
    )

    const val STREET_MENDS = 0.6f
    const val STREET_COINS = 60

    fun role(role: RoleDomain): RoleTuning = when (role) {
        RoleDomain.QUICK -> Quick
        RoleDomain.FAR -> Far
        RoleDomain.BIG -> Big
    }

    /** What something that costs [first] in the first age costs in [age]. */
    fun cost(first: Int, age: AgeDomain): Int {
        val exact = first * COST_PER_AGE.pow(age.ordinal)
        return (exact / ROUND_TO).roundToInt() * ROUND_TO
    }

    fun power(age: AgeDomain): Float = POWER_PER_AGE.pow(age.ordinal)

    fun shedLife(age: AgeDomain): Float = SHED_LIFE * SHED_PER_AGE.pow(age.ordinal)

    fun income(age: AgeDomain): Float = INCOME * COST_PER_AGE.pow(age.ordinal)

    private const val ROUND_TO = 5
}
