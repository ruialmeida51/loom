package com.eyther.lumbridge.games.shedwar.domain.battle

import com.eyther.lumbridge.games.shedwar.domain.ShedTuning
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import kotlin.math.abs
import kotlin.math.roundToInt

private const val TICK = 1 / 30f

/**
 * One war between two sheds. It knows nothing of screens: time goes by with [advance], orders come
 * in for either side, and [takeNews] tells what happened.
 */
class ShedBattle internal constructor(
    val you: ShedSide,
    val neighbour: ShedSide,
    private val pay: Float,
    private val orders: ShedOrders,
) {
    private val news = mutableListOf<ShedNews>()
    private val hits = ShedHits(news)
    private val specials = ShedSpecials(hits = hits, news = news)
    private var left = 0f

    var seconds = 0f
        private set

    // Whose shed fell. Null while both stand.
    var loser: SideDomain? = null
        private set

    // Both sheds are giving way by themselves.
    val crumbling: Boolean get() = seconds > ShedTuning.SHEDS_LAST_SECONDS

    fun advance(seconds: Float) {
        left += seconds
        while (left >= TICK && loser == null) {
            left -= TICK
            tick()
        }
    }

    fun side(side: SideDomain): ShedSide = if (side == SideDomain.YOU) you else neighbour

    fun onSent(role: RoleDomain, side: SideDomain = SideDomain.YOU): Boolean =
        side(side).send(role)

    fun onShelfBought(side: SideDomain = SideDomain.YOU): Boolean = side(side).buyForShelf()

    fun onAgedUp(side: SideDomain = SideDomain.YOU): Boolean {
        val done = side(side).ageUp()
        if (done) news += ShedNews.AgedUp(side)
        return done
    }

    fun onUnleashed(side: SideDomain = SideDomain.YOU): Boolean =
        specials.unleash(own = side(side), others = side(side.other))

    fun takeNews(): List<ShedNews> = news.toList().also { news.clear() }

    private fun tick() {
        seconds += TICK
        orders.tick(battle = this, seconds = TICK)
        for (own in listOf(you, neighbour)) {
            val others = side(own.side.other)
            val share = if (own.side == SideDomain.YOU) 1f else pay
            own.earn(ShedTuning.income(own.age) * share * TICK)
            own.untilSpecial -= TICK
            own.turboFor -= TICK
            if (crumbling) own.life -= own.mostLife * TICK / ShedTuning.CRUMBLES_SECONDS
            own.train(TICK)?.let { news += ShedNews.CameOut(it) }
            hits.shootTurrets(own = own, others = others, seconds = TICK)
            own.everybody.forEachIndexed { index, fighter ->
                move(fighter = fighter, index = index, own = own, others = others)
                hits.swing(fighter = fighter, own = own, others = others, seconds = TICK)
            }
        }
        bury(own = you, others = neighbour, share = pay)
        bury(own = neighbour, others = you, share = 1f)
        loser = when {
            you.life <= 0 -> SideDomain.YOU
            neighbour.life <= 0 -> SideDomain.NEIGHBOUR
            else -> null
        }
    }

    private fun move(fighter: Fighter, index: Int, own: ShedSide, others: ShedSide) {
        val step = fighter.speed * TICK * if (own.hurrying) ShedTuning.TURBO else 1f
        if (fighter.frightened) {
            fighter.frightFor -= TICK
            fighter.at = (fighter.at - fighter.ahead * step).coerceIn(0f, ShedTuning.FIELD)
            return
        }
        // On the very same spot, whoever came out first goes first.
        val friend = own.everybody.withIndex().any { (other, friend) ->
            val gap = fighter.distance(friend)
            friend.standing && gap < ShedTuning.GAP && (gap > 0 || gap == 0f && other < index)
        }
        val foe = others.everybody.any { it.standing && fighter.distance(it) < ShedTuning.GAP }
        val atDoor = abs(others.door - fighter.at) <= ShedTuning.FIRST_STEP
        if (!friend && !foe && !atDoor) fighter.at += fighter.ahead * step
    }

    private fun bury(own: ShedSide, others: ShedSide, share: Float) {
        val fallen = own.everybody.filter { !it.standing }
        own.everybody.removeAll(fallen)
        for (fighter in fallen) {
            val first = ShedTuning.role(fighter.kind.role).cost
            val worth = ShedTuning.cost(first = first, age = fighter.kind.age).toFloat()
            val coins = worth * ShedTuning.PAYS * share
            others.earn(coins)
            others.learn(worth * ShedTuning.TEACHES)
            own.learn(worth * ShedTuning.TEACHES_OWN)
            news += ShedNews.Fell(fighter = fighter, coins = coins.roundToInt())
        }
    }
}
