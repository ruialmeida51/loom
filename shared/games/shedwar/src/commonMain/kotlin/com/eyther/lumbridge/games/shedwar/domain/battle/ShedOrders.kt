package com.eyther.lumbridge.games.shedwar.domain.battle

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.shedwar.domain.PlanTuning
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShelfDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SpecialDomain
import kotlin.math.abs

private const val NEAR_THE_SHED = 170f
private const val WORTH_IT = 3
private const val SAVING = 2.2f
private const val FULL_QUEUE = 2

/** The orders of a shed nobody is holding. The neighbour gives them, and so do the tests. */
internal class ShedOrders(
    private val side: SideDomain,
    private val plan: PlanTuning,
    private val dice: Dice,
) {
    private var untilThought = plan.thinks
    private var wish: Wish? = null

    fun tick(battle: ShedBattle, seconds: Float) {
        untilThought -= seconds
        if (untilThought > 0) return
        untilThought = plan.thinks * (0.7f + dice.roll() * 0.6f)
        think(battle)
    }

    private fun think(battle: ShedBattle) {
        val own = battle.side(side)
        val others = battle.side(side.other)
        if (own.canAgeUp && dice.roll() < plan.care) battle.onAgedUp(side)
        val danger = others.fighters.any { abs(it.at - own.door) < NEAR_THE_SHED }
        if (own.untilSpecial <= 0 && dice.roll() < plan.care) {
            unleash(battle = battle, own = own, others = others, danger = danger)
        }
        if (own.waiting.size >= FULL_QUEUE) return
        val next = when {
            danger -> Wish.Send(whoStops(others))
            else -> wish ?: newWish(own = own, others = others)
        }
        val done = when (next) {
            is Wish.Send -> battle.onSent(role = next.role, side = side)
            is Wish.Shelf -> battle.onShelfBought(side)
        }
        wish = if (done || danger) null else next
    }

    private fun unleash(battle: ShedBattle, own: ShedSide, others: ShedSide, danger: Boolean) {
        val helpsOwn = own.age.special == SpecialDomain.TEA_BREAK ||
            own.age.special == SpecialDomain.TURBO
        val crowd = if (helpsOwn) own.fighters.size else others.fighters.size
        if (crowd >= WORTH_IT || danger && crowd > 0) battle.onUnleashed(side)
    }

    private fun newWish(own: ShedSide, others: ShedSide): Wish {
        val shelf = own.nextForShelf()
        val shelfCost = when (shelf) {
            is ShelfDomain.Turret -> shelf.cost
            is ShelfDomain.Place -> shelf.cost
            is ShelfDomain.Full -> Int.MAX_VALUE
        }
        val roll = dice.roll()
        return when {
            roll < 0.16f && own.coins * SAVING > shelfCost -> Wish.Shelf
            dice.roll() < plan.care -> Wish.Send(whoHelps(own = own, others = others))
            roll < 0.6f -> Wish.Send(RoleDomain.QUICK)
            roll < 0.88f -> Wish.Send(RoleDomain.FAR)
            else -> Wish.Send(RoleDomain.BIG)
        }
    }

    // Somebody has to stand in front, and the throwers go behind them.
    private fun whoHelps(own: ShedSide, others: ShedSide): RoleDomain {
        val inFront = own.fighters.count { it.kind.role != RoleDomain.FAR }
        val behind = own.fighters.size - inFront
        val rich = own.coins * SAVING > own.cost(RoleDomain.BIG)
        return when {
            rich && dice.roll() < 0.6f -> RoleDomain.BIG
            inFront == 0 -> RoleDomain.QUICK
            behind < inFront + 1 -> RoleDomain.FAR
            others.fighters.count { it.kind.role == RoleDomain.FAR } > 2 -> RoleDomain.QUICK
            else -> RoleDomain.BIG
        }
    }

    private fun whoStops(others: ShedSide): RoleDomain {
        val big = others.fighters.count { it.kind.role == RoleDomain.BIG }
        val roll = dice.roll()
        return when {
            big > 0 && roll < plan.care -> RoleDomain.FAR
            roll < 0.7f -> RoleDomain.QUICK
            else -> RoleDomain.FAR
        }
    }

    private sealed interface Wish {
        data class Send(val role: RoleDomain) : Wish

        data object Shelf : Wish
    }
}
