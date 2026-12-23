package com.eyther.lumbridge.games.shedwar.domain.battle

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.games.shedwar.domain.ShedTuning
import com.eyther.lumbridge.games.shedwar.domain.model.FighterDomain
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShelfDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import com.eyther.lumbridge.games.shedwar.domain.model.StreetDomain
import kotlin.math.abs
import kotlin.math.roundToInt

/** One shed with everything that belongs to it. */
class ShedSide internal constructor(val side: SideDomain, start: StreetDomain) {
    private val queue = ArrayDeque<FighterDomain>()
    private val shelf = start.turrets.map(::Turret).toMutableList()
    private var trained = 0f
    internal val everybody = mutableListOf<Fighter>()
    internal var purse = start.coins.toFloat()

    var age = start.age
        private set
    var experience = start.experience
        private set
    var places = start.places
        private set
    var mostLife = ShedTuning.shedLife(start.age)
        private set
    var life = mostLife * start.lifePart
        internal set
    var untilSpecial = ShedTuning.FIRST_SPECIAL_SECONDS
        internal set
    internal var turboFor = 0f

    val door: Float = if (side == SideDomain.YOU) 0f else ShedTuning.FIELD
    val coins: Int get() = purse.toInt()
    val fighters: List<Fighter> get() = everybody
    val turrets: List<Turret> get() = shelf
    val waiting: List<FighterDomain> get() = queue
    val hurrying: Boolean get() = turboFor > 0

    // How much is still missing for the next age. Null in the last one.
    val experienceNeeded: Int? get() = ShedTuning.ExperienceNeeded.getOrNull(age.ordinal)
    val canAgeUp: Boolean get() = experienceNeeded?.let { experience >= it } ?: false

    // From 0 to 1, how nearly the first one waiting is out of the door.
    val trainedPart: Float
        get() {
            val first = queue.firstOrNull() ?: return 0f
            return trained / ShedTuning.role(first.role).training
        }

    // From 0 to 1, how nearly the special is ready.
    val specialPart: Float
        get() = 1 - (untilSpecial / ShedTuning.SPECIAL_SECONDS).coerceIn(0f, 1f)

    fun cost(role: RoleDomain): Int =
        ShedTuning.cost(first = ShedTuning.role(role).cost, age = age)

    fun nextForShelf(): ShelfDomain = when {
        shelf.size < places || shelf.any { it.age != age } ->
            ShelfDomain.Turret(ShedTuning.cost(first = ShedTuning.TURRET_COST, age = age))
        places < ShedTuning.PLACES ->
            ShelfDomain.Place(ShedTuning.cost(first = ShedTuning.PLACE_COST, age = age) * places)
        else -> ShelfDomain.Full
    }

    internal fun earn(coins: Float) {
        purse += coins
    }

    internal fun learn(experience: Float) {
        this.experience += experience.roundToInt()
    }

    internal fun send(role: RoleDomain): Boolean {
        val cost = cost(role)
        if (coins < cost || queue.size >= ShedTuning.QUEUE) return false
        purse -= cost
        queue += FighterDomain.of(age = age, role = role)
        return true
    }

    internal fun buyForShelf(): Boolean {
        val next = nextForShelf()
        val cost = when (next) {
            is ShelfDomain.Turret -> next.cost
            is ShelfDomain.Place -> next.cost
            is ShelfDomain.Full -> return false
        }
        if (coins < cost) return false
        purse -= cost
        when {
            next is ShelfDomain.Place -> places++
            shelf.size < places -> shelf += Turret(age)
            else -> shelf[shelf.indexOf(shelf.minBy { it.age })] = Turret(age)
        }
        return true
    }

    /** A newer shed is bigger. What was broken stays broken. */
    internal fun ageUp(): Boolean {
        val next = age.next ?: return false
        if (!canAgeUp) return false
        experience -= experienceNeeded ?: 0
        val grown = ShedTuning.shedLife(next)
        life += grown - mostLife
        mostLife = grown
        age = next
        return true
    }

    /** Trains the first one waiting. Gives whoever comes out of the door. */
    internal fun train(seconds: Float): Fighter? {
        val first = queue.firstOrNull() ?: return null
        trained += seconds
        if (trained < ShedTuning.role(first.role).training) return null
        val ahead = if (side == SideDomain.YOU) 1f else -1f
        val at = door + ahead * ShedTuning.FIRST_STEP
        // Nobody can leave while somebody stands in the door.
        if (everybody.any { abs(it.at - at) < ShedTuning.GAP / 2 }) return null
        trained = 0f
        queue.removeFirst()
        return Fighter(kind = first, side = side, at = at).also(everybody::add)
    }
}
